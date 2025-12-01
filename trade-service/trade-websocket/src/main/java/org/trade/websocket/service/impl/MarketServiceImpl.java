package org.trade.websocket.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.dto.SymbolDepthDTO;
import org.springblade.common.dto.SymbolPriceDTO;
import org.springblade.core.plugin.mqtt.vo.TopicHeader;
import org.springblade.core.redis.cache.BladeRedis;
import org.springblade.core.tool.utils.Func;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.trade.websocket.server.session.Session;
import org.trade.websocket.server.session.SessionManager;
import org.trade.websocket.server.session.SubscribeManager;
import org.trade.websocket.server.utils.SocketUtil;
import org.trade.websocket.server.utils.TopicUtil;
import org.trade.websocket.service.IMarketService;
import org.trade.websocket.topicservice.DepthService;
import org.trade.websocket.topicservice.SymbolService;

import java.util.Iterator;
import java.util.List;

/**
 * 行情处理 服务类实现类
 */
@Slf4j
@Service
public class MarketServiceImpl implements IMarketService {

	private static final SubscribeManager subscribeManager = SubscribeManager.getInstance();
	private static final SessionManager sessionManager = SessionManager.getInstance();

	/**
	 * 发送报价 websocket
	 * @param symbolPriceDTO
	 */
	@Override
	public void sendPriceWs(SymbolPriceDTO symbolPriceDTO) {
		String symbolPriceStr = JSON.toJSONString(symbolPriceDTO);
		SymbolPriceDTO symbolPrice = JSON.parseObject(symbolPriceStr, SymbolPriceDTO.class);// 转换消息体对象
		String dataSource = symbolPrice.getDatasource();
		String[] dataSourceSplit = dataSource.split("-");

		TopicHeader topicHeader = new TopicHeader(symbolPrice.getPriceData().getId()+"", "000000", null, "symbol");
		// 转换 topic 消息内容值 Socket 对象
		String topicBodyStr = SymbolService.zipTopicBody(symbolPrice);
		JSONObject socketData = TopicUtil.marketSocket(topicHeader.getMsgId(), topicBodyStr);

		// 发送行情源报价深度数据
		String websocketTopic = null;
		if (symbolPrice.getSymbol() != null && symbolPrice.getAccountGroupId() != null)
			websocketTopic = String.format("/%s/symbol/%s/%s", topicHeader.getTenantId(), symbolPrice.getSymbol(), symbolPrice.getAccountGroupId());
		else  websocketTopic = String.format("/%s/symbol/%s/%s", topicHeader.getTenantId(), dataSourceSplit[0], dataSourceSplit[1]);

		List<String> sessionIdList = subscribeManager.findAllSessionIdByTopic(websocketTopic);
		if (Func.isNotEmpty(sessionIdList)) {
			Iterator<String> iterator = sessionIdList.iterator();
			while (iterator.hasNext()) {
				String sessionId = iterator.next();
				Session session = sessionManager.findBySessionId(sessionId);
				// 根据检索条件过滤内容
				SocketUtil.sendMessage(session.getChannel(), socketData);
			}
		}
	}

	/**
	 * 发送深度 websocket
	 * @param symbolDepthDTO
	 * @return
	 */
	@Override
	public void sendDepthWs(SymbolDepthDTO symbolDepthDTO) {
		String symbolDepthStr = JSON.toJSONString(symbolDepthDTO);
		SymbolDepthDTO symbolDepth = JSON.parseObject(symbolDepthStr, SymbolDepthDTO.class);

		String dataSource = symbolDepth.getDatasource();
		String[] dataSourceSplit = dataSource.split("-");

		TopicHeader topicHeader = new TopicHeader(symbolDepth.getTs()+"", "000000", null, "depth");
		// 转换 topic 消息内容值 Socket 对象
		String topicBodyStr = DepthService.zipTopicBody(symbolDepth);
		JSONObject socketData = TopicUtil.marketSocket(topicHeader.getMsgId(), topicBodyStr);

		// 发送行情源报价深度数据
		String websocketTopic = null;
		if (symbolDepth.getSymbol() != null && symbolDepth.getAccountGroupId() != null)
			websocketTopic = String.format("/%s/depth/%s/%s", topicHeader.getTenantId(), symbolDepth.getSymbol(), symbolDepth.getAccountGroupId());
		else  websocketTopic = String.format("/%s/depth/%s/%s", topicHeader.getTenantId(), dataSourceSplit[0], dataSourceSplit[1]);

		List<String> sessionIdList = subscribeManager.findAllSessionIdByTopic(websocketTopic);
		if (Func.isNotEmpty(sessionIdList)) {
			Iterator<String> iterator = sessionIdList.iterator();
			while (iterator.hasNext()) {
				String sessionId = iterator.next();
				Session session = sessionManager.findBySessionId(sessionId);
				// 根据检索条件过滤内容
				SocketUtil.sendMessage(session.getChannel(), socketData);
			}
		}
	}
}
