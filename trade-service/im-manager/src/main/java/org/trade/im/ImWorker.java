package org.trade.im;

import static org.trade.im.ImTypes.*;

import io.micrometer.core.instrument.MeterRegistry;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springblade.core.plugin.mqtt.service.IMqttProducerService;
import org.springblade.core.plugin.mqtt.util.MqttUtil;
import org.springblade.core.plugin.mqtt.vo.*;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.scheduling.concurrent.CustomizableThreadFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.*;
import java.util.concurrent.*;

@Component
class ImWorker {
    private final JdbcTemplate db;
    private final NamedParameterJdbcTemplate named;
    private final TransactionTemplate tx;
    private final TransactionTemplate claimTx;
    private final Map<String, java.util.concurrent.atomic.AtomicLong> lag =
            Map.of(
                    "AI",
                    new java.util.concurrent.atomic.AtomicLong(),
                    "PUSH",
                    new java.util.concurrent.atomic.AtomicLong());
    private final ConversationService sessions;
    private final KnowledgeService knowledge;
    private final ObjectProvider<IMqttProducerService> mqtt;
    private static final Logger log = LoggerFactory.getLogger(ImWorker.class);

    private final MeterRegistry meters;
    private final ScheduledExecutorService modelPool;
    private final int modelWorkers;
    private final long queueWaitMillis;

    ImWorker(
            JdbcTemplate db,
            TransactionTemplate tx,
            ConversationService sessions,
            KnowledgeService knowledge,
            ObjectProvider<IMqttProducerService> mqtt,
            MeterRegistry meters,
            @Value("${im.ai-workers:4}") int modelWorkers,
            @Value("${im.ai-max-wait:60s}") java.time.Duration maxWait) {
        this.db = db;
        this.named = new NamedParameterJdbcTemplate(db);
        this.tx = tx;
        this.claimTx = new TransactionTemplate(Objects.requireNonNull(tx.getTransactionManager()));
        this.claimTx.setIsolationLevel(
                org.springframework.transaction.TransactionDefinition.ISOLATION_READ_COMMITTED);
        this.sessions = sessions;
        this.knowledge = knowledge;
        this.mqtt = mqtt;
        if (modelWorkers < 1 || modelWorkers > 64)
            throw new IllegalArgumentException("im.ai-workers must be between 1 and 64");
        if (maxWait.isNegative() || maxWait.isZero())
            throw new IllegalArgumentException("im.ai-max-wait must be positive");
        this.queueWaitMillis = maxWait.toMillis();
        this.modelWorkers = modelWorkers;
        this.modelPool =
                Executors.newScheduledThreadPool(
                        modelWorkers, new CustomizableThreadFactory("im-answer-"));
        this.meters = meters;
        lag.forEach(
                (kind, value) ->
                        io.micrometer.core.instrument.Gauge.builder(
                                        "im.work.overdue.seconds", value, v -> v.get())
                                .tag("kind", kind)
                                .register(meters));
    }

    @PostConstruct
    void start() {
        for (int i = 0; i < modelWorkers; i++) {
            modelPool.scheduleWithFixedDelay(
                    () -> {
                        try {
                            answer();
                        } catch (RuntimeException failure) {
                            retry("AI", failure);
                        }
                    },
                    i * 50L,
                    400,
                    TimeUnit.MILLISECONDS);
        }
    }

    @PreDestroy
    void stop() {
        modelPool.shutdownNow();
    }

    void answer() {
        for (int i = 0; i < 4 && !Thread.currentThread().isInterrupted(); i++) {
            var tasks = claim("AI", 1);
            if (tasks.isEmpty()) return;
            Work work = tasks.get(0);
            try {
                meters.timer("im.work.duration", "kind", "AI").record(() -> generate(work));
            } catch (RuntimeException e) {
                retry("AI", e);
            }
        }
    }

    private List<Work> claim(String kind, int limit) {
        return claimTx.execute(
                status -> {
                    String lease = id();
                    List<Work> tasks =
                            db.query(
                                    """
SELECT id,session_id,seq,version FROM im_work WHERE kind=? AND available_at<=?
ORDER BY available_at,id LIMIT ? FOR UPDATE SKIP LOCKED
""",
                                    (r, i) ->
                                            new Work(
                                                    r.getString(1),
                                                    r.getString(2),
                                                    kind,
                                                    r.getLong(3),
                                                    r.getInt(4),
                                                    lease),
                                    kind,
                                    now(),
                                    limit);
                    if (!tasks.isEmpty())
                        named.update(
                                "UPDATE im_work SET lease=:lease,available_at=:deadline WHERE id IN"
                                        + " (:ids)",
                                Map.of(
                                        "lease",
                                        lease,
                                        "deadline",
                                        now() + 45000,
                                        "ids",
                                        tasks.stream().map(Work::id).toList()));
                    return tasks;
                });
    }

    private void retry(String kind, RuntimeException failure) {
        meters.counter("im.work.retry", "kind", kind).increment();
        log.warn("IM {} task will retry ({})", kind, failure.getClass().getSimpleName());
    }

    private void generate(Work w) {
        String tenant = tenant(w);
        Session s = sessions.load(tenant, w.sessionId(), false);
        if (!current(s, w)) {
            done(w);
            return;
        }
        record Question(String body, long createdAt) {}
        Question question =
                db.queryForObject(
                        "SELECT body,created_at FROM im_message WHERE session_id=? AND seq=?",
                        (r, i) -> new Question(r.getString(1), r.getLong(2)),
                        s.id(),
                        w.seq());
        Optional<Faq> selected = Optional.empty();
        String reason = "NO_KNOWLEDGE";
        if (now() - question.createdAt() >= queueWaitMillis) {
            reason = "AI_BUSY";
        } else {
            try {
                selected = knowledge.answer(tenant, s.brand(), s.language(), question.body());
            } catch (Exception e) {
                if (e instanceof InterruptedException) {
                    Thread.currentThread().interrupt();
                    return;
                }
                reason = "AI_UNAVAILABLE";
            }
        }
        Faq faq = selected.orElse(null);
        String handoff = reason;
        if (faq == null) meters.counter("im.ai.handoff.candidate", "reason", handoff).increment();
        tx.executeWithoutResult(
                status -> {
                    Session locked = sessions.load(tenant, s.id(), true);
                    if (done(w) != 1 || !current(locked, w)) return;
                    if (!sessions.aiEnabled(tenant, s.brand()))
                        sessions.change(locked, "WAITING", null, "AI_DISABLED", "system");
                    else if (faq == null)
                        sessions.change(locked, "WAITING", null, handoff, "system");
                    else {
                        Integer valid =
                                db.queryForObject(
                                        "SELECT count(*) FROM im_faq WHERE tenant=? AND id=? AND"
                                                + " revision=? AND published=TRUE",
                                        Integer.class,
                                        tenant,
                                        faq.id(),
                                        faq.revision());
                        if (valid == null || valid == 0)
                            sessions.change(locked, "WAITING", null, "NO_KNOWLEDGE", "system");
                        else
                            sessions.append(
                                    locked,
                                    "ai",
                                    "AI",
                                    faq.id() + "_" + faq.revision() + "_" + w.seq(),
                                    faq.answer());
                    }
                });
    }

    private boolean current(Session s, Work w) {
        return s.state().equals("AI") && s.version() == w.version() && s.seq() == w.seq();
    }

    private int done(Work w) {
        return db.update("DELETE FROM im_work WHERE id=? AND lease=?", w.id(), w.lease());
    }

    private String tenant(Work w) {
        return db.queryForObject(
                "SELECT tenant FROM im_session WHERE id=?", String.class, w.sessionId());
    }

    record PushTarget(String tenant, Session session) {}

    @Scheduled(fixedDelay = 150)
    public void push() {
        var batch = claim("PUSH", 128);
        if (batch.isEmpty()) return;
        meters.timer("im.work.duration", "kind", "PUSH").record(() -> publishBatch(batch));
    }

    private void publishBatch(List<Work> batch) {
        var ids = batch.stream().map(Work::sessionId).distinct().toList();
        Map<String, PushTarget> targets = new HashMap<>();
        named.query(
                "SELECT * FROM im_session WHERE id IN (:ids)",
                Map.of("ids", ids),
                rs -> {
                    Session s = ConversationService.SESSION.mapRow(rs, 0);
                    targets.put(s.id(), new PushTarget(rs.getString("tenant"), s));
                });
        List<String> acknowledged = new ArrayList<>();
        var producer = mqtt.getIfAvailable();
        for (Work w : batch) {
            var target = targets.get(w.sessionId());
            try {
                if (target != null && notifyClients(w, target, producer)) acknowledged.add(w.id());
            } catch (RuntimeException e) {
                retry("PUSH", e);
            }
        }
        if (!acknowledged.isEmpty()) {
            String lease = batch.get(0).lease();
            // Exact PK deletes avoid InnoDB choosing a table scan for a large IN list.
            // That scan took next-key locks on unrelated messages being enqueued.
            var keys =
                    acknowledged.stream().sorted().map(key -> new Object[] {key, lease}).toList();
            claimTx.executeWithoutResult(
                    status -> db.batchUpdate("DELETE FROM im_work WHERE id=? AND lease=?", keys));
        }
    }

    private boolean notifyClients(Work w, PushTarget target, IMqttProducerService producer) {
        Session s = target.session();
        // Only the newest nudge is needed. Subscribers refill their own durable cursor.
        if (s.seq() > w.seq() || now() - s.updatedAt() > 300000) return true;
        String tenant = target.tenant();
        var recipients = new HashSet<>(Arrays.asList(s.customer(), s.peer(), s.agent()));
        for (String recipient : recipients) {
            if (recipient == null || recipient.startsWith("g:")) continue;
            String uid = recipient.substring(2);
            var header = new TopicHeader(w.id(), tenant, "system", "p2p");
            var body =
                    Map.of(
                            "toUserId",
                            uid,
                            "messageType",
                            1,
                            "extData",
                            Map.of("event", "im.updated"));
            if (producer == null
                    || !producer.sendToMqtt(
                            tenant,
                            MqttUtil.getRealTopic("message_topic_p2p", tenant + "_" + uid),
                            new TopicPackageData(header, body))) {
                meters.counter("im.push.unavailable").increment();
                return false;
            }
        }
        return true;
    }

    // Runs independently of blocked model calls. The CAS on available_at protects live leases.
    @Scheduled(fixedDelay = 2000)
    public void handoffOverdue() {
        long cutoff = now() - queueWaitMillis;
        var overdue =
                db.query(
                        "SELECT id,session_id,seq,version FROM im_work WHERE kind='AI' AND"
                                + " available_at<=? ORDER BY available_at,id LIMIT 64",
                        (r, i) ->
                                new Work(
                                        r.getString(1),
                                        r.getString(2),
                                        "AI",
                                        r.getLong(3),
                                        r.getInt(4),
                                        null),
                        cutoff);
        for (Work w : overdue) {
            tx.executeWithoutResult(
                    status -> {
                        Session s = sessions.load(tenant(w), w.sessionId(), true);
                        if (db.update(
                                                "DELETE FROM im_work WHERE id=? AND"
                                                        + " available_at<=?",
                                                w.id(),
                                                cutoff)
                                        == 1
                                && current(s, w)) {
                            sessions.change(s, "WAITING", null, "AI_BUSY", "system");
                            meters.counter("im.ai.queue.timeout").increment();
                        }
                    });
        }
    }

    @Scheduled(fixedDelay = 10000)
    public void measureLag() {
        lag.forEach(
                (kind, value) -> {
                    Long earliest =
                            db.queryForObject(
                                    "SELECT MIN(available_at) FROM im_work WHERE kind=?",
                                    Long.class,
                                    kind);
                    value.set(earliest == null ? 0 : Math.max(0, (now() - earliest) / 1000));
                });
    }

    @Scheduled(fixedDelay = 60000)
    public void cleanup() {
        long time = now();
        db.update("DELETE FROM im_guest WHERE expires_at<=?", time);
        db.update("DELETE FROM im_invite WHERE expires_at<=?", time);
        db.update("DELETE FROM im_quota WHERE minute_id<?", time / 60000 - 2);
        for (var row :
                db.queryForList(
                        "SELECT tenant,id FROM im_session WHERE state='HUMAN' AND agent_seen_at<?"
                                + " LIMIT 100",
                        time - 900000)) {
            tx.executeWithoutResult(
                    status -> {
                        Session s =
                                sessions.load(
                                        row.get("tenant").toString(),
                                        row.get("id").toString(),
                                        true);
                        if (db.queryForObject(
                                        "SELECT count(*) FROM im_session WHERE id=? AND"
                                                + " state='HUMAN' AND agent_seen_at<?",
                                        Integer.class,
                                        s.id(),
                                        time - 900000)
                                > 0) sessions.change(s, "WAITING", null, "AGENT_OFFLINE", "system");
                    });
        }
    }
}
