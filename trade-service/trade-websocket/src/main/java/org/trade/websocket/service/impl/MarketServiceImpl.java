package org.trade.websocket.service.impl;

import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.dto.SymbolDepthDTO;
import org.springblade.common.dto.SymbolPriceDTO;
import org.springframework.stereotype.Service;
import org.trade.websocket.server.session.SubscribeManager;
import org.trade.websocket.server.utils.SocketUtil;
import org.trade.websocket.server.utils.TopicUtil;
import org.trade.websocket.service.IMarketService;
import org.trade.websocket.topicservice.DepthService;
import org.trade.websocket.topicservice.SymbolService;


/**
 * 行情处理 服务类实现类
 */
@Slf4j
@Service
public class MarketServiceImpl implements IMarketService {

	private static final SubscribeManager subscribeManager = SubscribeManager.getInstance();

	/**
	 * 发送报价 websocket
	 * @param symbolPriceDTO
	 */
	@Override
	public void sendPriceWs(SymbolPriceDTO symbolPrice) {
		// 转换 topic 消息内容值 Socket 对象
		String topicBodyStr = SymbolService.zipTopicBody(symbolPrice);
		JSONObject socketData = TopicUtil.marketSocket("symbol", topicBodyStr);

		// 发送行情源报价深度数据
		String websocketTopic = marketTopic("symbol", symbolPrice.getSymbol(), symbolPrice.getAccountGroupId(), symbolPrice.getQuoteSourceCode());
		if (websocketTopic == null) return;
		SocketUtil.sendMessageBySessionId(subscribeManager.findAllSessionIdByTopic(websocketTopic), socketData);
	}

	/**
	 * 发送深度 websocket
	 * @param symbolDepthDTO
	 * @return
	 */
	@Override
	public void sendDepthWs(SymbolDepthDTO symbolDepth) {
		// 转换 topic 消息内容值 Socket 对象
		String topicBodyStr = DepthService.zipTopicBody(symbolDepth);
		JSONObject socketData = TopicUtil.marketSocket("depth", topicBodyStr);

		// 发送行情源报价深度数据
		String websocketTopic = marketTopic("depth", symbolDepth.getSymbol(), symbolDepth.getAccountGroupId(), symbolDepth.getQuoteSourceCode());
		if (websocketTopic == null) return;
		SocketUtil.sendMessageBySessionId(subscribeManager.findAllSessionIdByTopic(websocketTopic), socketData);
	}

	private static String marketTopic(String type, String symbol, Long groupId, String source) {
		if (symbol != null && groupId != null) return "/000000/" + type + "/" + symbol + "/" + groupId;
		if (source == null) return null;
		int split = source.indexOf('-');
		if (split < 1 || split == source.length() - 1) return null;
		return "/000000/" + type + "/" + source.substring(0, split) + "/" + source.substring(split + 1);
	}
}
