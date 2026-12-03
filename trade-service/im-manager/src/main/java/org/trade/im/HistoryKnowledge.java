package org.trade.im;

import static org.trade.im.ImTypes.Session;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

@Component
class HistoryKnowledge {
    private final JdbcTemplate db;
    private final TransactionTemplate tx;

    HistoryKnowledge(JdbcTemplate db, TransactionTemplate tx) {
        this.db = db;
        this.tx = tx;
    }

    @Scheduled(fixedDelay = 30000)
    public void extract() {
        var ids =
                db.queryForList(
                        """
SELECT s.id FROM im_session s LEFT JOIN im_knowledge_history h ON h.session_id=s.id
WHERE s.kind='SUPPORT' AND s.state='CLOSED' AND COALESCE(h.after_seq,0)<s.seq
AND EXISTS (SELECT 1 FROM im_message m WHERE m.session_id=s.id AND m.kind='AGENT')
ORDER BY s.updated_at,s.id LIMIT 24
""",
                        String.class);
        for (String id : ids) tx.executeWithoutResult(status -> extractBatch(id));
    }

    private void extractBatch(String id) {
        Session session =
                db.queryForObject(
                        "SELECT * FROM im_session WHERE id=? FOR UPDATE",
                        ConversationService.SESSION,
                        id);
        db.update(
                """
                INSERT INTO im_knowledge_history(session_id,after_seq) VALUES(?,0)
                ON DUPLICATE KEY UPDATE session_id=im_knowledge_history.session_id
                """,
                id);
        long after =
                db.queryForObject(
                        "SELECT after_seq FROM im_knowledge_history WHERE session_id=? FOR UPDATE",
                        Long.class,
                        id);
        long end = Math.min(session.seq(), after + 128);
        if (after >= end) return;
        record Pair(String question, String answer) {}
        var pairs =
                db.query(
                        """
SELECT q.body,a.body FROM im_message a JOIN im_message q ON q.session_id=a.session_id
AND q.seq=(SELECT MAX(m.seq) FROM im_message m WHERE m.session_id=a.session_id
    AND m.seq<a.seq AND m.kind<>'SYSTEM')
WHERE a.session_id=? AND a.seq>? AND a.seq<=? AND a.kind='AGENT' AND q.kind='USER'
AND NOT EXISTS (SELECT 1 FROM im_attachment f WHERE f.session_id=a.session_id AND f.seq IN(q.seq,a.seq))
""",
                        (r, i) -> new Pair(r.getString(1), r.getString(2)),
                        id,
                        after,
                        end);
        String tenant =
                db.queryForObject("SELECT tenant FROM im_session WHERE id=?", String.class, id);
        for (Pair pair : pairs) {
            String question = KnowledgeService.redact(pair.question()).strip();
            String answer = KnowledgeService.redact(pair.answer()).strip();
            if (question.isEmpty()
                    || question.length() > 255
                    || answer.isEmpty()
                    || answer.length() > 4000
                    || ConversationService.requestsHuman(question)) continue;
            String key =
                    String.join("\u001f", "history", session.brand(), session.language(), question);
            String faqId =
                    UUID.nameUUIDFromBytes(
                                    (tenant + "\u001f" + key).getBytes(StandardCharsets.UTF_8))
                            .toString();
            // Repeated pairs and replays must not overwrite an editor's revisions or publication
            // state.
            db.update(
                    """
                    INSERT INTO im_faq(id,tenant,brand,language,question,answer,published)
                    VALUES(?,?,?,?,?,?,FALSE) ON DUPLICATE KEY UPDATE id=im_faq.id
                    """,
                    faqId,
                    tenant,
                    session.brand(),
                    session.language(),
                    question,
                    answer);
        }
        db.update("UPDATE im_knowledge_history SET after_seq=? WHERE session_id=?", end, id);
    }
}
