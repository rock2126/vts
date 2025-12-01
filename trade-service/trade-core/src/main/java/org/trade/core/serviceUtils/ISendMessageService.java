package org.trade.core.serviceUtils;

import org.trade.core.dto.TradeRecordsCreateDTO;
import org.trade.core.entity.AccountEntity;
import org.trade.core.entity.BagOrderEntity;
import org.trade.core.enums.AccountStatus;
import org.trade.core.enums.OrderType;
import org.trade.core.enums.TradeDirection;

import java.math.BigDecimal;

/**
 * 发送消息 服务类
 */
public interface ISendMessageService {

	/**
	 * 交易账户状态提醒
	 * @param id
	 * @param clientId
	 * @param accountStatus
	 */
	void msgAccountStatus(Long id, Long clientId, AccountStatus accountStatus);

	/**
	 * 账户资⾦变动提醒
	 * @param account
	 * @param type
	 */
	void msgAccountMoneyChange(AccountEntity account, String type);

	/**
	 * 订单创建提醒
	 * @param clientId
	 * @param orderId
	 */
	void msgOrderCreate(Long clientId, Long orderId);

	/**
	 * 订单成交提醒
	 * @param clientId
	 * @param orderId
	 * @param tradeVolume
	 * @param symbol
	 * @param orderType
	 * @param tradeDirection
	 */
	void msgOrderTrade(Long tradeAccountId,Long clientId, Long orderId, BigDecimal tradeVolume, String symbol, OrderType orderType, TradeDirection tradeDirection,BigDecimal price);

	/**
	 * 出⼊⾦审核提醒
	 * @param accountId
	 * @param clientId
	 * @param type
	 */
	void msgRechargeCashoutExamine(Long accountId, Long clientId, String type);

	/**
	 * 客户仓位提醒
	 * @param clientId
	 * @param bagOrderId
	 * @param type
	 */
	void msgClientMargin(Long clientId, Long bagOrderId, String type);

	void tradeSuc(TradeRecordsCreateDTO tradeRecordsCreateDTO, BagOrderEntity bagOrder);
}
