package org.trade.websocket.constant;

import static org.trade.websocket.constant.AppConst.*;

/**
 * 主题消息 服务类 常量
 * 常量值与MQ主题对应
 */
public interface TopicServiceConst {
	/**
	 * 服务类前缀
	 */
	String TOPIC_SERVICE_PRE = "message_topic_";
	/**
	 * 站内公告
	 */
	String TOPIC_NOTICE = TOPIC_SERVICE_PRE + MESSAGE_ID_NOTICE;

	/**
	 * p2p消息
	 */
	String TOPIC_P2P = TOPIC_SERVICE_PRE + MESSAGE_ID_P2P;
	/**
	 * 数据监控
	 */
	String TOPIC_MONITOR = TOPIC_SERVICE_PRE + MESSAGE_ID_MONITOR;

	/**
	 * 大屏数据
	 */
	String TOPIC_BIG_SCREEN = TOPIC_SERVICE_PRE + MESSAGE_ID_BIG_SCREEN;

	/**
	 * 行情数据
	 */
	String TOPIC_SYMBOL = TOPIC_SERVICE_PRE + MESSAGE_ID_SYMBOL;

	/**
	 * 行情深度数据
	 */
	String TOPIC_DEPTH = TOPIC_SERVICE_PRE + MESSAGE_ID_DEPTH;

	/**
	 * 交易信息
	 */
	String TOPIC_TRADE = TOPIC_SERVICE_PRE + MESSAGE_ID_TRADE;

	/**
	 * 消息
	 */
	String TOPIC_MSG = TOPIC_SERVICE_PRE + MESSAGE_ID_MSG;

	/**
	 * 指定订阅频道消息
	 */
	String TOPIC_DIRECTED = TOPIC_SERVICE_PRE + MESSAGE_ID_DIRECTED;

	/**
	 * 事件回调
	 */
	String TOPIC_EVENT_CALLBACK = TOPIC_SERVICE_PRE + MESSAGE_ID_EVENT_CALLBACK;
}
