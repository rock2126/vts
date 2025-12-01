package org.trade.market.huobi.conf;

import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.trade.market.vo.MarketConnectInfo;

@Data
@EqualsAndHashCode(callSuper = true)
public class HuobiConnectInfo extends MarketConnectInfo {
	private static final long serialVersionUID = 1L;

	/** websocket 访问地址 */
	private String websocketHost;

	/** API_KEY */
	private String appKey;

	/** SECRET_KEY */
	private String secretKey;
}
