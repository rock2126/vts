package org.trade.im;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.trade.im.ImTypes.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpServer;

import org.junit.jupiter.api.*;
import org.springframework.beans.factory.support.DefaultListableBeanFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.*;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.support.TransactionTemplate;

import java.net.InetSocketAddress;
import java.util.concurrent.*;
import java.util.function.Supplier;

class ImFlowTest {
    final Actor user = new Actor("000000", "u:11", false, false);
    final Actor agent = new Actor("000000", "u:21", true, false);
    final Actor supervisor = new Actor("000000", "u:22", true, true);
    JdbcTemplate db;
    TransactionTemplate tx;
    ImIdentity identity;
    ConversationService chats;
    KnowledgeService faq;
    ImWorker worker;

    @BeforeEach
    void setup() {
        var ds =
                new DriverManagerDataSource(
                        "jdbc:h2:mem:"
                                + id()
                                + ";MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
                        "sa",
                        "");
        new ResourceDatabasePopulator(new ClassPathResource("db/im-schema.sql")).execute(ds);
        db = new JdbcTemplate(ds);
        tx = new TransactionTemplate(new DataSourceTransactionManager(ds));
        identity = new ImIdentity(db, new ImSites(new ObjectMapper(), "", "000000"));
        faq = new KnowledgeService(db, new ObjectMapper(), "", "");
        chats = new ConversationService(db, identity, faq, true);
        worker = worker(faq);
    }

    ImWorker worker(KnowledgeService service) {
        return new ImWorker(
                db,
                tx,
                chats,
                service,
                new DefaultListableBeanFactory()
                        .getBeanProvider(
                                org.springblade.core.plugin.mqtt.service.IMqttProducerService
                                        .class),
                new io.micrometer.core.instrument.simple.SimpleMeterRegistry(),
                2,
                java.time.Duration.ofSeconds(60));
    }

    <T> T commit(Supplier<T> work) {
        return tx.execute(status -> work.get());
    }

    @Test
    void onlyReceiverCanRequestSpeechAndCachedTextSurvivesRetry() throws Exception {
        var calls = new java.util.concurrent.atomic.AtomicInteger();
        var model =
                new KnowledgeService(db, new ObjectMapper(), "", "") {
                    @Override
                    boolean supportsAudioRequests() {
                        return true;
                    }

                    @Override
                    String audioText(byte[] bytes, String format) {
                        assertEquals("wav", format);
                        return calls.incrementAndGet() == 1
                                ? "The yellow taxi is waiting at gate seven."
                                : "语音测试";
                    }
                };
        var stt = new TranscriptionService(chats, tx, db, model);
        try {
            var upload =
                    ImUpload.from(
                            new org.springframework.mock.web.MockMultipartFile(
                                    "file",
                                    "voice.wav",
                                    "audio/wav",
                                    java.util.HexFormat.of().parseHex("524946460000000057415645")));
            String sid = commit(() -> chats.open(user, "zh-CN")).id();
            long seq = commit(() -> chats.send(user, sid, "voice", "", upload)).seq();
            assertEquals(
                    "audio/wav",
                    chats.thread(user, sid, 0).messages().get(0).attachment().mediaType());
            assertThrows(Problem.class, () -> stt.request(user, sid, seq, true));
            assertThrows(
                    Problem.class,
                    () ->
                            stt.request(
                                    new Actor(user.tenant(), "u:other", false, false),
                                    sid,
                                    seq,
                                    true));
            commit(() -> chats.action(user, sid, "handoff", 0, null));
            assertEquals("PENDING", stt.request(agent, sid, seq, true).state());
            var result = stt.request(agent, sid, seq, false);
            for (int i = 0; i < 100 && !result.state().equals("READY"); i++) {
                Thread.sleep(20);
                result = stt.request(agent, sid, seq, false);
            }
            assertEquals("语音测试", result.text());
            assertEquals(result, stt.request(agent, sid, seq, true));
            assertEquals(2, calls.get());
        } finally {
            stt.stop();
        }
    }

    @Test
    void incorrectCalibrationTranscriptDoesNotSendCustomerAudio() throws Exception {
        byte[] customer = java.util.HexFormat.of().parseHex("52494646000000005741564501");
        var calls = new java.util.concurrent.atomic.AtomicInteger();
        var model =
                new KnowledgeService(db, new ObjectMapper(), "", "") {
                    @Override
                    boolean supportsAudioRequests() {
                        return true;
                    }

                    @Override
                    String audioText(byte[] bytes, String format) {
                        assertFalse(java.util.Arrays.equals(bytes, customer));
                        calls.incrementAndGet();
                        return "an unrelated sentence";
                    }
                };
        var speech = new TranscriptionService(chats, tx, db, model);
        try {
            var upload =
                    ImUpload.from(
                            new org.springframework.mock.web.MockMultipartFile(
                                    "file", "voice.wav", "audio/wav", customer));
            String sid = commit(() -> chats.open(user, "en-US")).id();
            long seq = commit(() -> chats.send(user, sid, "voice", "", upload)).seq();
            commit(() -> chats.action(user, sid, "handoff", 0, null));
            var result = speech.request(agent, sid, seq, true);
            for (int i = 0; i < 100 && result.state().equals("PENDING"); i++) {
                Thread.sleep(20);
                result = speech.request(agent, sid, seq, false);
            }
            assertEquals("UNSUPPORTED", result.state());
            assertNull(result.text());
            assertEquals(result, speech.request(agent, sid, seq, true));
            assertEquals(1, calls.get());
        } finally {
            speech.stop();
        }
    }

    @Test
    void attachmentSizeTypeAndPrivateMessageIntegrity() throws Exception {
        byte[] content = new byte[ImUpload.LIMIT];
        byte[] signature = java.util.HexFormat.of().parseHex("89504e470d0a1a0a");
        System.arraycopy(signature, 0, content, 0, signature.length);
        var upload =
                ImUpload.from(
                        new org.springframework.mock.web.MockMultipartFile(
                                "file", "截图.png", "application/octet-stream", content));
        assertEquals("image/png", upload.info().mediaType());
        var tooBig =
                new org.springframework.mock.web.MockMultipartFile(
                        "file", "large", null, new byte[ImUpload.LIMIT + 1]);
        assertEquals(413, assertThrows(Problem.class, () -> ImUpload.from(tooBig)).code);
        assertEquals(
                "application/octet-stream",
                ImUpload.from(
                                new org.springframework.mock.web.MockMultipartFile(
                                        "file", "note.svg", "image/png", "<svg/>".getBytes()))
                        .info()
                        .mediaType());
        String sid = commit(() -> chats.open(user, "zh-CN")).id();
        String caption = "截图👩‍💻👍🏽";
        Message sent = commit(() -> chats.send(user, sid, "upload", caption, upload));
        assertEquals(sent, commit(() -> chats.send(user, sid, "upload", caption, upload)));
        var view = chats.thread(user, sid, 0);
        assertEquals(caption, view.messages().get(0).body());
        assertEquals(upload.info(), view.messages().get(0).attachment());
        assertEquals("AI", view.session().state());
        var queued =
                commit(() -> chats.action(user, sid, "handoff", view.session().version(), null));
        assertEquals(upload.info(), chats.thread(agent, sid, 0).messages().get(0).attachment());
        assertArrayEquals(content, chats.download(agent, sid, sent.seq()).data());
        assertThrows(
                Problem.class,
                () ->
                        chats.download(
                                new Actor(user.tenant(), "u:other", false, false),
                                sid,
                                sent.seq()));
        assertThrows(Problem.class, () -> commit(() -> chats.send(user, sid, "upload", caption)));
        content[100] = 42;
        var changed =
                ImUpload.from(
                        new org.springframework.mock.web.MockMultipartFile(
                                "file", "截图.png", null, content));
        assertThrows(
                Problem.class,
                () -> commit(() -> chats.send(user, sid, "upload", caption, changed)));
        assertThrows(
                Problem.class, () -> commit(() -> chats.send(agent, sid, "agentfile", "", upload)));
        commit(() -> chats.action(agent, sid, "claim", queued.version(), null));
        Message reply = commit(() -> chats.send(agent, sid, "agentfile", "", upload));
        assertEquals(upload.info(), reply.attachment());
        assertEquals(sent.seq() + 3, reply.seq());
    }

    @Test
    void changingLanguageKeepsSessionAndUsesLocalizedFaq() {
        faq.save(supervisor, new Faq(null, "ja-JP", "質問", "回答", 0, true));
        Session original = commit(() -> chats.open(user, "en-US"));
        Session localized = commit(() -> chats.open(user, "ja-JP"));
        assertEquals(original.id(), localized.id());
        assertEquals(original.version(), localized.version());
        assertEquals("ja-JP", localized.language());
        commit(() -> chats.send(user, localized.id(), "lang1", "質問"));
        assertEquals("回答", chats.thread(user, original.id(), 1).messages().get(0).body());
    }

    @Test
    void customerAiHumanAndReadReceipts() {
        faq.save(
                supervisor,
                new Faq(null, "en-US", "Where is support?", "In your account.", 0, true));
        Session s = commit(() -> chats.open(user, "en-US"));
        assertEquals(s.id(), commit(() -> chats.open(user, "en-US")).id());
        Message message = commit(() -> chats.send(user, s.id(), "m1", "Where is support?"));
        assertEquals(message, commit(() -> chats.send(user, s.id(), "m1", "Where is support?")));
        assertEquals(
                0,
                db.queryForObject("SELECT COUNT(*) FROM im_work WHERE kind='AI'", Integer.class));
        var answer = chats.thread(user, s.id(), 1);
        assertEquals("In your account.", answer.messages().get(0).body());
        commit(() -> chats.action(user, s.id(), "handoff", 0, null));
        assertEquals(1, chats.desk(agent, "waiting", 0, null).size());
        commit(() -> chats.action(agent, s.id(), "claim", 1, null));
        assertThrows(
                Problem.class,
                () -> commit(() -> chats.action(supervisor, s.id(), "claim", 1, null)));
        Message response = commit(() -> chats.send(agent, s.id(), "reply", "Let me check."));
        assertEquals(response, chats.thread(user, s.id(), response.seq() - 1).messages().get(0));
        commit(
                () -> {
                    chats.read(user, s.id(), response.seq());
                    return true;
                });
        assertEquals(response.seq(), chats.thread(agent, s.id(), response.seq()).otherReadSeq());
        commit(() -> chats.action(agent, s.id(), "close", 2, null));
        assertNotEquals(s.id(), commit(() -> chats.open(user, "en-US")).id());
        assertEquals(2, chats.list(user, 0, null).size());
    }

    @Test
    void concurrentClaimOnlyOneOwner() throws Exception {
        Session s = commit(() -> chats.open(user, "zh-CN"));
        commit(() -> chats.action(user, s.id(), "handoff", 0, null));
        var go = new CountDownLatch(1);
        var pool = Executors.newFixedThreadPool(2);
        try {
            var attempts =
                    java.util.stream.Stream.of(agent, supervisor)
                            .map(
                                    a ->
                                            pool.submit(
                                                    () -> {
                                                        go.await();
                                                        try {
                                                            commit(
                                                                    () ->
                                                                            chats.action(
                                                                                    a, s.id(),
                                                                                    "claim", 1,
                                                                                    null));
                                                            return 1;
                                                        } catch (Problem p) {
                                                            return 0;
                                                        }
                                                    }))
                            .toList();
            go.countDown();
            assertEquals(1, attempts.get(0).get() + attempts.get(1).get());
        } finally {
            pool.shutdownNow();
        }
    }

    @Test
    void lateModelResponseCannotEnterHumanConversation() throws Exception {
        var received = new CountDownLatch(1);
        var release = new CountDownLatch(1);
        var http = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        faq.save(
                supervisor,
                new Faq(null, "en-US", "How do I get help?", "Approved reply", 0, true));
        String faqId = faq.list(supervisor).get(0).id();
        http.createContext(
                "/api/chat",
                exchange -> {
                    exchange.getRequestBody().readAllBytes();
                    received.countDown();
                    try {
                        release.await(5, TimeUnit.SECONDS);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                    byte[] data =
                            new ObjectMapper()
                                    .writeValueAsBytes(
                                            java.util.Map.of(
                                                    "message",
                                                    java.util.Map.of(
                                                            "content",
                                                            "{\"id\":\"" + faqId + "\"}")));
                    exchange.sendResponseHeaders(200, data.length);
                    try (var out = exchange.getResponseBody()) {
                        out.write(data);
                    }
                });
        http.start();
        var pool = Executors.newSingleThreadExecutor();
        try {
            var ai =
                    worker(
                            new KnowledgeService(
                                    db,
                                    new ObjectMapper(),
                                    "http://127.0.0.1:" + http.getAddress().getPort() + "/api/chat",
                                    "test"));
            Session s = commit(() -> chats.open(user, "en-US"));
            commit(() -> chats.send(user, s.id(), "q", "Need help"));
            var pending = pool.submit(ai::answer);
            assertTrue(received.await(5, TimeUnit.SECONDS));
            commit(() -> chats.action(user, s.id(), "handoff", 0, null));
            commit(() -> chats.action(agent, s.id(), "claim", 1, null));
            release.countDown();
            pending.get();
            assertTrue(
                    chats.thread(user, s.id(), 0).messages().stream()
                            .noneMatch(m -> m.kind().equals("AI")));
        } finally {
            release.countDown();
            http.stop(0);
            pool.shutdownNow();
        }
    }

    @Test
    void modelAnswersWithoutAnyPublishedKnowledgeAndHumanOnlyOnRequest() throws Exception {
        var http = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        var mapper = new ObjectMapper();
        var request = new java.util.concurrent.atomic.AtomicReference<String>();
        http.createContext(
                "/chat",
                exchange -> {
                    request.set(
                            new String(
                                    exchange.getRequestBody().readAllBytes(),
                                    java.nio.charset.StandardCharsets.UTF_8));
                    byte[] bytes =
                            mapper.writeValueAsBytes(
                                    java.util.Map.of(
                                            "message",
                                            java.util.Map.of(
                                                    "content",
                                                    mapper.writeValueAsString(
                                                            java.util.Map.of(
                                                                    "answer", "你好，有什么可以帮你？")))));
                    exchange.sendResponseHeaders(200, bytes.length);
                    try (var out = exchange.getResponseBody()) {
                        out.write(bytes);
                    }
                });
        http.start();
        try {
            var model =
                    new KnowledgeService(
                            db,
                            mapper,
                            "http://127.0.0.1:" + http.getAddress().getPort() + "/chat",
                            "test");
            var w = worker(model);
            var s = commit(() -> chats.open(user, "zh-CN"));
            commit(() -> chats.send(user, s.id(), "hello", "你好"));
            w.answer();
            var view = chats.thread(user, s.id(), 0);
            assertEquals("AI", view.session().state());
            assertEquals("你好，有什么可以帮你？", view.messages().get(1).body());
            assertFalse(ConversationService.requestsHuman("不用转人工"));
            assertThrows(
                    Problem.class,
                    () -> commit(() -> chats.action(supervisor, s.id(), "claim", 0, null)));
            commit(() -> chats.send(user, s.id(), "second", "谢谢"));
            w.answer();
            assertTrue(request.get().contains("你好"));
            commit(() -> chats.send(user, s.id(), "human", "我要人工客服"));
            assertEquals("USER_REQUEST", chats.thread(user, s.id(), 0).session().reason());
        } finally {
            http.stop(0);
        }
    }

    @Test
    void learnsReviewedHumanAnswerFromClosedHistoryAndReusesIt() {
        String sid = commit(() -> chats.open(user, "zh-CN")).id();
        commit(() -> chats.send(user, sid, "human", "请帮我转人工客服！"));
        commit(() -> chats.action(agent, sid, "claim", 1, null));
        commit(() -> chats.send(user, sid, "ask", "如何设置语言？"));
        commit(() -> chats.send(agent, sid, "answer", "打开设置，选择语言。"));
        commit(() -> chats.action(agent, sid, "close", 2, null));
        var history = new HistoryKnowledge(db, tx);
        history.extract();
        history.extract();
        assertEquals(1, faq.list(supervisor).size());
        var draft = faq.list(supervisor).get(0);
        assertFalse(draft.published());
        assertTrue(faq.exact(user.tenant(), user.brand(), "zh-CN", draft.question()).isEmpty());
        assertEquals("如何设置语言？", draft.question());
        faq.save(
                supervisor,
                new Faq(
                        draft.id(),
                        draft.language(),
                        draft.question(),
                        draft.answer(),
                        draft.revision(),
                        true,
                        draft.brand()));
        String next = commit(() -> chats.open(user, "zh-CN")).id();
        commit(() -> chats.send(user, next, "again", draft.question()));
        assertEquals("打开设置，选择语言。", chats.thread(user, next, 0).messages().get(1).body());
    }

    @Test
    void legacyAutomaticQueueResumesButExplicitRequestsPersist() {
        var s = commit(() -> chats.open(user, "zh-CN"));
        commit(
                () -> {
                    chats.change(s, "WAITING", null, "NO_KNOWLEDGE", "system");
                    return null;
                });
        assertTrue(chats.desk(agent, "waiting", 0, null).isEmpty());
        assertThrows(
                Problem.class, () -> commit(() -> chats.action(agent, s.id(), "claim", 1, null)));
        assertEquals("AI", commit(() -> chats.open(user, "zh-CN")).state());
        commit(() -> chats.send(user, s.id(), "human", "转人工"));
        assertEquals("WAITING", commit(() -> chats.open(user, "zh-CN")).state());
        assertEquals(1, chats.desk(agent, "waiting", 0, null).size());
        commit(() -> chats.action(agent, s.id(), "claim", 3, null));
    }

    @Test
    void contactsAndIsolation() {
        Actor peer = new Actor(user.tenant(), "a:13", false, false);
        String invite = commit(() -> chats.invite(user));
        Session s = commit(() -> chats.accept(peer, invite, "en-US"));
        assertThrows(Problem.class, () -> commit(() -> chats.accept(peer, invite, "en-US")));
        assertThrows(Problem.class, () -> chats.thread(agent, s.id(), 0));
        assertThrows(
                Problem.class,
                () -> chats.thread(new Actor("other", user.id(), false, false), s.id(), 0));
        assertThrows(
                Problem.class,
                () -> chats.thread(new Actor(user.tenant(), "u:99", false, false), s.id(), 0));
        commit(() -> chats.send(user, s.id(), "one", "Hello"));
        assertEquals(1, chats.thread(peer, s.id(), 0).messages().size());
        commit(
                () -> {
                    chats.block(peer, s.id(), true);
                    return true;
                });
        assertThrows(
                Problem.class, () -> commit(() -> chats.send(user, s.id(), "two", "Hello again")));
    }

    @Test
    void brandQueuesAndKnowledgeFollowMembership() throws Exception {
        var visitor = new Actor(user.tenant(), user.id(), false, false, "north");
        Session s = commit(() -> chats.open(visitor, "en-US"));
        assertThrows(Problem.class, () -> chats.thread(user, s.id(), 0));
        faq.save(supervisor, new Faq(null, "en-US", "Brand policy", "Approved", 0, true, "north"));
        assertTrue(faq.list(agent).isEmpty());
        commit(
                () -> {
                    chats.configure(supervisor, "north", false);
                    return true;
                });
        assertEquals("AI", chats.thread(visitor, s.id(), 0).session().state());
        commit(() -> chats.action(visitor, s.id(), "handoff", 0, null));
        assertTrue(chats.desk(agent, "waiting", 0, null).isEmpty());
        assertThrows(
                Problem.class, () -> commit(() -> chats.action(agent, s.id(), "claim", 1, null)));
        db.update(
                "INSERT INTO im_queue_agent(tenant,brand,actor) VALUES(?,?,?)",
                agent.tenant(),
                "north",
                agent.id());
        assertEquals(1, chats.desk(agent, "waiting", 0, null).size());
        assertEquals(1, faq.list(agent).size());
        commit(() -> chats.action(agent, s.id(), "claim", 1, null));
        commit(
                () -> {
                    chats.grantQueue(supervisor, "north", "21", false);
                    return true;
                });
        assertEquals("WAITING", chats.thread(visitor, s.id(), 0).session().state());
        assertThrows(Problem.class, () -> chats.thread(agent, s.id(), 0));
        var host = new MockHttpServletRequest();
        host.setServerName("north.example");
        var sites =
                new ImSites(
                        new ObjectMapper(),
                        "{\"north.example\":{\"tenant\":\"000000\",\"brand\":\"north\"}}",
                        "000000");
        assertEquals("north", sites.resolve(host, null).brand());
        assertThrows(Problem.class, () -> sites.resolve(host, "wrong"));
    }

    @Test
    void queuedModelTimeoutPreservesAiStateAndNotifiesOnce() {
        Session s = commit(() -> chats.open(user, "en-US"));
        commit(() -> chats.send(user, s.id(), "q", "Help me"));
        db.update("UPDATE im_work SET available_at=0 WHERE kind='AI'");
        worker.expireOverdue();
        worker.expireOverdue();
        worker.answer();
        var view = chats.thread(user, s.id(), 0);
        assertEquals("SYSTEM", view.messages().get(1).kind());
        assertEquals("AI", view.session().state());
        assertEquals(2, view.messages().size());
    }

    @Test
    void batchPushAndPaginatedReadPreserveAllMessagesWithBrokerOffline() {
        String sid = commit(() -> chats.open(user, "en-US")).id();
        commit(
                () -> {
                    for (int i = 0; i < 132; i++)
                        chats.append(
                                chats.load(user.tenant(), sid, true),
                                user.id(),
                                "USER",
                                "seq-" + i,
                                "Saved");
                    return true;
                });
        worker.push();
        worker.push();
        assertEquals(
                1,
                db.queryForObject(
                        "SELECT COUNT(*) FROM im_work WHERE kind='PUSH' AND session_id=?",
                        Integer.class,
                        sid));
        assertEquals(
                132L,
                db.queryForObject(
                        "SELECT seq FROM im_work WHERE kind='PUSH' AND session_id=?",
                        Long.class,
                        sid));
        var first = chats.participantThread(user, sid, 0);
        var second = chats.participantThread(user, sid, first.messages().get(99).seq());
        assertEquals(100, first.messages().size());
        assertEquals(32, second.messages().size());
        assertEquals(101, second.messages().get(0).seq());
        assertEquals(132, second.messages().get(31).seq());
    }

    @Test
    void explicitHandoffRetryAndOfflineRecovery() {
        Session s = commit(() -> chats.open(user, "zh-CN"));
        commit(() -> chats.send(user, s.id(), "first", "转人工"));
        assertEquals("USER_REQUEST", chats.thread(user, s.id(), 0).session().reason());
        assertThrows(Problem.class, () -> commit(() -> chats.send(user, s.id(), "first", "其他内容")));
        commit(() -> chats.action(agent, s.id(), "claim", 1, null));
        db.update("UPDATE im_session SET agent_seen_at=0 WHERE id=?", s.id());
        worker.cleanup();
        assertEquals("AGENT_OFFLINE", chats.thread(user, s.id(), 0).session().reason());
        assertEquals(4, chats.thread(user, s.id(), 0).messages().size());
    }

    @Test
    void guestHttpFlowAndCredentialExpiry() throws Exception {
        var mvc = MockMvcBuilders.standaloneSetup(new ImController(chats, identity, faq)).build();
        var json = new ObjectMapper();
        String token =
                json.readTree(
                                mvc.perform(post("/guest/token"))
                                        .andReturn()
                                        .getResponse()
                                        .getContentAsString())
                        .path("data")
                        .asText();
        assertEquals(72, token.length());
        var opened =
                json.readTree(
                        mvc.perform(
                                        post("/guest/sessions")
                                                .header("X-Im-Guest", token)
                                                .contentType("application/json")
                                                .content("{\"language\":\"en-US\"}"))
                                .andReturn()
                                .getResponse()
                                .getContentAsString());
        String sid = opened.path("data").path("id").asText();
        assertFalse(sid.isBlank(), opened.toString());
        var posted =
                mvc.perform(
                                post("/guest/sessions/" + sid + "/messages")
                                        .header("X-Im-Guest", token)
                                        .contentType("application/json")
                                        .content("{\"clientId\":\"msg1\",\"body\":\"Help\"}"))
                        .andReturn()
                        .getResponse();
        assertTrue(json.readTree(posted.getContentAsString()).path("success").asBoolean());
        worker.answer();
        assertEquals("AI", chats.thread(identity.guest(token), sid, 0).session().state());
        commit(
                () -> {
                    chats.claimGuest(user, token);
                    return true;
                });
        assertThrows(Problem.class, () -> identity.guest(token));
        assertEquals(sid, chats.list(user, 0, null).get(0).id());
        String expired = commit(() -> identity.issue(new MockHttpServletRequest()));
        db.update("UPDATE im_guest SET expires_at=0 WHERE digest=?", ImIdentity.digest(expired));
        assertThrows(Problem.class, () -> identity.guest(expired));
        mvc.perform(
                        post("/guest/sessions")
                                .header("X-Im-Guest", expired)
                                .contentType("application/json")
                                .content("{\"language\":\"en-US\"}"))
                .andExpect(
                        org.springframework.test.web.servlet.result.MockMvcResultMatchers.status()
                                .isForbidden());
    }
}
