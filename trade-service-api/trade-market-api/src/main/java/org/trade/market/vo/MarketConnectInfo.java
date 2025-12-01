package org.trade.market.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 连接信息
 */
@Data
public class MarketConnectInfo implements Serializable {
	private static final long serialVersionUID = 1L;

	/** 数据源Id */
	private Long id;

	/** 数据源code */
	private String datasource;

	/** 访问地址 */
	private String host;

	/** 超时时间 */
	private Long timeout = 180000L;

}
