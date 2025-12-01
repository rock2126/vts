package org.trade.websocket.constant;

/**
 * websocket 服务类 常量
 */
public interface SocketServiceConst {
	/**
	 * websocket服务类前缀
	 */
	String WEBSOCKET_SERVICE_PRE = "websocket_service_";
	/**
	 * unknown 未知消息
	 */
	String WEBSOCKET_SERVICE_UNKNOWN = WEBSOCKET_SERVICE_PRE + AppConst.MESSAGE_ID_UNKNOWN;
	/**
	 * p2p 端对端 消息
	 */
	String WEBSOCKET_SERVICE_P2P = WEBSOCKET_SERVICE_PRE + AppConst.MESSAGE_ID_P2P;
	/**
	 * heartbeat 心跳 消息
	 */
	String WEBSOCKET_SERVICE_HEARTBEAT = WEBSOCKET_SERVICE_PRE + AppConst.MESSAGE_ID_HEARTBEAT;
	/**
	 * subscribe 频道订阅  消息
	 */
	String WEBSOCKET_SERVICE_SUBSCRIBE = WEBSOCKET_SERVICE_PRE + AppConst.MESSAGE_ID_SUBSCRIBE;
	/**
	 * monitor 数据监控 消息
	 */
	String WEBSOCKET_SERVICE_MONITOR = WEBSOCKET_SERVICE_PRE + AppConst.MESSAGE_ID_MONITOR;
	String WEBSOCKET_SERVICE_BIG_SCREEN = WEBSOCKET_SERVICE_PRE + AppConst.MESSAGE_ID_BIG_SCREEN;

	/**
	 * 行情数据
	 */
//	String WEBSOCKET_SERVICE_SYMBOL = WEBSOCKET_SERVICE_PRE + AppConst.MESSAGE_ID_SYMBOL;
	/**
	 * 深度数据
	 */
//	String WEBSOCKET_SERVICE_DEPTH = WEBSOCKET_SERVICE_PRE + AppConst.MESSAGE_ID_DEPTH;
	/**
	 * 交易数据
	 */
//	String WEBSOCKET_SERVICE_TRADE = WEBSOCKET_SERVICE_PRE + AppConst.MESSAGE_ID_TRADE;
}
