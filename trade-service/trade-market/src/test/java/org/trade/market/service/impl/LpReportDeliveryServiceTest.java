package org.trade.market.service.impl;

import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.trade.core.feign.IOrdersClient;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class LpReportDeliveryServiceTest {
    private JdbcTemplate jdbc;
    private IOrdersClient ordersClient;
    private LpReportDeliveryService delivery;

    @BeforeEach
    void setUp() throws Exception {
        JdbcDataSource dataSource = new JdbcDataSource();
        dataSource.setURL("jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1");
        jdbc = new JdbcTemplate(dataSource);
        String ddl = new String(new ClassPathResource("db/lp-report-delivery.sql").getInputStream().readAllBytes(),
            StandardCharsets.UTF_8);
        for (String statement : ddl.split(";")) {
            if (!statement.isBlank()) jdbc.execute(statement);
        }
        ordersClient = mock(IOrdersClient.class);
        delivery = new LpReportDeliveryService(jdbc, ordersClient, new DataSourceTransactionManager(dataSource));
    }

    @Test
    void duplicateReportIsDurableOnceAndAcknowledged() {
        enqueue(5L, "leg-1", 4, "raw");
        enqueue(5L, "leg-1", 4, "raw");

        assertEquals(1, count());
    }

    @Test
    void cancelRejectIsDeliveredAndStaleSuccessIsAcknowledged() {
        when(ordersClient.lpCallback(any())).thenReturn(org.springblade.core.tool.api.R.data(false));
        enqueue(7L, "legacy-1", 5, "cancel-reject");
        delivery.deliverDueReports();

        assertEquals(2, jdbc.queryForObject("SELECT state FROM trade_lp_report_delivery", Integer.class));
    }

    @Test
    void failedCallbackIsRetriedWithBackoffAndExpiredLeaseCanBeReclaimed() {
        when(ordersClient.lpCallback(any())).thenThrow(new IllegalStateException("transport unavailable"));
        enqueue(8L, "leg-2", 2, "filled");
        delivery.deliverDueReports();
        assertEquals(0, jdbc.queryForObject("SELECT state FROM trade_lp_report_delivery", Integer.class));
        assertEquals(1, jdbc.queryForObject("SELECT attempts FROM trade_lp_report_delivery", Integer.class));

        jdbc.update("UPDATE trade_lp_report_delivery SET next_attempt_at=?,locked_until=?",
            LocalDateTime.now().minusSeconds(1), LocalDateTime.now().minusSeconds(1));
        doReturn(org.springblade.core.tool.api.R.data(true)).when(ordersClient).lpCallback(any());
        delivery.deliverDueReports();

        assertEquals(2, jdbc.queryForObject("SELECT state FROM trade_lp_report_delivery", Integer.class));
        assertEquals(2, jdbc.queryForObject("SELECT attempts FROM trade_lp_report_delivery", Integer.class));
    }

    @Test
    void negativeLedgerAcknowledgementRemainsPending() {
        when(ordersClient.lpCallback(any())).thenReturn(org.springblade.core.tool.api.R.data(false));
        enqueue(7L, "VH123", 4, "raw");
        delivery.deliverDueReports();
        assertEquals(0, jdbc.queryForObject("SELECT state FROM trade_lp_report_delivery", Integer.class));
    }

    @Test
    void reportsForOneCorrelationAreProcessedInOrder() {
        when(ordersClient.lpCallback(any())).thenReturn(org.springblade.core.tool.api.R.data(true));
        enqueue(9L, "legacy-2", 4, "partial");
        enqueue(9L, "legacy-2", 2, "filled");
        delivery.deliverDueReports();

        var statuses = new ArrayList<Integer>();
        org.mockito.Mockito.verify(ordersClient, org.mockito.Mockito.times(2)).lpCallback(any());
        org.mockito.ArgumentCaptor<org.trade.core.dto.LpCallbackDTO> captor =
            org.mockito.ArgumentCaptor.forClass(org.trade.core.dto.LpCallbackDTO.class);
        org.mockito.Mockito.verify(ordersClient, org.mockito.Mockito.times(2)).lpCallback(captor.capture());
        for (var callback : captor.getAllValues()) statuses.add(callback.getLpStatus());
        assertEquals(List.of(4, 2), statuses);
    }

    @Test
    void journalFailureIsPropagatedToListenerCaller() {
        jdbc.execute("DROP TABLE trade_lp_report_delivery");
        LpResultListenerImpl listener = new LpResultListenerImpl(delivery);
        assertThrows(RuntimeException.class,
            () -> listener.onLegReport(10L, null, "leg-3", BigDecimal.ONE, 2, "raw", "oz", null, false));
    }

    private void enqueue(long orderId, String clOrdId, int status, String raw) {
        delivery.enqueue(orderId, null, clOrdId, BigDecimal.ONE, status, null, raw, "oz", null, false);
    }

    private int count() {
        return jdbc.queryForObject("SELECT COUNT(*) FROM trade_lp_report_delivery", Integer.class);
    }
}
