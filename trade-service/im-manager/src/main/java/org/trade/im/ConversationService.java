package org.trade.im;

import static org.trade.im.ImTypes.*;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Service
@Transactional
public class ConversationService {
    private static final java.util.Set<String> HUMAN_REQUESTS =
            java.util.Set.of(
                    "人工",
                    "转人工",
                    "人工客服",
                    "轉人工",
                    "真人客服",
                    "human",
                    "agent",
                    "human agent",
                    "talk to a person",
                    "live agent",
                    "オペレーター",
                    "有人対応",
                    "nhân viên",
                    "gặp nhân viên",
                    "เจ้าหน้าที่",
                    "ติดต่อเจ้าหน้าที่",
                    "hubungi pegawai",
                    "hubungi petugas");
    private final JdbcTemplate db;
    private final ImIdentity identity;
    private final KnowledgeService knowledge;
    private final boolean aiEnabled;
    static final RowMapper<Session> SESSION =
            (r, i) ->
                    new Session(
                            r.getString("id"),
                            r.getString("brand"),
                            r.getString("kind"),
                            r.getString("customer"),
                            r.getString("peer"),
                            r.getString("state"),
                            r.getString("agent"),
                            r.getString("language"),
                            r.getInt("version"),
                            r.getLong("seq"),
                            r.getString("reason"),
                            r.getLong("updated_at"));
    private static final String MESSAGE_SELECT =
            """
            SELECT m.*, a.filename,a.media_type,a.file_size FROM im_message m
            LEFT JOIN im_attachment a ON a.session_id=m.session_id AND a.seq=m.seq
            """;

    private static Attachment attachment(java.sql.ResultSet row) throws java.sql.SQLException {
        String name = row.getString("filename");
        return name == null
                ? null
                : new Attachment(name, row.getString("media_type"), row.getInt("file_size"));
    }

    static final RowMapper<Message> MESSAGE =
            (r, i) ->
                    new Message(
                            r.getLong("seq"),
                            r.getString("author"),
                            r.getString("kind"),
                            r.getString("body"),
                            r.getLong("created_at"),
                            attachment(r));

    ConversationService(
            JdbcTemplate db,
            ImIdentity identity,
            KnowledgeService knowledge,
            @Value("${im.ai-enabled:true}") boolean aiEnabled) {
        this.db = db;
        this.identity = identity;
        this.knowledge = knowledge;
        this.aiEnabled = aiEnabled;
    }

    Session load(String tenant, String sessionId, boolean lock) {
        return db
                .query(
                        "SELECT * FROM im_session WHERE tenant=? AND id=?"
                                + (lock ? " FOR UPDATE" : ""),
                        SESSION,
                        tenant,
                        sessionId)
                .stream()
                .findFirst()
                .orElseThrow(() -> new Problem(404, "SESSION_NOT_FOUND"));
    }

    @Transactional(isolation = Isolation.REPEATABLE_READ)
    public Session open(Actor actor, String locale) {
        String requested = language(locale);
        Session session = create(actor, null, requested);
        if (locale == null || locale.isBlank() || requested.equals(session.language())) return session;

        // Keep the conversation, assignment and optimistic version when switching UI language.
        db.update(
                "UPDATE im_session SET language=? WHERE tenant=? AND brand=? AND id=?"
                        + " AND customer=? AND kind='SUPPORT' AND active_key IS NOT NULL",
                requested,
                actor.tenant(),
                actor.brand(),
                session.id(),
                actor.id());
        return load(actor.tenant(), session.id(), true);
    }

    @Transactional(isolation = Isolation.REPEATABLE_READ)
    public Session openGuest(String token, String locale) {
        return open(identity.guest(token, true), locale);
    }

    Session create(Actor actor, String peer, String locale) {
        boolean direct = peer != null;
        String key =
                direct
                        ? "dm:"
                                + String.join(
                                        "/",
                                        java.util.stream.Stream.of(actor.id(), peer)
                                                .sorted()
                                                .toList())
                        : "support:" + actor.id();
        if (direct) {
            db.update(
                    """
INSERT INTO im_session(id,tenant,brand,kind,customer,peer,active_key,state,language,updated_at)
VALUES(?,?,?,'DIRECT',?,?,?,'DIRECT',?,?) ON DUPLICATE KEY UPDATE active_key=im_session.active_key
""",
                    id(),
                    actor.tenant(),
                    actor.brand(),
                    actor.id(),
                    peer,
                    key,
                    locale,
                    now());
        } else {
            var existing =
                    db.query(
                            "SELECT * FROM im_session WHERE tenant=? AND brand=? AND active_key=?",
                            SESSION,
                            actor.tenant(),
                            actor.brand(),
                            key);
            if (!existing.isEmpty()) return resumeAutomaticQueue(actor, existing.get(0));
            if (db.queryForList(
                            "SELECT 1 FROM im_brand WHERE tenant=? AND brand=?",
                            Integer.class,
                            actor.tenant(),
                            actor.brand())
                    .isEmpty()) {
                db.update(
                        "INSERT INTO im_brand(tenant,brand,ai_enabled) VALUES(?,?,TRUE) ON"
                                + " DUPLICATE KEY UPDATE brand=im_brand.brand",
                        actor.tenant(),
                        actor.brand());
            }
            // Under InnoDB REPEATABLE READ, INSERT ... SELECT holds a shared lock on the
            // source policy until commit. Independent openers share it; a policy change waits.
            db.update(
                    """
INSERT INTO im_session(id,tenant,brand,kind,customer,active_key,state,language,updated_at)
SELECT ?,b.tenant,b.brand,'SUPPORT',?,?,'AI',?,?
FROM im_brand b WHERE b.tenant=? AND b.brand=?
ON DUPLICATE KEY UPDATE active_key=im_session.active_key
""",
                    id(),
                    actor.id(),
                    key,
                    locale,
                    now(),
                    actor.tenant(),
                    actor.brand());
        }
        return db.queryForObject(
                "SELECT * FROM im_session WHERE tenant=? AND brand=? AND active_key=? FOR UPDATE",
                SESSION,
                actor.tenant(),
                actor.brand(),
                key);
    }

    public List<Session> list(Actor actor, long before, String cursor) {
        long time = before <= 0 ? Long.MAX_VALUE : before;
        String lastId = cursor == null ? "~" : cursor;
        return db.query(
                """
SELECT * FROM im_session WHERE tenant=? AND brand=? AND (customer=? OR peer=?)
AND (updated_at<? OR (updated_at=? AND id<?)) ORDER BY updated_at DESC,id DESC LIMIT 50
""",
                SESSION,
                actor.tenant(),
                actor.brand(),
                actor.id(),
                actor.id(),
                time,
                time,
                lastId);
    }

    public List<Session> desk(Actor staff, String tab, long before, String cursor) {
        require(staff.staff(), 403, "DESK_FORBIDDEN");
        db.update(
                "UPDATE im_session SET agent_seen_at=? WHERE tenant=? AND state='HUMAN' AND agent=?"
                        + " AND agent_seen_at<?",
                now(),
                staff.tenant(),
                staff.id(),
                now() - 30000);
        String filter =
                switch (text(tab, 16)) {
                    case "waiting" ->
                            "state='WAITING' AND reason IS NOT NULL AND reason NOT IN"
                                + " ('NO_KNOWLEDGE','AI_UNAVAILABLE','AI_DISABLED','AI_BUSY','ATTACHMENT_REVIEW')";
                    case "mine" -> "state='HUMAN' AND agent=?";
                    case "active" -> {
                        require(staff.supervisor(), 403, "DESK_FORBIDDEN");
                        yield "state<>'CLOSED'";
                    }
                    case "history" ->
                            staff.supervisor() ? "state='CLOSED'" : "state='CLOSED' AND agent=?";
                    default -> throw new Problem(400, "INVALID_TAB");
                };
        var args = new java.util.ArrayList<Object>();
        args.add(staff.tenant());
        if (!staff.supervisor()) {
            filter =
                    "(brand='default' OR EXISTS (SELECT 1 FROM im_queue_agent q WHERE"
                        + " q.tenant=im_session.tenant AND q.brand=im_session.brand AND q.actor=?))"
                        + " AND "
                            + filter;
            args.add(staff.id());
        }
        if (tab.equals("mine") || tab.equals("history") && !staff.supervisor())
            args.add(staff.id());
        long time = before <= 0 ? Long.MAX_VALUE : before;
        args.add(time);
        args.add(time);
        args.add(cursor == null ? "~" : cursor);
        return db.query(
                "SELECT * FROM im_session WHERE tenant=? AND kind='SUPPORT' AND "
                        + filter
                        + " AND (updated_at<? OR (updated_at=? AND id<?)) ORDER BY updated_at"
                        + " DESC,id DESC LIMIT 50",
                SESSION,
                args.toArray());
    }

    // Only queues created automatically by older releases may be resumed on customer activity.
    private Session resumeAutomaticQueue(Actor actor, Session current) {
        if (actor.staff() || !automaticQueue(current)) return current;
        Session locked = load(actor.tenant(), current.id(), true);
        if (automaticQueue(locked)) {
            change(locked, "AI", null, "AI_RESUMED", "system");
            return load(actor.tenant(), current.id(), false);
        }
        return locked;
    }

    private boolean automaticQueue(Session s) {
        return s.state().equals("WAITING")
                && (s.reason() == null
                        || java.util.Set.of(
                                        "NO_KNOWLEDGE",
                                        "AI_UNAVAILABLE",
                                        "AI_DISABLED",
                                        "AI_BUSY",
                                        "ATTACHMENT_REVIEW")
                                .contains(s.reason()));
    }

    static boolean requestsHuman(String message) {
        String clean =
                message.strip().toLowerCase(java.util.Locale.ROOT).replaceAll("[。.!！?？]+$", "");
        return HUMAN_REQUESTS.contains(clean)
                || clean.matches("(我要|我想要|我需要)(一位|一个|一個)?(人工|真人)(客服|坐席|服务|服務)?")
                || clean.matches(
                        "(请|請|麻烦|麻煩|我要|我想|我需要|帮我|幫我)*(转接|轉接|转|轉|联系|聯繫|找|接入)(一下|一位|个|個)?(人工|真人)(客服|坐席|服务|服務)?(谢谢|謝謝|吗|嗎)?")
                || clean.matches(
                        "(please )?(connect me to|transfer me to|i (want|need) to (speak|talk) to)"
                            + " (a |an )?(human|person|live agent|human agent)");
    }

    void unavailable(Session s) {
        append(
                s,
                "system",
                "SYSTEM",
                id(),
                switch (s.language()) {
                    case "zh-CN", "zh" -> "AI 暂时无法回答，请稍后再发一次，或点击「转人工」。";
                    case "zh-TW" -> "AI 暫時無法回答，請稍後再試或轉接人工客服。";
                    case "ja-JP" -> "現在AIは応答できません。後でもう一度試すか、担当者にお問い合わせください。";
                    case "id-ID" -> "AI sedang tidak tersedia. Coba lagi nanti atau hubungi agen.";
                    case "ms-MY" -> "AI tidak tersedia buat masa ini. Cuba lagi atau hubungi ejen.";
                    case "th-TH" -> "AI ไม่พร้อมตอบในขณะนี้ โปรดลองอีกครั้งหรือติดต่อเจ้าหน้าที่";
                    case "vi-VN" -> "AI tạm thời không thể trả lời. Hãy thử lại hoặc liên hệ nhân viên.";
                    default -> "AI is temporarily unavailable. Please try again or request a person.";
                });
    }

    void checkRead(Actor actor, Session s) {
        if (actor.staff()) {
            require(inQueue(actor, s), 403, "QUEUE_FORBIDDEN");
            require(
                    s.kind().equals("SUPPORT")
                            && (actor.supervisor()
                                    || actor.id().equals(s.agent())
                                    || s.state().equals("WAITING")),
                    403,
                    "SESSION_FORBIDDEN");
        } else
            require(
                    s.brand().equals(actor.brand()) && s.participant(actor.id()),
                    403,
                    "SESSION_FORBIDDEN");
    }

    @Transactional(
            propagation = org.springframework.transaction.annotation.Propagation.SUPPORTS,
            readOnly = true)
    public ThreadView participantThread(Actor actor, String id, long after) {
        require(!actor.staff(), 403, "SESSION_FORBIDDEN");
        return db.query(
                """
SELECT s.*, m.seq AS message_seq,m.kind AS message_kind,m.author,m.body,m.created_at,a.filename,a.media_type,a.file_size,
    COALESCE(r.read_seq,0) AS own_read,
    COALESCE((SELECT MAX(other.read_seq) FROM im_reader other
        WHERE other.session_id=s.id AND other.actor<>?),0) AS other_read
FROM im_session s LEFT JOIN im_reader r ON r.session_id=s.id AND r.actor=?
    LEFT JOIN im_message m ON m.session_id=s.id AND m.seq>?
    LEFT JOIN im_attachment a ON a.session_id=m.session_id AND a.seq=m.seq
WHERE s.id=? AND s.tenant=? AND s.brand=? AND (s.customer=? OR s.peer=?)
ORDER BY m.seq LIMIT 100
""",
                rs -> {
                    if (!rs.next()) throw new Problem(404, "SESSION_NOT_FOUND");
                    Session session = SESSION.mapRow(rs, 0);
                    long own = rs.getLong("own_read"), other = rs.getLong("other_read");
                    var messages = new java.util.ArrayList<Message>();
                    do {
                        if (rs.getObject("message_seq") != null)
                            messages.add(
                                    new Message(
                                            rs.getLong("message_seq"),
                                            rs.getString("author"),
                                            rs.getString("message_kind"),
                                            rs.getString("body"),
                                            rs.getLong("created_at"),
                                            attachment(rs)));
                    } while (rs.next());
                    return new ThreadView(session, messages, own, other);
                },
                actor.id(),
                actor.id(),
                Math.max(0, after),
                id,
                actor.tenant(),
                actor.brand(),
                actor.id(),
                actor.id());
    }

    public ThreadView thread(Actor actor, String sessionId, long after) {
        if (!actor.staff()) return participantThread(actor, sessionId, after);
        Session s = load(actor.tenant(), sessionId, false);
        checkRead(actor, s);
        List<Message> messages =
                db.query(
                        MESSAGE_SELECT
                                + " WHERE m.session_id=? AND m.seq>? ORDER BY m.seq LIMIT"
                                + " 100",
                        MESSAGE,
                        s.id(),
                        Math.max(0, after));
        Long own =
                db.queryForObject(
                        "SELECT COALESCE(MAX(read_seq),0) FROM im_reader WHERE session_id=? AND"
                                + " actor=?",
                        Long.class,
                        s.id(),
                        actor.id());
        Long other =
                actor.staff()
                        ? db.queryForObject(
                                "SELECT COALESCE(MAX(read_seq),0) FROM im_reader WHERE session_id=?"
                                        + " AND actor=?",
                                Long.class,
                                s.id(),
                                s.customer())
                        : db.queryForObject(
                                "SELECT COALESCE(MAX(read_seq),0) FROM im_reader WHERE session_id=?"
                                        + " AND actor<>?",
                                Long.class,
                                s.id(),
                                actor.id());
        if (actor.staff() && actor.id().equals(s.agent()) && s.state().equals("HUMAN"))
            db.update(
                    "UPDATE im_session SET agent_seen_at=? WHERE id=? AND agent=? AND state='HUMAN'"
                            + " AND agent_seen_at<?",
                    now(),
                    s.id(),
                    actor.id(),
                    now() - 30000);
        return new ThreadView(s, messages, own, other);
    }

    public void read(Actor actor, String sessionId, long seq) {
        Session s = load(actor.tenant(), sessionId, true);
        checkRead(actor, s);
        if (actor.staff() && !actor.id().equals(s.agent())) return;
        require(seq >= 0 && seq <= s.seq(), 400, "INVALID_CURSOR");
        db.update(
                """
                INSERT INTO im_reader(session_id,actor,read_seq) VALUES(?,?,?)
                ON DUPLICATE KEY UPDATE read_seq=GREATEST(read_seq,?)
                """,
                s.id(),
                actor.id(),
                seq,
                seq);
    }

    public Message send(Actor actor, String sessionId, String clientId, String body) {
        return send(actor, sessionId, clientId, body, null);
    }

    public Message send(
            Actor actor, String sessionId, String clientId, String body, ImUpload upload) {
        body = upload != null && (body == null || body.isBlank()) ? "" : text(body, 4000);
        require(
                clientId != null && clientId.matches("[a-zA-Z0-9_-]{1,64}"),
                400,
                "INVALID_MESSAGE_ID");
        Session s = load(actor.tenant(), sessionId, true);
        checkRead(actor, s);
        List<Message> prior =
                db.query(
                        MESSAGE_SELECT + " WHERE m.session_id=? AND m.author=? AND m.client_id=?",
                        MESSAGE,
                        s.id(),
                        actor.id(),
                        clientId);
        if (!prior.isEmpty()) {
            Message saved = prior.get(0);
            require(
                    saved.body().equals(body)
                            && Objects.equals(
                                    saved.attachment(), upload == null ? null : upload.info()),
                    409,
                    "ID_ALREADY_USED");
            if (upload != null) {
                String digest =
                        db.queryForObject(
                                "SELECT sha256 FROM im_attachment WHERE session_id=? AND seq=?",
                                String.class,
                                s.id(),
                                saved.seq());
                require(upload.digest().equals(digest), 409, "ID_ALREADY_USED");
            }
            return prior.get(0);
        }
        require(!s.state().equals("CLOSED"), 409, "SESSION_CLOSED");
        if (actor.staff())
            require(
                    s.state().equals("HUMAN") && actor.id().equals(s.agent()),
                    403,
                    "CLAIM_REQUIRED");
        if (s.kind().equals("DIRECT"))
            require(!blocked(actor.tenant(), s.customer(), s.peer()), 403, "CONTACT_BLOCKED");
        identity.limit("send:" + actor.tenant() + ":" + actor.id(), 60);
        s = resumeAutomaticQueue(actor, s);
        Message m = append(s, actor.id(), actor.staff() ? "AGENT" : "USER", clientId, body);
        if (upload != null) {
            Attachment file = upload.info();
            db.update(
                    "INSERT INTO"
                        + " im_attachment(session_id,seq,filename,media_type,file_size,sha256,content)"
                        + " VALUES(?,?,?,?,?,?,?)",
                    s.id(),
                    m.seq(),
                    file.name(),
                    file.mediaType(),
                    file.size(),
                    upload.digest(),
                    upload.bytes());
            m = new Message(m.seq(), m.author(), m.kind(), m.body(), m.createdAt(), file);
        }
        if (s.state().equals("AI") && !actor.staff()) {
            if (requestsHuman(body))
                change(
                        load(actor.tenant(), s.id(), false),
                        "WAITING",
                        null,
                        "USER_REQUEST",
                        actor.id());
            else if (upload != null && body.isBlank()) {
                append(
                        load(actor.tenant(), s.id(), false),
                        "ai",
                        "AI",
                        "attachment_" + m.seq(),
                        switch (s.language()) {
                            case "zh-CN", "zh" -> "已收到附件，请用文字说明需要我帮您解决什么问题。";
                            case "zh-TW" -> "已收到附件，請用文字說明您需要什麼協助。";
                            case "ja-JP" -> "添付ファイルを受け取りました。ご用件を文章でお知らせください。";
                            case "id-ID" -> "Lampiran diterima. Jelaskan bantuan yang Anda perlukan melalui pesan.";
                            case "ms-MY" -> "Lampiran diterima. Nyatakan bantuan yang anda perlukan dalam mesej.";
                            case "th-TH" -> "ได้รับไฟล์แนบแล้ว โปรดพิมพ์ข้อความอธิบายสิ่งที่ต้องการให้ช่วย";
                            case "vi-VN" -> "Đã nhận tệp đính kèm. Hãy nhắn tin mô tả vấn đề bạn cần hỗ trợ.";
                            default -> "Attachment received. What would you like help with? Please describe it in a message.";
                        });
            } else if (aiEnabled(actor.tenant(), s.brand())) {
                var exact = knowledge.exact(actor.tenant(), s.brand(), s.language(), body);
                if (exact.isPresent()) {
                    Faq faq = exact.get();
                    append(
                            s,
                            m.seq() + 1,
                            "ai",
                            "AI",
                            faq.id() + "_" + faq.revision() + "_" + m.seq(),
                            faq.answer());
                } else {
                    enqueue(s, "AI", m.seq());
                }
            } else {
                unavailable(load(actor.tenant(), s.id(), false));
            }
        }
        return m;
    }

    record Download(String filename, String mediaType, byte[] data) {}

    @Transactional(readOnly = true)
    public Download download(Actor actor, String sessionId, long seq) {
        checkRead(actor, load(actor.tenant(), sessionId, false));
        return db
                .query(
                        "SELECT filename,media_type,content FROM im_attachment WHERE session_id=?"
                                + " AND seq=?",
                        (r, i) -> new Download(r.getString(1), r.getString(2), r.getBytes(3)),
                        sessionId,
                        seq)
                .stream()
                .findFirst()
                .orElseThrow(() -> new Problem(404, "FILE_NOT_FOUND"));
    }

    Message append(Session s, String author, String kind, String clientId, String body) {
        return append(s, s.seq() + 1, author, kind, clientId, body);
    }

    private Message append(
            Session s, long seq, String author, String kind, String clientId, String body) {
        long time = now();
        db.update(
                "INSERT INTO im_message(session_id,seq,author,kind,client_id,body,created_at)"
                        + " VALUES(?,?,?,?,?,?,?)",
                s.id(),
                seq,
                author,
                kind,
                clientId,
                body,
                time);
        db.update("UPDATE im_session SET seq=?,updated_at=? WHERE id=?", seq, time, s.id());
        enqueue(s, "PUSH", seq);
        return new Message(seq, author, kind, body, time);
    }

    void enqueue(Session s, String kind, long seq) {
        db.update(
                "INSERT INTO im_work(id,session_id,kind,seq,version,available_at)"
                        + " VALUES(?,?,?,?,?,?)",
                id(),
                s.id(),
                kind,
                seq,
                s.version(),
                now());
    }

    public Session action(
            Actor actor, String sessionId, String action, int expected, String target) {
        Session s = load(actor.tenant(), sessionId, true);
        require(s.kind().equals("SUPPORT"), 409, "SUPPORT_ONLY");
        require(
                actor.staff()
                        ? inQueue(actor, s)
                        : s.brand().equals(actor.brand()) && s.customer().equals(actor.id()),
                403,
                "SESSION_FORBIDDEN");
        require(s.version() == expected && !s.state().equals("CLOSED"), 409, "STATE_CHANGED");
        boolean owner = actor.staff() && (actor.supervisor() || actor.id().equals(s.agent()));
        switch (action) {
            case "handoff" -> {
                require(!actor.staff() && s.state().equals("AI"), 409, "STATE_CHANGED");
                change(s, "WAITING", null, "USER_REQUEST", actor.id());
            }
            case "claim" -> {
                require(
                        actor.staff() && s.state().equals("WAITING") && !automaticQueue(s),
                        409,
                        "CLAIM_UNAVAILABLE");
                change(s, "HUMAN", actor.id(), "CLAIMED", actor.id());
            }
            case "queue", "ai", "transfer" -> {
                require(owner && s.state().equals("HUMAN"), 403, "CLAIM_REQUIRED");
                if (action.equals("transfer")) {
                    require(
                            target != null
                                    && target.matches("[0-9]{1,19}")
                                    && staffExists(actor.tenant(), target)
                                    && allowedAgent(actor.tenant(), s.brand(), target),
                            400,
                            "INVALID_AGENT");
                    change(s, "HUMAN", "u:" + target, "TRANSFERRED", actor.id());
                } else if (action.equals("ai")) {
                    require(aiEnabled(actor.tenant(), s.brand()), 409, "AI_DISABLED");
                    change(s, "AI", null, "AI_RESUMED", actor.id());
                } else change(s, "WAITING", null, "REQUEUED", actor.id());
            }
            case "close" -> {
                require(!actor.staff() || owner, 403, "CLAIM_REQUIRED");
                change(s, "CLOSED", s.agent(), "CLOSED", actor.id());
            }
            default -> throw new Problem(400, "INVALID_ACTION");
        }
        return load(actor.tenant(), s.id(), false);
    }

    boolean aiEnabled(String tenant, String brand) {
        return aiEnabled
                && db
                        .queryForList(
                                "SELECT ai_enabled FROM im_brand WHERE tenant=? AND brand=?",
                                Boolean.class,
                                tenant,
                                brand)
                        .stream()
                        .findFirst()
                        .orElse(true);
    }

    private boolean inQueue(Actor staff, Session s) {
        return staff.supervisor()
                || allowedAgent(staff.tenant(), s.brand(), staff.id().substring(2));
    }

    private boolean allowedAgent(String tenant, String brand, String userId) {
        if (brand.equals("default")) return true;
        return db.queryForObject(
                        "SELECT count(*) FROM im_queue_agent WHERE tenant=? AND brand=? AND"
                                + " actor=?",
                        Integer.class,
                        tenant,
                        brand,
                        "u:" + userId)
                > 0;
    }

    public void configure(Actor staff, String brand, boolean enabled) {
        require(staff.supervisor(), 403, "SUPERVISOR_REQUIRED");
        require(brand != null && brand.matches("[a-zA-Z0-9_-]{1,32}"), 400, "INVALID_BRAND");
        db.update(
                "INSERT INTO im_brand(tenant,brand,ai_enabled) VALUES(?,?,?) ON DUPLICATE KEY"
                        + " UPDATE ai_enabled=?",
                staff.tenant(),
                brand,
                enabled,
                enabled);
    }

    public void grantQueue(Actor staff, String brand, String userId, boolean grant) {
        require(staff.supervisor(), 403, "SUPERVISOR_REQUIRED");
        require(
                brand != null && brand.matches("[a-zA-Z0-9_-]{1,32}") && !brand.equals("default"),
                400,
                "INVALID_BRAND");
        require(userId != null && userId.matches("[0-9]{1,19}"), 400, "INVALID_AGENT");
        if (grant) {
            require(staffExists(staff.tenant(), userId), 400, "INVALID_AGENT");
            db.update(
                    "INSERT INTO im_queue_agent(tenant,brand,actor) VALUES(?,?,?) ON DUPLICATE KEY"
                            + " UPDATE actor=im_queue_agent.actor",
                    staff.tenant(),
                    brand,
                    "u:" + userId);
        } else {
            db.update(
                    "DELETE FROM im_queue_agent WHERE tenant=? AND brand=? AND actor=?",
                    staff.tenant(),
                    brand,
                    "u:" + userId);
            for (Session s :
                    db.query(
                            "SELECT * FROM im_session WHERE tenant=? AND brand=? AND state='HUMAN'"
                                    + " AND agent=? FOR UPDATE",
                            SESSION,
                            staff.tenant(),
                            brand,
                            "u:" + userId)) change(s, "WAITING", null, "REQUEUED", staff.id());
        }
    }

    boolean staffExists(String tenant, String userId) {
        return identity.deskLevel(tenant, userId, null) > 0;
    }

    void change(Session s, String state, String agent, String reason, String actor) {
        db.update(
                """
                UPDATE im_session SET state=?,agent=?,reason=?,version=version+1,agent_seen_at=?,
                active_key=CASE WHEN ?='CLOSED' THEN NULL ELSE active_key END WHERE id=?
                """,
                state,
                agent,
                reason,
                now(),
                state,
                s.id());
        append(s, actor, "SYSTEM", id(), reason);
    }

    boolean blocked(String tenant, String a, String b) {
        return db.queryForObject(
                        "SELECT count(*) FROM im_block WHERE tenant=? AND ((actor=? AND peer=?) OR"
                                + " (actor=? AND peer=?))",
                        Integer.class,
                        tenant,
                        a,
                        b,
                        b,
                        a)
                > 0;
    }

    public void claimGuest(Actor actor, String token) {
        Actor guest = identity.guest(token);
        require(
                actor.tenant().equals(guest.tenant()) && actor.brand().equals(guest.brand()),
                403,
                "SESSION_FORBIDDEN");
        require(
                db.update("DELETE FROM im_guest WHERE digest=?", ImIdentity.digest(token)) == 1,
                409,
                "STATE_CHANGED");
        // Keep an existing signed-in conversation and the guest transcript independently
        // accessible.
        for (Session s :
                db.query(
                        "SELECT * FROM im_session WHERE tenant=? AND customer=? FOR UPDATE",
                        SESSION,
                        guest.tenant(),
                        guest.id())) {
            if (!s.state().equals("CLOSED")) change(s, "CLOSED", s.agent(), "LINKED", actor.id());
            db.update("UPDATE im_session SET customer=? WHERE id=?", actor.id(), s.id());
            db.update(
                    "UPDATE im_reader SET actor=? WHERE session_id=? AND actor=?",
                    actor.id(),
                    s.id(),
                    guest.id());
        }
    }

    public String invite(Actor actor) {
        require(!actor.guest() && !actor.staff(), 403, "LOGIN_REQUIRED");
        identity.limit("invite:" + actor.tenant() + ":" + actor.id(), 10);
        String code = id();
        db.update(
                "INSERT INTO im_invite(digest,tenant,brand,inviter,expires_at) VALUES(?,?,?,?,?)",
                ImIdentity.digest(code),
                actor.tenant(),
                actor.brand(),
                actor.id(),
                now() + 600000);
        return code;
    }

    public Session accept(Actor actor, String code, String locale) {
        require(!actor.guest() && !actor.staff(), 403, "LOGIN_REQUIRED");
        String key = ImIdentity.digest(text(code, 64));
        List<String> peers =
                db.queryForList(
                        "SELECT inviter FROM im_invite WHERE digest=? AND tenant=? AND brand=? AND"
                                + " expires_at>? FOR UPDATE",
                        String.class,
                        key,
                        actor.tenant(),
                        actor.brand(),
                        now());
        require(!peers.isEmpty(), 404, "INVITE_EXPIRED");
        String peer = peers.get(0);
        require(
                !Objects.equals(peer, actor.id()) && !blocked(actor.tenant(), actor.id(), peer),
                403,
                "INVALID_CONTACT");
        db.update("DELETE FROM im_invite WHERE digest=?", key);
        return create(actor, peer, language(locale));
    }

    public void block(Actor actor, String sessionId, boolean blocked) {
        Session s = load(actor.tenant(), sessionId, true);
        require(
                s.kind().equals("DIRECT")
                        && s.brand().equals(actor.brand())
                        && s.participant(actor.id()),
                403,
                "SESSION_FORBIDDEN");
        String peer = s.customer().equals(actor.id()) ? s.peer() : s.customer();
        if (blocked)
            db.update(
                    "INSERT INTO im_block(tenant,actor,peer) VALUES(?,?,?) ON DUPLICATE KEY UPDATE"
                            + " peer=im_block.peer",
                    actor.tenant(),
                    actor.id(),
                    peer);
        else
            db.update(
                    "DELETE FROM im_block WHERE tenant=? AND actor=? AND peer=?",
                    actor.tenant(),
                    actor.id(),
                    peer);
    }
}
