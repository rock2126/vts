package org.trade.websocket.topicservice;

import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.dto.SymbolDepthDTO;
import org.springblade.common.dto.DepthDataDTO;
import java.util.List;

/** Preserves the compact public WebSocket market-data payload. */
@Slf4j
public final class DepthService {
    private DepthService() { }

	public static String zipTopicBody(SymbolDepthDTO symbolDepthDTO) {
		StringBuilder topicBodyStr = new StringBuilder();
		// asks
		if(symbolDepthDTO.getAsks().size() > 0) {
			List<DepthDataDTO> askList = symbolDepthDTO.getAsks();
			StringBuilder asksStr = new StringBuilder();
			for (int i = 0; i < askList.size(); i++) {
				try {
					DepthDataDTO depthData = askList.get(i);
					if (depthData != null) {
						asksStr.append(depthData.getPrice().stripTrailingZeros().toPlainString()).append("_").append(depthData.getAmount().stripTrailingZeros().toPlainString());
						if (i < askList.size()-1) asksStr.append(";");
					} else log.info("asks订单薄数据异常: {}", JSON.toJSONString(askList));
				} catch (Exception e) {
					log.error("asks订单薄数据异常 Exception: ", e);
				}
			}
			topicBodyStr.append(asksStr.toString());
		} else topicBodyStr.append("0");
		topicBodyStr.append(",");
		// bids
		if(symbolDepthDTO.getBids().size() > 0) {
			List<DepthDataDTO> bidList = symbolDepthDTO.getBids();
			StringBuilder bidsStr = new StringBuilder();
			for (int i = 0; i < bidList.size(); i++) {
				try {
					DepthDataDTO depthData = bidList.get(i);
					if (depthData != null) {
						bidsStr.append(depthData.getPrice().stripTrailingZeros().toPlainString()).append("_").append(depthData.getAmount().stripTrailingZeros().toPlainString());
						if (i < bidList.size()-1) bidsStr.append(";");
					} else log.info("bids订单薄数据异常: {}", JSON.toJSONString(bidList));
				} catch (Exception e) {
					log.error("bids订单薄数据异常 Exception: ", e);
				}
			}
			topicBodyStr.append(bidsStr.toString());
		} else topicBodyStr.append("0");
		topicBodyStr.append(",");
		// 数据源
		if (symbolDepthDTO.getSymbol() == null && symbolDepthDTO.getAccountGroupId() == null && symbolDepthDTO.getQuoteSourceCode() != null)
			topicBodyStr.append(symbolDepthDTO.getQuoteSourceCode()); else topicBodyStr.append("0");
		topicBodyStr.append(",");
		// 交易品种
		if (symbolDepthDTO.getSymbol() != null) topicBodyStr.append(symbolDepthDTO.getSymbol()); else topicBodyStr.append("0");
		topicBodyStr.append(",");
		// 交易账户组ID
		if (symbolDepthDTO.getAccountGroupId() != null) topicBodyStr.append(symbolDepthDTO.getAccountGroupId()); else topicBodyStr.append("0");
		topicBodyStr.append(",");
		// TS
		if (symbolDepthDTO.getTs() != null) topicBodyStr.append(symbolDepthDTO.getTs()); else topicBodyStr.append("0");

		return topicBodyStr.toString();
	}

}
