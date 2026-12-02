package org.trade.websocket.server.props;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import static org.trade.websocket.server.props.SocksProperties.PROPERTIES_PREFIX;

/**
 * Socks配置
 */
@Data
@Configuration
@ConfigurationProperties(PROPERTIES_PREFIX)
public class SocksProperties {
	/**
	 * 配置文件节点前缀
	 */
	public static final String PROPERTIES_PREFIX = "netty.websocket";
	/**
	 * 主机地址
	 */
	private String ip = "0.0.0.0";
	/**
	 * 端口
	 */
	private Integer port = 19109;

	/**
	 * 读写空闲时间（单位：秒）
	 */
	private Integer allIdleTimeSeconds;
	/**
	 * 主线程数量
	 */
	private String bossGroupNum;
	/**
	 * 工作线程数量
	 */
	private String workGroupNum;

	private int handlerThreads = 8;
	private int handlerQueueCapacity = 1024;

	/**
	 * 连接URI地址
	 */
	private String path;

	/**
	 * 开启系统事件回调（开启后会对外同步服务相关事件，发送至MQTT）
	 */
	private boolean enableEventCallback;
}
