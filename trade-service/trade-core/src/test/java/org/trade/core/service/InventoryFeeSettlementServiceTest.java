package org.trade.core.service;

import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.trade.core.entity.BagOrderEntity;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;

class InventoryFeeSettlementServiceTest {
    JdbcTemplate jdbc; TransactionTemplate tx; InventoryFeeSettlementService service;
    LocalDate date = LocalDate.of(2026,12,1);
    @BeforeEach void setup() {
        JdbcDataSource ds=new JdbcDataSource(); ds.setURL("jdbc:h2:mem:"+UUID.randomUUID()+";MODE=MySQL;DB_CLOSE_DELAY=-1;DATABASE_TO_LOWER=TRUE");
        jdbc=new JdbcTemplate(ds); tx=new TransactionTemplate(new DataSourceTransactionManager(ds)); service=new InventoryFeeSettlementService(jdbc);
        jdbc.execute("CREATE TABLE trade_bag_order(id bigint PRIMARY KEY,status varchar(10),order_volume decimal(24,8),start_price decimal(24,8),interest_fees decimal(24,8))");
        jdbc.execute("INSERT INTO trade_bag_order VALUES(1,'10',0.01,1.4,0)");
        jdbc.execute("CREATE TABLE trade_inventory_fee_settlement(bag_order_id bigint,settlement_date date,currency varchar(32),native_fees decimal(24,8),usd_fees decimal(24,8),PRIMARY KEY(bag_order_id,settlement_date))");
    }
    BagOrderEntity bag() { BagOrderEntity b=new BagOrderEntity(); b.setId(1L); b.setOrderVolume(new BigDecimal("0.01")); b.setStartPrice(new BigDecimal("1.4")); return b; }
    boolean settle(LocalDate d) { return tx.execute(s->service.record(bag(),d,"CAD",new BigDecimal("-1.4"),new BigDecimal("-1"))); }
    @Test void concurrentSameDayRetryChargesExactlyOnce() throws Exception {
        ExecutorService workers=Executors.newFixedThreadPool(2);
        try {
            Future<Boolean> one=workers.submit(()->settle(date)); Future<Boolean> two=workers.submit(()->settle(date));
            assertNotEquals(one.get(10,TimeUnit.SECONDS),two.get(10,TimeUnit.SECONDS));
            assertEquals(1,jdbc.queryForObject("SELECT COUNT(*) FROM trade_inventory_fee_settlement",Integer.class));
            assertEquals(0,new BigDecimal("-1").compareTo(jdbc.queryForObject("SELECT interest_fees FROM trade_bag_order",BigDecimal.class)));
            assertTrue(settle(date.plusDays(1)));
        } finally { workers.shutdownNow(); }
    }
    @Test void rollbackDiscardsLedgerAndAccrualAndRetrySucceeds() {
        tx.executeWithoutResult(s->{ service.record(bag(),date,"USD",BigDecimal.ONE,BigDecimal.ONE); s.setRollbackOnly(); });
        assertEquals(0,jdbc.queryForObject("SELECT COUNT(*) FROM trade_inventory_fee_settlement",Integer.class));
        assertEquals(0,jdbc.queryForObject("SELECT interest_fees FROM trade_bag_order",BigDecimal.class).signum());
        assertTrue(settle(date)); assertFalse(settle(date));
    }
    @Test void changedOrClosedPositionCannotBeChargedUsingOldSnapshot() {
        jdbc.update("UPDATE trade_bag_order SET order_volume=0.02");
        assertThrows(IllegalStateException.class,()->settle(date));
        assertEquals(0,jdbc.queryForObject("SELECT COUNT(*) FROM trade_inventory_fee_settlement",Integer.class));
        jdbc.update("UPDATE trade_bag_order SET status='20'"); assertFalse(settle(date));
    }
}
