package org.trade.im;

import static org.junit.jupiter.api.Assertions.*;
import static org.trade.im.ImTypes.*;

import com.fasterxml.jackson.databind.ObjectMapper;

import io.micrometer.core.instrument.simple.SimpleMeterRegistry;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springblade.core.plugin.mqtt.service.IMqttProducerService;
import org.springframework.beans.factory.support.DefaultListableBeanFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.*;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.*;
import java.util.concurrent.*;
import java.util.function.Supplier;

import javax.sql.DataSource;

/**
 * Run with tests/with-test-services.sh, which provisions disposable MySQL 8 and the Blade schema.
 */
@EnabledIfEnvironmentVariable(named = "VTS_SQL_TEST_URL", matches = ".+")
class ImMySqlConcurrencyTest {
    private final String tenant = "im" + id().substring(0, 8);
    private final Actor customer = new Actor(tenant, "u:71", false, false);
    private JdbcTemplate db;
    private TransactionTemplate tx;
    private ImIdentity identity;
    private ConversationService sessions;
    private KnowledgeService knowledge;
    private ImWorker nodeA, nodeB;

    @BeforeEach
    void setUp() {
        DataSource source =
                new DriverManagerDataSource(
                        System.getenv("VTS_SQL_TEST_URL"),
                        "root",
                        System.getenv("VTS_SQL_TEST_PASSWORD"));
        new ResourceDatabasePopulator(new ClassPathResource("db/im-schema.sql")).execute(source);
        db = new JdbcTemplate(source);
        tx = new TransactionTemplate(new DataSourceTransactionManager(source));
        identity = new ImIdentity(db, new ImSites(new ObjectMapper(), "", tenant));
        knowledge = new KnowledgeService(db, new ObjectMapper(), "", "");
        sessions = new ConversationService(db, identity, knowledge, true);
        nodeA = node(knowledge);
        nodeB = node(knowledge);
    }

    private ImWorker node(KnowledgeService service) {
        return new ImWorker(
                db,
                tx,
                sessions,
                service,
                new DefaultListableBeanFactory().getBeanProvider(IMqttProducerService.class),
                new SimpleMeterRegistry(),
                2,
                java.time.Duration.ofSeconds(60));
    }

    private <T> T commit(Supplier<T> task) {
        return tx.execute(status -> task.get());
    }

    @Test
    void concurrentRetriesProduceOneContiguousTranscript() throws Exception {
        var pool = Executors.newFixedThreadPool(12);
        try {
            List<Callable<String>> opens = new ArrayList<>();
            for (int i = 0; i < 24; i++)
                opens.add(() -> commit(() -> sessions.open(customer, "en-US")).id());
            Set<String> ids = new HashSet<>();
            for (var result : pool.invokeAll(opens)) ids.add(result.get());
            assertEquals(1, ids.size());
            String session = ids.iterator().next();
            commit(() -> sessions.action(customer, session, "handoff", 0, null));
            List<Callable<Message>> sends = new ArrayList<>();
            for (int i = 0; i < 40; i++) {
                String key = "message-" + i;
                for (int attempt = 0; attempt < 3; attempt++)
                    sends.add(() -> commit(() -> sessions.send(customer, session, key, key)));
            }
            Collections.shuffle(sends, new Random(31));
            Map<String, Long> seen = new HashMap<>();
            for (var result : pool.invokeAll(sends)) {
                Message m = result.get();
                Long prior = seen.putIfAbsent(m.body(), m.seq());
                if (prior != null) assertEquals(prior.longValue(), m.seq());
            }
            var messages = sessions.thread(customer, session, 0).messages();
            assertEquals(40, seen.size());
            assertEquals(41, messages.size());
            for (int i = 0; i < messages.size(); i++) assertEquals(i + 1, messages.get(i).seq());
        } finally {
            pool.shutdownNow();
        }
    }

    @Test
    void expiredLeaseRejectsOriginalWorkerEvenIfModelFinishesLater() throws Exception {
        CountDownLatch started = new CountDownLatch(1), release = new CountDownLatch(1);
        var pool = Executors.newSingleThreadExecutor();
        try {
            Faq answer = new Faq(null, "en-US", "Where is help?", "From support", 0, true);
            knowledge.save(new Actor(tenant, "u:9", true, true), answer);
            KnowledgeService slow =
                    new KnowledgeService(db, new ObjectMapper(), "", "") {
                        @Override
                        Optional<Faq> answer(String t, String b, String language, String input)
                                throws Exception {
                            started.countDown();
                            if (!release.await(15, TimeUnit.SECONDS)) throw new TimeoutException();
                            return super.answer(t, b, language, input);
                        }
                    };
            nodeA = node(slow);
            String sid = commit(() -> sessions.open(customer, "en-US")).id();
            commit(() -> sessions.send(customer, sid, "question", "Where is help"));
            var old = pool.submit(nodeA::answer);
            assertTrue(started.await(10, TimeUnit.SECONDS));
            nodeB.answer();
            assertEquals(1, sessions.thread(customer, sid, 0).messages().size());
            db.update("UPDATE im_work SET available_at=0 WHERE session_id=? AND kind='AI'", sid);
            nodeB.answer();
            release.countDown();
            old.get(10, TimeUnit.SECONDS);
            var messages = sessions.thread(customer, sid, 0).messages();
            assertEquals(2, messages.size());
            assertEquals("AI", messages.get(1).kind());
            assertEquals(
                    0,
                    db.queryForObject(
                            "SELECT COUNT(*) FROM im_work WHERE session_id=? AND kind='AI'",
                            Integer.class,
                            sid));
        } finally {
            release.countDown();
            pool.shutdownNow();
        }
    }

    @Test
    void disablingBrandDuringConcurrentOpenLeavesOnlyWaitingConversations() throws Exception {
        Actor admin = new Actor(tenant, "u:9", true, true);
        commit(
                () -> {
                    sessions.configure(admin, "north", true);
                    return true;
                });
        var pool = Executors.newFixedThreadPool(10);
        try {
            List<Callable<Void>> tasks = new ArrayList<>();
            for (int i = 0; i < 40; i++) {
                Actor participant = new Actor(tenant, "u:" + i, false, false, "north");
                tasks.add(
                        () -> {
                            commit(() -> sessions.open(participant, "en-US"));
                            return null;
                        });
            }
            tasks.add(
                    8,
                    () -> {
                        commit(
                                () -> {
                                    sessions.configure(admin, "north", false);
                                    return true;
                                });
                        return null;
                    });
            for (var result : pool.invokeAll(tasks)) result.get();
            assertEquals(
                    40,
                    db.queryForObject(
                            "SELECT COUNT(*) FROM im_session WHERE tenant=? AND brand='north' AND"
                                    + " state='WAITING'",
                            Integer.class,
                            tenant));
        } finally {
            pool.shutdownNow();
        }
    }

    @Test
    void roleRevocationAndDeactivationApplyToAnExistingLogin() {
        tx.executeWithoutResult(
                status -> {
                    status.setRollbackOnly();
                    long role = ThreadLocalRandom.current().nextLong(1000000000L, 2000000000L);
                    String selection = Long.toString(role);
                    db.update(
                            "INSERT INTO blade_role(id,tenant_id,role_alias,is_deleted)"
                                    + " VALUES(?,?,?,0)",
                            role,
                            tenant,
                            "administrator");
                    db.update(
                            "INSERT INTO blade_user(id,tenant_id,role_id,status,is_deleted)"
                                    + " VALUES(?,?,?,1,0)",
                            role,
                            tenant,
                            selection);
                    assertEquals(2, identity.deskLevel(tenant, selection, selection));
                    assertEquals(0, identity.deskLevel(tenant, selection, "5"));
                    db.update("UPDATE blade_role SET role_alias='agent' WHERE id=?", role);
                    assertEquals(0, identity.deskLevel(tenant, selection, selection));
                    db.update(
                            "INSERT INTO blade_menu(id,code,is_deleted) VALUES(?,'msg:im-desk',0)",
                            role);
                    db.update(
                            "INSERT INTO blade_role_menu(id,role_id,menu_id) VALUES(?,?,?)",
                            role,
                            role,
                            role);
                    assertEquals(1, identity.deskLevel(tenant, selection, selection));
                    db.update("UPDATE blade_user SET status=0 WHERE id=?", role);
                    assertEquals(0, identity.deskLevel(tenant, selection, selection));
                });
    }
}
