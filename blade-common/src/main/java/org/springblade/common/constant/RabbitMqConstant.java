package org.springblade.common.constant;

/**
 * RabbitMQ Key
 * @author weikun
 */
public class RabbitMqConstant {

	/*********************************** follow 跟单 ***********************************/

	/** 跟单交换机 */
	public final static String FOLLOW_EXCHANGE = "followExchange";
	/** 创建订单 */
	public final static String FOLLOW_CREATE_ORDER_QUEUE = "queue.follow.create-order";
	/** 成交记录 */
	public final static String FOLLOW_TRADE_RECORDS_QUEUE = "queue.follow.trade-records";
	/** 跟单止盈止损 */
	public final static String FOLLOW_STOP_PROFIT_LOSS_QUEUE = "queue.follow.stop-profit-loss";

	/*********************************** message 消息 ***********************************/

	/** 消息交换机 */
	public final static String MESSAGE_EXCHANGE = "messageExchange";
	/** 发送消息队列 */
	public final static String MESSAGE_SEND_MESSAGE_QUEUE = "queue.message.send-message";
	/** 发送MQTT队列 */
	public final static String MESSAGE_SEND_MQTT_QUEUE = "queue.message.send-mqtt";
	/** 发送模版消息队列 */
	public final static String MESSAGE_SEND_TEMPLATE_QUEUE = "queue.message.send-template";

	/*********************************** core 交易核心 ***********************************/

	/** 交易交换机 */
	public final static String TRADE_EXCHANGE = "tradeExchange";
	/** 创建订单 */
	public final static String CORE_CREATE_ORDER_QUEUE = "queue.trade.create-order";
	/** 成交订单 */
	public final static String CORE_TRADE_ORDER_QUEUE = "queue.trade.trade-order";

	/*********************************** Trade Solana 链信息 ***********************************/

	/** 交易Solana交换机 */
	public final static String TRADE_SOLANA_EXCHANGE = "tradeSolanaExchange";
	/** 交易记录Solana链队列 */
	public final static String TRADE_RECORD_SOLANA_QUEUE = "queue.trade.record.solana";

	/*********************************** email 邮件 ***********************************/

	/** 邮件交换机 */
	public final static String EMAIL_EXCHANGE = "emailExchange";
	/** 发送邮件 */
	public final static String EMAIL_SEND_EMAIL_QUEUE = "queue.email.send-email";

	public final static String FIRST_DEPSOIT_ACTIVITY_EXCHANGE = "firstDepositActivityExchange";

	public final static String FIRST_DEPOSIT_ACTIVITY_QUEUE = "queue.first.deposit-activity";


	public final static String TRADE_ORDER_ACTIVITY_EXCHANGE = "tradeOrderActivityExchange";

	public final static String TRADE_ORDER_ACTIVITY_QUEUE = "queue.trade.order-activity";

	/*********************************** WS 账户/订单同步推送 ***********************************/

	/** WS同步交换机 */
	public final static String WS_SYNC_EXCHANGE = "wsSyncExchange";
	/** WS交易同步队列（账户余额、持仓等推送给 trade-websocket） */
	public final static String WS_TRADE_SYNC_QUEUE = "queue.ws.trade-sync";

	/*********************************** SMS 短信 ***********************************/

	/** 短信交换机 */
	public final static String SMS_EXCHANGE = "smsExchange";
	/** 发送邮件 */
	public final static String SMS_SEND_SMS_QUEUE = "queue.sms.send-sms";


	/**以下是延时队列配置**/
	public static final String MAIN_EXCHANGE = "paymentOrderExchange";
	public static final String MAIN_QUEUE = "paymentOrderQueue";
	public static final String DLX_EXCHANGE = "paymentOrderDlxExchange";
	public static final String DLX_QUEUE = "paymentOrderDlxQueue";
	public static final String ROUTING_KEY = "paymentOrderRoutingKey";
	public static final String DLX_ROUTING_KEY = "paymentOrderDlxRoutingKey";
}
