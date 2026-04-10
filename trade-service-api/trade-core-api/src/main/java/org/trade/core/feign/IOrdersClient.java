package org.trade.core.feign;

import org.springblade.common.constant.AppNameConstant;
import org.springblade.core.tool.api.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.trade.core.dto.BagOrderStopOutDTO;
import org.trade.core.dto.HedgeCallbackDTO;
import org.trade.core.dto.ListenerFinshDTO;
import org.trade.core.entity.OrdersEntity;
import org.trade.core.vo.CollectTradeAmountParamVO;
import org.trade.core.vo.CollectTradeAmountVO;
import org.trade.core.vo.save.OrderCreateVO;

import jakarta.validation.Valid;
import java.time.LocalDateTime;

/**
 * 订单 Feign接口类
 */
@FeignClient(
	value = AppNameConstant.TRADE_CORE
)
public interface IOrdersClient {

	/**
	 * 接口前缀
	 */
	String API_PREFIX = "/coreFeign/orders";

	/**
	 * 采集交易额
	 * @return
	 */
	@PostMapping(API_PREFIX + "/collectTradeAmount")
	R<CollectTradeAmountVO> collectTradeAmount(@Valid @RequestBody CollectTradeAmountParamVO collectTradeAmountParamVO);

	/**
	 * LP 执行回报回调（A-Book 对冲结果通知）
	 * trade-market → trade-core
	 */
	@PostMapping(API_PREFIX + "/hedgeCallback")
	R<Boolean> hedgeCallback(@RequestBody HedgeCallbackDTO dto);

}
