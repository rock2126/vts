package org.trade.market.onezero.conf;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.trade.market.vo.MarketConnectInfo;

@Data
@EqualsAndHashCode(callSuper = true)
public class OnezeroConnectInfo extends MarketConnectInfo {
	private static final long serialVersionUID = 1L;

	/** 端口 */
	private int port;

	/** 用户名（QuoteSenderCompID） */
	private String username;

	/** 密码 */
	private String password;

	/** senderCompId */
	private String senderCompId;

	/** targetCompId */
	private String targetCompId;

	/** resetOnLogon */
	private String resetOnLogon;

	/** ssl (OneZero 使用 TLSv1.2，固定为 Y) */
	private String ssl;

}
