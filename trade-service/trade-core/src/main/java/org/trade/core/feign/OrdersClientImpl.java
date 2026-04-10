package org.trade.core.feign;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.tool.api.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RestController;
import org.trade.core.dto.HedgeCallbackDTO;
import org.trade.core.entity.OrdersEntity;
import org.trade.core.enums.HedgeStatus;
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
        public R<Boolean> hedgeCallback(HedgeCallbackDTO dto) {
                log.info("hedgeCallback: orderId={} lpOrderId={} clOrdId={} status={} execPrice={}",
                        dto.getOrderId(), dto.getLpOrderId(), dto.getClOrdId(), dto.getHedgeStatus(), dto.getExecPrice());

                OrdersEntity order = ordersService.getById(dto.getOrderId());
                if (order == null) {
                        log.warn("hedgeCallback: order not found id={}", dto.getOrderId());
                        return R.fail("order not found: " + dto.getOrderId());
                }

                HedgeStatus status = Arrays.stream(HedgeStatus.values())
                        .filter(s -> s.getCode() == dto.getHedgeStatus())
                        .findFirst()
                        .orElse(HedgeStatus.NONE);

                order.setLpOrderId(dto.getLpOrderId());
                order.setHedgeStatus(status);
                order.setLpExecPrice(dto.getExecPrice());
                order.setLpResponse(dto.getRawResponse());
                if (dto.getDatasource() != null) {
                    order.setLpName(dto.getDatasource());
                }

                boolean updated = ordersService.updateById(order);
                log.info("hedgeCallback updated orderId={} status={} result={}", dto.getOrderId(), status, updated);
                return R.data(updated);
        }

}
