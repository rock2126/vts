package org.trade.core.feign;

import org.springblade.common.constant.AppNameConstant;
import org.springblade.core.tool.api.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.trade.core.entity.OrdersEntity;
import org.trade.core.vo.save.OrderCreateVO;
import org.trade.core.vo.save.OrderMarginCreateVO;
import org.trade.core.vo.save.OrderMarginToVolumeVO;
import org.trade.core.vo.save.OrderVolumeToMarginVO;

import javax.validation.Valid;

/**
 * 交易 Feign接口类
 */
@FeignClient(
	value = AppNameConstant.TRADE_CORE
)
public interface ITradeClient {

	/**
	 * 接口前缀
	 */
	String API_PREFIX = "/coreFeign/trade";

	/**
	 * 创建委托单
	 * @return
	 */
	@PostMapping(API_PREFIX + "/createOrder")
	R<OrdersEntity> createOrder(@Valid @RequestBody OrderCreateVO orderCreate);

	/**
	 * 根据保证金创建委托单
	 * @return
	 */
	@PostMapping(API_PREFIX + "/marginCreateOrder")
	R<OrdersEntity>  marginCreateOrder(@Valid @RequestBody OrderMarginCreateVO orderMarginCreateVO);

	/**
	 * 预估新订单保证金
	 * @param orderCreate
	 * @return
	 */
	@PostMapping(API_PREFIX + "/newOrderMargin")
	R<String> newOrderMargin(@Valid @RequestBody OrderCreateVO orderCreate);

	/**
	 * 计算单笔订单基础保证金
	 * @param orderVolumeToMarginVO
	 * @return
	 */
	@PostMapping(API_PREFIX + "/orderBaseMargin")
	R<String> orderBaseMargin(@Valid @RequestBody OrderVolumeToMarginVO orderVolumeToMarginVO);

	/**
	 * 根据订单基础保证金计算下单手数
	 * @param orderMarginToVolumeVO
	 * @return
	 */
	@PostMapping(API_PREFIX + "/baseMarginComputeVolume")
	R<String> baseMarginComputeVolume(@Valid @RequestBody OrderMarginToVolumeVO orderMarginToVolumeVO);

}
