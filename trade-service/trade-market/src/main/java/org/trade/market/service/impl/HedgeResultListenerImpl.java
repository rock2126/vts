package org.trade.market.service.impl;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.trade.core.dto.HedgeCallbackDTO;
import org.trade.core.feign.IOrdersClient;
import org.trade.market.service.IHedgeResultListener;

import java.math.BigDecimal;

/**
 * LP 执行回报监听实现
 * 接收 ds-onezero-jar 的 ExecutionReport 回调，通过 Feign 通知 trade-core 更新对冲状态
 */
@Slf4j
@Service
@AllArgsConstructor
public class HedgeResultListenerImpl implements IHedgeResultListener {

    private final IOrdersClient ordersClient;

    @Override
    public void onExecutionReport(Long tradeOrderId, String lpOrderId, String clOrdId,
                                   BigDecimal execPrice, int hedgeStatus, String rejectReason, String rawMessage,
                                   String datasource) {
        log.info("HedgeResultListener: orderId={} lpOrderId={} clOrdId={} status={} execPrice={} reject={} datasource={}",
                tradeOrderId, lpOrderId, clOrdId, hedgeStatus, execPrice, rejectReason, datasource);

        HedgeCallbackDTO dto = new HedgeCallbackDTO();
        dto.setOrderId(tradeOrderId);
        dto.setLpOrderId(lpOrderId);
        dto.setClOrdId(clOrdId);
        dto.setExecPrice(execPrice);
        dto.setHedgeStatus(hedgeStatus);
        dto.setRejectReason(rejectReason);
        dto.setRawResponse(rawMessage);
        dto.setDatasource(datasource);

        try {
            ordersClient.hedgeCallback(dto);
        } catch (Exception e) {
            log.error("HedgeResultListener.hedgeCallback failed for orderId={}: {}", tradeOrderId, e.getMessage(), e);
        }
    }
}
