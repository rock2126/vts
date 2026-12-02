package org.trade.market.mt5.conf;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.trade.market.vo.MarketConnectInfo;

/**
 * MT5 Properties 配置
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class Mt5ConnectInfo extends MarketConnectInfo {
	private static final long serialVersionUID = 1L;

	/** 用户 */
	private Long user;

	/** 密码 */
	private String password;

	/** 端口 */
	private Integer port;

}
