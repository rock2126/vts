package org.trade.market.service.impl;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.trade.market.service.ILpResultListener;

import java.math.BigDecimal;

/**
 * LP 执行回报监听实现
 * 接收行情源 ExecutionReport 回调，先写入本地 durable journal，再异步通知 trade-core
 */
@Slf4j
@Service
@AllArgsConstructor
public class LpResultListenerImpl implements ILpResultListener {

    private final LpReportDeliveryService deliveryService;

    @Override
    public void onLegReport(Long orderId, String lpOrderId, String clOrdId, BigDecimal price, int status,
                            String raw, String source, BigDecimal cumulativeQty, boolean baseUnits) {
        deliveryService.enqueue(orderId, lpOrderId, clOrdId, price, status, null, raw, source, cumulativeQty, baseUnits);
    }

    @Override
    public void onExecutionReport(Long tradeOrderId, String lpOrderId, String clOrdId,
                                   BigDecimal execPrice, int lpStatus, String rejectReason, String rawMessage,
                                   String quoteSource) {
        log.info("LpResultListener: orderId={} clOrdId={} status={} quoteSource={}",
                tradeOrderId, clOrdId, lpStatus, quoteSource);
        deliveryService.enqueue(tradeOrderId, lpOrderId, clOrdId, execPrice, lpStatus, rejectReason, rawMessage,
            quoteSource, null, false);
    }
}
