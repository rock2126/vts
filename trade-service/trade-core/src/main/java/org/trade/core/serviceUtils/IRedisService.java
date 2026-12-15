package org.trade.core.serviceUtils;

import com.alibaba.fastjson.JSONObject;
import org.trade.core.entity.BagOrderEntity;
import org.trade.core.entity.OrdersEntity;
import org.trade.core.enums.MarginType;
import org.trade.core.enums.TradeDirection;

import java.math.BigDecimal;
import java.util.List;

/**
 * redis 操作 服务类
 */
public interface IRedisService {


	/**
	 * 获取价格JSON
	 * @param hashKey
	 * @return
	 */
	JSONObject getPriceJson(String hashKey);

	/**
	 * 获取价格JSON
	 * @param hashKey
	 * @return
	 */
	JSONObject getPriceJsonReturn(String hashKey);

	/**
	 * 获取深度JSON
	 * @param hashKey
	 * @return
	 */
	JSONObject getDepthJson(String hashKey);

	/**
	 * 获取价格
	 * @param hashKey
	 * @param tradeDirection
	 * @return
	 */
	BigDecimal getPrice(String hashKey, TradeDirection tradeDirection);

	/**
	 * 新增委托
	 * @param limitOrder
	 * @param accountGroupId
	 * @return
	 */
	Boolean addLimitOrder(OrdersEntity limitOrder, Long accountGroupId);

	/**
	 * 修改委托
	 * @param limitOrder
	 * @param accountGroupId
	 * @return
	 */
	Boolean updateLimitOrder(OrdersEntity limitOrder, Long accountGroupId);

	/**
	 * 删除委托
	 * @param limitOrder
	 * @param accountGroupId
	 * @return
	 */
	Boolean deleteLimitOrder(OrdersEntity limitOrder, Long accountGroupId);

	/**
	 * 修改持仓
	 * @param bagOrder
	 * @return
	 */
	Boolean updateBagOrder(BagOrderEntity bagOrder);

	/**
	 * 删除持仓
	 * @param bagOrder
	 * @return
	 */
	Boolean deleteBagOrder(BagOrderEntity bagOrder);

	/**
	 * 创建订单基础信息查询
	 * @param accountId
	 * @param accountGroupId
	 * @param symbol
	 * @return
	 */
	Object orderBaseInfo(Long accountId, Long accountGroupId, String symbol);

	/**
	 * 查询持仓
	 * @param symbol
	 * @param accountGroupId
	 * @param bagOrderId
	 * @return
	 */
	BagOrderEntity getBagOrder(String symbol, Long accountGroupId, Long bagOrderId);

	/**
	 * 查询用户全仓持仓单
	 * @param accountId
	 * @return
	 */
	List<Object> getBagOrderCross(Long accountId);

	/**
	 * 查询用户逐仓持仓单
	 * @param accountId
	 * @return
	 */
	List<Object> getBagOrderIsolated(Long accountId);

	/**
	 * 查询净额模式下指定品种和保证金类型的持仓
	 *
	 * @param accountId 交易账户 ID
	 * @param accountGroupId 账户组 ID
	 * @param symbol 交易品种
	 * @param marginType 保证金类型
	 * @return 匹配的持仓，没有则返回 null
	 */
	BagOrderEntity getNettingBagOrder(Long accountId, Long accountGroupId, String symbol, MarginType marginType);

	/**
	 * 查询用户逐仓+全仓数量
	 * @param accountId
	 * @return
	 */
	long getBagOrderSize(Long accountId);

}
