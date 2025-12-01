package org.trade.market.primexm.conf;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.trade.market.vo.MarketConnectInfo;

@Data
@EqualsAndHashCode(callSuper = true)
public class PrimexmConnectInfo extends MarketConnectInfo {
	private static final long serialVersionUID = 1L;

	/** 端口 */
	private int port;

	/** 用户名 */
	private String username;

	/** 密码 */
	private String password;

	/** senderCompId */
	private String senderCompId;

	/** targetCompId */
	private String targetCompId;

	/** resetOnLogon */
	private String resetOnLogon;

	/** ssl */
	private String ssl;

}
