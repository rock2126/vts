package org.trade.market.util;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;

import java.math.BigDecimal;

/**
 * 账户组点差计算（与 MarketServiceImpl.priceBookSpread 顶档公式完全一致）。
 */
public final class SpreadQuoteCalculator {

	private SpreadQuoteCalculator() {
	}

	/**
	 * 返回调整后的 top-of-book [bid, ask]，配置无效或价格非法时返回 null。
	 */
	public static BigDecimal[] applyTopOfBookSpread(String spreadConfStr, BigDecimal rawBid, BigDecimal rawAsk, BigDecimal symbolDecimal) {
		if (spreadConfStr == null || rawBid == null || rawAsk == null || symbolDecimal == null
			|| rawBid.compareTo(BigDecimal.ZERO) <= 0 || rawAsk.compareTo(rawBid) < 0) {
			return null;
		}
		JSONObject spreadJson = JSON.parseObject(spreadConfStr);
		if (spreadJson == null || !spreadJson.containsKey("type")) {
			return null;
		}
		String spreadType = spreadJson.getString("type");
		JSONObject valueJson = spreadJson.getJSONObject(spreadType);
		if (valueJson == null) {
			return null;
		}
		BigDecimal buySpread = valueJson.getBigDecimal("buy");
		if (buySpread == null) {
			return null;
		}
		BigDecimal adjustedAsk;
		if ("fixed".equals(spreadType)) {
			adjustedAsk = rawBid.add(buySpread.multiply(symbolDecimal));
		} else if ("float".equals(spreadType)) {
			adjustedAsk = rawAsk.add(buySpread.multiply(symbolDecimal));
		} else {
			return null;
		}
		if (adjustedAsk.compareTo(rawBid) < 0) {
			return null;
		}
		return new BigDecimal[]{rawBid, adjustedAsk};
	}
}
