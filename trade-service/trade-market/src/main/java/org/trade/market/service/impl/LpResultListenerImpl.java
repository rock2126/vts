package org.trade.market.service.impl;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.trade.core.dto.LpCallbackDTO;
import org.trade.core.feign.IOrdersClient;
import org.trade.market.service.ILpResultListener;

import java.math.BigDecimal;

/**
 * LP 执行回报监听实现
 * 接收 quote-source-onezero 的 ExecutionReport 回调，通过 Feign 通知 trade-core 更新对冲状态
 */
@Slf4j
@Service
@AllArgsConstructor
public class LpResultListenerImpl implements ILpResultListener {

    private final IOrdersClient ordersClient;

    @Override
    public void onLegReport(Long orderId, String lpOrderId, String clOrdId, BigDecimal price, int status,
                            String raw, String source, BigDecimal cumulativeQty, boolean baseUnits) {
        LpCallbackDTO dto = new LpCallbackDTO();
        dto.setOrderId(orderId);
        dto.setLpOrderId(lpOrderId);
        dto.setClOrdId(clOrdId);
        dto.setExecPrice(price);
        dto.setLpStatus(status);
        dto.setRawResponse(raw);
        dto.setQuoteSourceCode(source);
        dto.setCumulativeQty(cumulativeQty);
        dto.setBaseUnits(baseUnits);
        var result = ordersClient.lpCallback(dto);
        if (result == null || !result.isSuccess() || !Boolean.TRUE.equals(result.getData())) {
            throw new IllegalStateException("LP report not acknowledged for " + clOrdId);
        }
    }

    @Override
    public void onExecutionReport(Long tradeOrderId, String lpOrderId, String clOrdId,
                                   BigDecimal execPrice, int lpStatus, String rejectReason, String rawMessage,
                                   String quoteSource) {
        log.info("LpResultListener: orderId={} lpOrderId={} clOrdId={} status={} execPrice={} reject={} quoteSource={}",
                tradeOrderId, lpOrderId, clOrdId, lpStatus, execPrice, rejectReason, quoteSource);

        LpCallbackDTO dto = new LpCallbackDTO();
        dto.setOrderId(tradeOrderId);
        dto.setLpOrderId(lpOrderId);
        dto.setClOrdId(clOrdId);
        dto.setExecPrice(execPrice);
        dto.setLpStatus(lpStatus);
        dto.setRejectReason(rejectReason);
        dto.setRawResponse(rawMessage);
        dto.setQuoteSourceCode(quoteSource);

        try {
            ordersClient.lpCallback(dto);
        } catch (Exception e) {
            log.error("LpResultListener.lpCallback failed for orderId={}: {}", tradeOrderId, e.getMessage(), e);
        }
    }
}
