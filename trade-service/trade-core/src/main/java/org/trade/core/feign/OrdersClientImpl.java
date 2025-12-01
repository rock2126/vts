package org.trade.core.feign;

import lombok.AllArgsConstructor;
import org.springblade.core.tool.api.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RestController;
import org.trade.core.service.IOrdersService;
import org.trade.core.service.ITradeRecordsService;
import org.trade.core.vo.CollectTradeAmountParamVO;
import org.trade.core.vo.CollectTradeAmountVO;

import java.math.BigDecimal;
import java.time.LocalDateTime;


@RestController
@AllArgsConstructor
public class OrdersClientImpl implements IOrdersClient {

	@Autowired
	private ITradeRecordsService tradeRecordsService;

	/**
	 * 采集交易额
	 * @param collectTradeAmountParamVO
	 * @return
	 */
	@Override
	public R<CollectTradeAmountVO> collectTradeAmount(CollectTradeAmountParamVO collectTradeAmountParamVO) {
		return R.data(tradeRecordsService.collectTradeAmount(collectTradeAmountParamVO.getStartTime(), collectTradeAmountParamVO.getEndTime()));
	}

}
