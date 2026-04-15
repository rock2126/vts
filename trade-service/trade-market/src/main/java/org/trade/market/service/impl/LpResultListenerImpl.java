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
 * 接收 ds-onezero-jar 的 ExecutionReport 回调，通过 Feign 通知 trade-core 更新对冲状态
 */
@Slf4j
@Service
@AllArgsConstructor
public class LpResultListenerImpl implements ILpResultListener {

    private final IOrdersClient ordersClient;

    @Override
    public void onExecutionReport(Long tradeOrderId, String lpOrderId, String clOrdId,
                                   BigDecimal execPrice, int lpStatus, String rejectReason, String rawMessage,
                                   String datasource) {
        log.info("LpResultListener: orderId={} lpOrderId={} clOrdId={} status={} execPrice={} reject={} datasource={}",
                tradeOrderId, lpOrderId, clOrdId, lpStatus, execPrice, rejectReason, datasource);

        LpCallbackDTO dto = new LpCallbackDTO();
        dto.setOrderId(tradeOrderId);
        dto.setLpOrderId(lpOrderId);
        dto.setClOrdId(clOrdId);
        dto.setExecPrice(execPrice);
        dto.setLpStatus(lpStatus);
        dto.setRejectReason(rejectReason);
        dto.setRawResponse(rawMessage);
        dto.setDatasource(datasource);

        try {
            ordersClient.lpCallback(dto);
        } catch (Exception e) {
            log.error("LpResultListener.lpCallback failed for orderId={}: {}", tradeOrderId, e.getMessage(), e);
        }
    }
}
