package org.trade.market.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import org.springblade.core.tool.api.R;
import org.trade.core.dto.LpCallbackDTO;
import org.trade.core.feign.IOrdersClient;
import org.trade.market.vo.HedgeLegId;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.ResultSet;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.List;
import java.util.UUID;

/** Durable, at-least-once delivery of LP execution reports to trade-core. */
@Slf4j
@Service
public class LpReportDeliveryService {

    private static final int BATCH_SIZE = 32;
    private static final long LEASE_SECONDS = 30;
    private static final long MAX_BACKOFF_MILLIS = 60_000;

    private final JdbcTemplate jdbc;
    private final IOrdersClient ordersClient;
    private final TransactionTemplate transactions;
    private final String workerId = UUID.randomUUID().toString();

    public LpReportDeliveryService(JdbcTemplate jdbc, IOrdersClient ordersClient,
                                   org.springframework.transaction.PlatformTransactionManager transactionManager) {
        this.jdbc = jdbc;
        this.ordersClient = ordersClient;
        this.transactions = new TransactionTemplate(transactionManager);
    }

    /**
     * Commits the first durable copy before returning to the FIX callback.
     * A unique key makes a replay of the same report an acknowledged no-op.
     */
    public void enqueue(Long orderId, String lpOrderId, String clOrdId, BigDecimal execPrice, int status,
                        String rejectReason, String rawReport, String quoteSource, BigDecimal cumulativeQty,
                        boolean baseUnits) {
        String dedupeKey = digest(orderId, lpOrderId, clOrdId, execPrice, status, rejectReason, rawReport,
            quoteSource, cumulativeQty, baseUnits);
        String streamKey = streamKey(orderId, clOrdId, quoteSource, dedupeKey);
        transactions.executeWithoutResult(transaction -> {
            try {
                jdbc.update("""
                    INSERT INTO trade_lp_report_delivery
                        (dedupe_key,stream_key,order_id,lp_order_id,cl_ord_id,exec_price,lp_status,reject_reason,
                         raw_report,quote_source_code,cumulative_qty,base_units,state,attempts,next_attempt_at)
                    VALUES (?,?,?,?,?,?,?,?,?,?,?,?,0,0,CURRENT_TIMESTAMP(6))
                    """, dedupeKey, streamKey, orderId, lpOrderId, clOrdId, execPrice, status, rejectReason,
                    rawReport, quoteSource, cumulativeQty, baseUnits ? 1 : 0);
            } catch (DuplicateKeyException duplicate) {
                log.debug("Duplicate LP report acknowledged source={} clOrdId={} status={}", quoteSource, clOrdId, status);
            }
        });
    }

    @Scheduled(fixedDelayString = "${market.lp-report-delivery.interval-ms:250}",
        initialDelayString = "${market.lp-report-delivery.initial-delay-ms:1000}")
    public void deliverDueReports() {
        for (int i = 0; i < BATCH_SIZE; i++) {
            Delivery delivery;
            try {
                delivery = claimNext();
            } catch (RuntimeException ex) {
                log.error("LP report delivery claim failed: {}", ex.getClass().getSimpleName());
                return;
            }
            if (delivery == null) return;
            deliver(delivery);
        }
    }

    Delivery claimNext() {
        return transactions.execute(status -> claimNextInTransaction());
    }

    private Delivery claimNextInTransaction() {
        LocalDateTime now = LocalDateTime.now();
        List<Delivery> deliveries = jdbc.query("""
            SELECT d.id,d.order_id,d.lp_order_id,d.cl_ord_id,d.exec_price,d.lp_status,d.reject_reason,
                   d.raw_report,d.quote_source_code,d.cumulative_qty,d.base_units,d.attempts
            FROM trade_lp_report_delivery d
            WHERE ((d.state=0 AND d.next_attempt_at<=CURRENT_TIMESTAMP(6))
                OR (d.state=1 AND d.locked_until<CURRENT_TIMESTAMP(6)))
              AND NOT EXISTS (
                  SELECT 1 FROM trade_lp_report_delivery previous
                  WHERE previous.stream_key=d.stream_key
                    AND previous.id<d.id
                    AND previous.state<>2
              )
            ORDER BY d.id
            LIMIT 1
            FOR UPDATE SKIP LOCKED
            """, (rs, rowNum) -> mapDelivery(rs));
        if (deliveries.isEmpty()) return null;
        Delivery delivery = deliveries.get(0);
        jdbc.update("""
            UPDATE trade_lp_report_delivery
            SET state=1, attempts=attempts+1, locked_by=?, locked_until=?, updated_at=CURRENT_TIMESTAMP(6)
            WHERE id=?
            """, workerId, now.plusSeconds(LEASE_SECONDS), delivery.id());
        return delivery.withAttempts(delivery.attempts() + 1);
    }

    void deliver(Delivery delivery) {
        try {
            LpCallbackDTO callback = new LpCallbackDTO();
            callback.setOrderId(delivery.orderId());
            callback.setLpOrderId(delivery.lpOrderId());
            callback.setClOrdId(delivery.clOrdId());
            callback.setExecPrice(delivery.execPrice());
            callback.setLpStatus(delivery.lpStatus());
            callback.setRejectReason(delivery.rejectReason());
            callback.setRawResponse(delivery.rawReport());
            callback.setQuoteSourceCode(delivery.quoteSourceCode());
            callback.setCumulativeQty(delivery.cumulativeQty());
            callback.setBaseUnits(delivery.baseUnits());

            R<Boolean> result = ordersClient.lpCallback(callback);
            boolean legacy = HedgeLegId.decode(delivery.clOrdId()) == null;
            if (result != null && result.isSuccess() && (Boolean.TRUE.equals(result.getData()) || (legacy && Boolean.FALSE.equals(result.getData())))) {
                // The leg ledger acknowledges duplicates with true; false means it rejected the report.
                acknowledge(delivery.id());
                return;
            }
            retry(delivery, "non-success callback response");
        } catch (RuntimeException ex) {
            retry(delivery, ex.getClass().getSimpleName());
        }
    }

    void acknowledge(long id) {
        transactions.executeWithoutResult(status -> jdbc.update("""
                UPDATE trade_lp_report_delivery
                SET state=2, locked_by=NULL, locked_until=NULL, last_error=NULL, updated_at=CURRENT_TIMESTAMP(6)
                WHERE id=? AND state=1 AND locked_by=?
                """, id, workerId));
    }

    void retry(Delivery delivery, String error) {
        long exponent = Math.min(Math.max(delivery.attempts() - 1L, 0L), 8L);
        long delay = Math.min(MAX_BACKOFF_MILLIS, 250L * (1L << exponent));
        transactions.executeWithoutResult(status -> jdbc.update("""
                UPDATE trade_lp_report_delivery
                SET state=0, next_attempt_at=?, locked_by=NULL, locked_until=NULL, last_error=?,
                    updated_at=CURRENT_TIMESTAMP(6)
                WHERE id=? AND state=1 AND locked_by=?
                """, LocalDateTime.now().plusNanos(delay * 1_000_000), error, delivery.id(), workerId));
    }

    private static Delivery mapDelivery(ResultSet rs) throws java.sql.SQLException {
        return new Delivery(rs.getLong("id"), (Long) rs.getObject("order_id"), rs.getString("lp_order_id"),
            rs.getString("cl_ord_id"), rs.getBigDecimal("exec_price"), rs.getInt("lp_status"),
            rs.getString("reject_reason"), rs.getString("raw_report"), rs.getString("quote_source_code"),
            rs.getBigDecimal("cumulative_qty"), rs.getBoolean("base_units"), rs.getInt("attempts"));
    }

    private static String streamKey(Long orderId, String clOrdId, String source, String dedupeKey) {
        String correlation = clOrdId == null || clOrdId.isBlank()
            ? orderId == null ? dedupeKey : orderId.toString() : clOrdId;
        return value(source) + '\u001f' + correlation;
    }

    private static String digest(Object... values) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            for (Object value : values) {
                String text = value(value);
                digest.update(text.getBytes(StandardCharsets.UTF_8));
                digest.update((byte) 0);
            }
            return HexFormat.of().formatHex(digest.digest());
        } catch (NoSuchAlgorithmException impossible) {
            throw new IllegalStateException("SHA-256 unavailable", impossible);
        }
    }

    private static String value(Object value) {
        return value == null ? "" : value.toString();
    }

    record Delivery(long id, Long orderId, String lpOrderId, String clOrdId, BigDecimal execPrice, int lpStatus,
                    String rejectReason, String rawReport, String quoteSourceCode, BigDecimal cumulativeQty,
                    boolean baseUnits, int attempts) {
        Delivery withAttempts(int value) {
            return new Delivery(id, orderId, lpOrderId, clOrdId, execPrice, lpStatus, rejectReason, rawReport,
                quoteSourceCode, cumulativeQty, baseUnits, value);
        }
    }
}
