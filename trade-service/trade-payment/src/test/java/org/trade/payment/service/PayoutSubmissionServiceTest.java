package org.trade.payment.service;

import com.cregis.core.client.CregisClient;
import com.cregis.core.model.Payout;
import com.cregis.core.model.Result;
import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.trade.payment.entity.WithdrawalOrderEntity;
import org.trade.payment.enums.WOrdrderSatusEnum;
import org.trade.payment.mapper.WithdrawalOrderMapper;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class PayoutSubmissionServiceTest {
    JdbcTemplate jdbc;
    CregisClient cregis;
    PayoutSubmissionService service;

    @BeforeEach void setup() {
        var ds = new JdbcDataSource(); ds.setURL("jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=MySQL;DB_CLOSE_DELAY=-1");
        jdbc = new JdbcTemplate(ds); jdbc.execute("CREATE TABLE test_order (id bigint PRIMARY KEY, status int, cid varchar(64))");
        jdbc.update("INSERT INTO test_order VALUES (1, 0, NULL)");
        var mapper = mock(WithdrawalOrderMapper.class);
        when(mapper.selectOne(any())).thenAnswer(call -> {
            var order = new WithdrawalOrderEntity(); order.setId(1L); order.setChannelId("2"); order.setFundsStatus(1);
            order.setOrderNo("synthetic-payout"); order.setAddress("synthetic-address"); order.setReceiptAmount(new BigDecimal("0.12345678"));
            order.setStatus(jdbc.queryForObject("SELECT status FROM test_order WHERE id = 1", Integer.class) == 0
                ? WOrdrderSatusEnum.WAIT : jdbc.queryForObject("SELECT status FROM test_order WHERE id = 1", Integer.class) == 3
                ? WOrdrderSatusEnum.RECEIPT : WOrdrderSatusEnum.WITHDRAW);
            return order;
        });
        when(mapper.updateById(any(WithdrawalOrderEntity.class))).thenAnswer(call -> {
            WithdrawalOrderEntity order = call.getArgument(0);
            return jdbc.update("UPDATE test_order SET status = ?, cid = ? WHERE id = 1", order.getStatus().getStatus(), order.getChannelOrderNo());
        });
        var channels = mock(IChannelConfigService.class); when(channels.getById(any())).thenReturn(PaymentSafetyTest.channel());
        cregis = mock(CregisClient.class);
        service = new PayoutSubmissionService(mapper, channels, cregis, new DataSourceTransactionManager(ds));
    }

    @Test void timeoutKeepsCommittedSubmissionAndBlocksAnotherPayout() {
        when(cregis.payout(anyString(), anyString(), anyString(), anyString(), anyString(), anyString(), anyString(), anyString(), anyString()))
            .thenAnswer(call -> {
                assertEquals(5, jdbc.queryForObject("SELECT status FROM test_order WHERE id = 1", Integer.class));
                throw new IllegalStateException("synthetic timeout after provider may have accepted request");
            });
        assertThrows(IllegalStateException.class, () -> service.submit(1L, "test", "test", "https://synthetic.invalid/callback"));
        assertEquals(5, jdbc.queryForObject("SELECT status FROM test_order WHERE id = 1", Integer.class));
        assertThrows(IllegalArgumentException.class, () -> service.submit(1L, "test", "test", "https://synthetic.invalid/callback"));
        verify(cregis, times(1)).payout(anyString(), anyString(), anyString(), anyString(), anyString(), anyString(), anyString(), anyString(), anyString());
    }

    @Test void preservesEightDecimalsAndCallbackFinalStatusDuringSubmission() {
        when(cregis.payout(anyString(), anyString(), anyString(), anyString(), anyString(), anyString(), anyString(), anyString(), anyString()))
            .thenAnswer(call -> {
                assertEquals("0.12345678", call.getArgument(5));
                assertEquals("195@test-token", call.getArgument(4));
                assertFalse(((String) call.getArgument(7)).contains("apiKey"));
                jdbc.update("UPDATE test_order SET status = 3 WHERE id = 1"); // A fast terminal callback.
                Payout payout = new Payout(); payout.setCid(42L);
                Result<Payout> result = new Result<>(); result.setCode("00000"); result.setData(payout); return result;
            });
        assertTrue(service.submit(1L, "test", "test", "https://synthetic.invalid/callback?apiKey=obsolete"));
        assertEquals(3, jdbc.queryForObject("SELECT status FROM test_order WHERE id = 1", Integer.class));
        assertEquals("42", jdbc.queryForObject("SELECT cid FROM test_order WHERE id = 1", String.class));
    }
}
