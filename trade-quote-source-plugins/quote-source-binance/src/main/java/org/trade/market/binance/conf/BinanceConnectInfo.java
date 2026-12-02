package org.trade.market.binance.conf;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.trade.market.vo.MarketConnectInfo;

@Data
@EqualsAndHashCode(callSuper = true)
public class BinanceConnectInfo extends MarketConnectInfo {
	private static final long serialVersionUID = 1L;
	/** Binance官方公共行情入口，可在行情源配置中覆盖。 */
	private String streamUrl = "wss://data-stream.binance.vision:443";

	/** 更新速度: 1000ms 或者 100ms */
	private int speed = 100;

	/** levels 表示几档买卖单信息, 可选 5/10/20档 */
	private int levels = 20;

}
