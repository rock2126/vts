package org.trade.websocket.topicservice;

import org.springblade.common.dto.SymbolPriceDTO;
import org.springblade.common.dto.PriceDataDTO;

/** Preserves the compact public WebSocket market-data payload. */
public final class SymbolService {
    private SymbolService() { }

	public static String zipTopicBody(SymbolPriceDTO symbolPriceDTO) {
		StringBuilder topicBodyStr = new StringBuilder();
		// 报价信息
		if (symbolPriceDTO.getPriceData() != null) {
			PriceDataDTO priceData = symbolPriceDTO.getPriceData();
			if (priceData.getId() != null) topicBodyStr.append(priceData.getId()); else topicBodyStr.append("0");
			topicBodyStr.append(",");
			if (priceData.getBuy() != null) topicBodyStr.append(priceData.getBuy().stripTrailingZeros().toPlainString()); else topicBodyStr.append("0");
			topicBodyStr.append(",");
			if (priceData.getBuySize() != null) topicBodyStr.append(priceData.getBuySize().stripTrailingZeros().toPlainString()); else topicBodyStr.append("0");
			topicBodyStr.append(",");
			if (priceData.getSell() != null) topicBodyStr.append(priceData.getSell().stripTrailingZeros().toPlainString()); else topicBodyStr.append("0");
			topicBodyStr.append(",");
			if (priceData.getSellSize() != null) topicBodyStr.append(priceData.getSellSize().stripTrailingZeros().toPlainString()); else topicBodyStr.append("0");
			topicBodyStr.append(",");
		} else topicBodyStr.append("0,0,0,0,0,");
		// 数据源
		if (symbolPriceDTO.getSymbol() == null && symbolPriceDTO.getAccountGroupId() == null && symbolPriceDTO.getQuoteSourceCode() != null)
			topicBodyStr.append(symbolPriceDTO.getQuoteSourceCode()); else topicBodyStr.append("0");
		topicBodyStr.append(",");
		// 交易品种
		if (symbolPriceDTO.getSymbol() != null) topicBodyStr.append(symbolPriceDTO.getSymbol()); else topicBodyStr.append("0");
		topicBodyStr.append(",");
		// 交易账户组ID
		if (symbolPriceDTO.getAccountGroupId() != null) topicBodyStr.append(symbolPriceDTO.getAccountGroupId()); else topicBodyStr.append("0");

		return topicBodyStr.toString();
	}
}
