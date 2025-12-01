package org.trade.websocket.constant;

/**
 * @Description 服务常量
 * @Author zhaoxz
 * @Date 2021/12/24
 */
public interface AppConst {

	/**
	 * 应用名称
	 */
	String APPLICATION_NAME = "blade-websocket";

	/**
	 * 未知消息
	 */
	String MESSAGE_ID_UNKNOWN = "unknown";
	/**
	 * 事件回调，方便通知外部系统相关事件操作；
	 */
	String MESSAGE_ID_EVENT_CALLBACK = "eventCallback";

	/**
	 * 指定频道消息
	 */
	String MESSAGE_ID_DIRECTED = "directed";

	/**
	 * 心跳消息
	 */
	String MESSAGE_ID_HEARTBEAT = "heartbeat";

	/**
	 * 订阅消息
	 */
	String MESSAGE_ID_SUBSCRIBE = "subscribe";

	/**
	 * 站内信通知
	 */
	String MESSAGE_ID_NOTICE = "notice";

	/**
	 * 端对端通知
	 */
	String MESSAGE_ID_P2P = "p2p";

	/**
	 * 数据监控
	 */
	String MESSAGE_ID_MONITOR = "monitor";
	/**
	 * 大屏数据
	 */
	String MESSAGE_ID_BIG_SCREEN = "bigScreen";
	/**
	 * 行情数据
	 */
	String MESSAGE_ID_SYMBOL = "symbol";
	/**
	 * 行情深度数据
	 */
	String MESSAGE_ID_DEPTH = "depth";
	/**
	 * 交易数据
	 */
	String MESSAGE_ID_TRADE = "trade";
	/**
	 * 消息
	 */
	String MESSAGE_ID_MSG = "msg";

	/**
	 * 禁止多客户端连接消息
	 */
	String MESSAGE_ID_FORBID_MORE_CLIENT_CONNECTION = "forbidMCC";

	/**
	 * 多客户端连接开关
	 */
	String PARAM_CACHE_KEY_SETTING_MORE_CLIENT_CONNECTION = "blade:websocket::forbid-more-client";


	/**
	 * 租户监控 数据上报
	 */
	String CACHE_KEY_TENANT_MONITOR_REPORT = "blade:websocket::tenant-monitor-report";


}
