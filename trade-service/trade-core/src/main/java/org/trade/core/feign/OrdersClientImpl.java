package org.trade.core.feign;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.tool.api.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RestController;
import org.trade.core.dto.LpCallbackDTO;
import org.trade.core.entity.OrdersEntity;
import org.trade.core.enums.LpStatus;
import org.trade.core.service.IOrdersService;
import org.trade.core.service.ITradeRecordsService;
import org.trade.core.vo.CollectTradeAmountParamVO;
import org.trade.core.vo.CollectTradeAmountVO;

import java.util.Arrays;


@Slf4j
@RestController
@AllArgsConstructor
public class OrdersClientImpl implements IOrdersClient {
	@Autowired
	private org.trade.core.service.HedgeFillLedger hedgeLedger;

        @Autowired
        private ITradeRecordsService tradeRecordsService;

        @Autowired
        private IOrdersService ordersService;

        /**
         * 采集交易额
         * @param collectTradeAmountParamVO
         * @return
         */
        @Override
        public R<CollectTradeAmountVO> collectTradeAmount(CollectTradeAmountParamVO collectTradeAmountParamVO) {
                return R.data(tradeRecordsService.collectTradeAmount(collectTradeAmountParamVO.getStartTime(), collectTradeAmountParamVO.getEndTime()));
        }

        /**
         * A-Book 对冲结果回调：更新订单 LP 字段
         */
        @Override
        public R<Boolean> lpCallback(LpCallbackDTO dto) {
                log.info("lpCallback: orderId={} lpOrderId={} clOrdId={} status={} execPrice={}",
                        dto.getOrderId(), dto.getLpOrderId(), dto.getClOrdId(), dto.getLpStatus(), dto.getExecPrice());

                if (dto.getLpStatus() == null) return R.fail("Incomplete LP callback");
                Long legId = org.trade.market.vo.HedgeLegId.decode(dto.getClOrdId());
                if (legId != null) return R.data(hedgeLedger.acknowledge(legId, dto));
                if (dto.getOrderId() == null) return R.fail("Incomplete LP callback");
                // A cancel rejection describes the cancel request, not the underlying order.
                boolean cancelRejected = dto.getLpStatus() == 5;
                LpStatus status = Arrays.stream(LpStatus.values()).filter(s -> s.getCode() == dto.getLpStatus()).findFirst().orElse(null);
                if (!cancelRejected && status != LpStatus.FILLED && status != LpStatus.PARTIAL && status != LpStatus.PARTIAL_CLOSED
                    && status != LpStatus.REJECTED && status != LpStatus.CANCELED) {
                    return R.fail("Unsupported LP execution status");
                }
                boolean updated = ordersService.lambdaUpdate().eq(OrdersEntity::getId, dto.getOrderId())
                    .in(OrdersEntity::getLpStatus, LpStatus.UNCONFIRMED, LpStatus.SENT, LpStatus.PARTIAL)
                    .and(q -> q.isNull(OrdersEntity::getLpName).or().eq(OrdersEntity::getLpName, dto.getQuoteSourceCode()))
                    .set(!cancelRejected, OrdersEntity::getLpStatus, status)
                    .set(dto.getLpOrderId() != null, OrdersEntity::getLpOrderId, dto.getLpOrderId())
                    .set(dto.getExecPrice() != null, OrdersEntity::getLpExecPrice, dto.getExecPrice())
                    .set(dto.getQuoteSourceCode() != null, OrdersEntity::getLpName, dto.getQuoteSourceCode())
                    .set(OrdersEntity::getLpResponse, dto.getRawResponse()).update();
                if (!updated) log.warn("Skipped LP callback orderId={} status={}", dto.getOrderId(), dto.getLpStatus());
                return R.data(updated);
        }

}
