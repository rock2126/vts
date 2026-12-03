package org.trade.im;

import static org.trade.im.ImTypes.*;

import jakarta.annotation.PreDestroy;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.concurrent.*;

@Service
class TranscriptionService {
    record Result(String state, String text) {}

    private record Task(Result result, String lease, ConversationService.Download audio) {}

    private final ConversationService sessions;
    private final TransactionTemplate tx;
    private final JdbcTemplate db;
    private final KnowledgeService model;
    private volatile long audioCheckExpires;
    private volatile boolean audioVerified;
    private final ExecutorService workers =
            new ThreadPoolExecutor(
                    0,
                    2,
                    30,
                    TimeUnit.SECONDS,
                    new SynchronousQueue<>(),
                    new org.springframework.scheduling.concurrent.CustomizableThreadFactory(
                            "im-transcribe-"));

    TranscriptionService(
            ConversationService sessions,
            TransactionTemplate tx,
            JdbcTemplate db,
            KnowledgeService model) {
        this.sessions = sessions;
        this.tx = tx;
        this.db = db;
        this.model = model;
    }

    @PreDestroy
    void stop() {
        workers.shutdownNow();
    }

    Result request(Actor actor, String id, long seq, boolean retry) {
        Task task =
                tx.execute(
                        status -> {
                            Session session = sessions.load(actor.tenant(), id, true);
                            sessions.checkRead(actor, session);
                            record Entry(
                                    String author,
                                    String type,
                                    String text,
                                    String lease,
                                    Long at,
                                    String failure) {}
                            Entry row =
                                    db
                                            .query(
                                                    """
SELECT m.author,a.media_type,t.transcript,t.lease,t.available_at,t.failure
FROM im_attachment a JOIN im_message m ON a.session_id=m.session_id AND a.seq=m.seq
LEFT JOIN im_transcript t ON a.session_id=t.session_id AND a.seq=t.seq
WHERE a.session_id=? AND a.seq=?
""",
                                                    (r, i) ->
                                                            new Entry(
                                                                    r.getString(1),
                                                                    r.getString(2),
                                                                    r.getString(3),
                                                                    r.getString(4),
                                                                    r.getObject(5, Long.class),
                                                                    r.getString(6)),
                                                    id,
                                                    seq)
                                            .stream()
                                            .findFirst()
                                            .orElseThrow(() -> new Problem(404, "FILE_NOT_FOUND"));
                            require(!actor.id().equals(row.author()), 403, "RECIPIENT_ONLY");
                            require(row.type().startsWith("audio/"), 400, "NOT_AUDIO");
                            if (row.text() != null)
                                return new Task(new Result("READY", row.text()), null, null);
                            require(model.supportsAudioRequests(), 503, "MODEL_AUDIO_UNAVAILABLE");
                            long now = now();
                            if (row.at() != null && row.lease() != null && row.at() > now)
                                return new Task(new Result("PENDING", null), null, null);
                            if (row.at() != null
                                    && row.lease() == null
                                    && (!retry || row.at() > now))
                                return new Task(
                                        new Result(
                                                "AUDIO_UNSUPPORTED".equals(row.failure())
                                                        ? "UNSUPPORTED"
                                                        : "FAILED",
                                                null),
                                        null,
                                        null);
                            String lease = id();
                            db.update(
                                    """
INSERT INTO im_transcript(session_id,seq,lease,available_at) VALUES(?,?,?,?)
ON DUPLICATE KEY UPDATE lease=VALUES(lease),available_at=VALUES(available_at),failure=NULL
""",
                                    id,
                                    seq,
                                    lease,
                                    now + 180000);
                            return new Task(
                                    new Result("PENDING", null),
                                    lease,
                                    sessions.download(actor, id, seq));
                        });
        if (task.lease() != null) {
            try {
                workers.execute(() -> transcribe(id, seq, task));
            } catch (RejectedExecutionException e) {
                failed(id, seq, task.lease());
                throw new Problem(503, "STT_BUSY");
            }
        }
        return task.result();
    }

    private void failed(String id, long seq, String lease) {
        db.update(
                "UPDATE im_transcript SET lease=NULL,available_at=? WHERE session_id=? AND seq=?"
                        + " AND lease=?",
                now() + 2000,
                id,
                seq,
                lease);
    }

    // Some compatibility gateways accept input_audio but silently drop its contents.
    // Check an independently known phrase before sending any customer recording.
    private synchronized boolean verifiedAudioInput() throws Exception {
        if (now() < audioCheckExpires) return audioVerified;
        try (var in = TranscriptionService.class.getResourceAsStream("/audio/input-check.wav")) {
            String heard =
                    model.audioText(java.util.Objects.requireNonNull(in).readAllBytes(), "wav")
                            .toLowerCase(java.util.Locale.ROOT)
                            .replaceAll("[^a-z0-9 ]", " ")
                            .replaceAll("\\s+", " ")
                            .strip();
            audioVerified = heard.matches(".*yellow (taxi|cab).*gate (seven|7).*");
            audioCheckExpires = now() + (audioVerified ? 3600000 : 60000);
            return audioVerified;
        }
    }

    private void transcribe(String id, long seq, Task task) {
        try {
            if (!verifiedAudioInput()) {
                db.update(
                        "UPDATE im_transcript SET"
                            + " lease=NULL,failure='AUDIO_UNSUPPORTED',available_at=? WHERE"
                            + " session_id=? AND seq=? AND lease=?",
                        audioCheckExpires,
                        id,
                        seq,
                        task.lease());
                return;
            }
            String type = task.audio().mediaType();
            String format = type.equals("audio/wav") ? "wav" : "mp3";
            byte[] recording =
                    type.equals("audio/wav") || type.equals("audio/mpeg")
                            ? task.audio().data()
                            : AudioEncoding.mp3(task.audio());
            String text = model.audioText(recording, format);
            if (text.isBlank() || text.length() > 80000)
                throw new IllegalStateException("NO_TRANSCRIPT");
            db.update(
                    "UPDATE im_transcript SET transcript=?,lease=NULL,available_at=0 WHERE"
                            + " session_id=? AND seq=? AND lease=?",
                    text,
                    id,
                    seq,
                    task.lease());
        } catch (Exception e) {
            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
                return;
            }
            failed(id, seq, task.lease());
            org.slf4j.LoggerFactory.getLogger(TranscriptionService.class)
                    .warn("IM transcription failed ({})", e.getClass().getSimpleName());
        }
    }
}
