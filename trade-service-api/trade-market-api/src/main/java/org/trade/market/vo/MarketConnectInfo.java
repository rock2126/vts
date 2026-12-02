package org.trade.market.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 连接信息
 */
@Data
public class MarketConnectInfo implements Serializable {
	private static final long serialVersionUID = 1L;

	/** 行情源Id */
	private Long id;

	/** 行情源code */
	private String quoteSourceCode;

	/** 访问地址 */
	private String host;

	/** 超时时间 */
	private Long timeout = 180000L;

}
