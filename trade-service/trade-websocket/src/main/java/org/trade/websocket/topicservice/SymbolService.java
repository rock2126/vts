package org.trade.websocket.topicservice;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.dto.PriceDataDTO;
import org.springblade.common.dto.SymbolPriceDTO;
import org.springblade.core.plugin.mqtt.service.IMqttConsumerService;
import org.springblade.core.plugin.mqtt.vo.TopicHeader;
import org.springblade.core.redis.cache.BladeRedis;
import org.springblade.core.tool.utils.Func;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.trade.websocket.constant.TopicServiceConst;
import org.trade.websocket.server.session.Session;
import org.trade.websocket.server.session.SessionManager;
import org.trade.websocket.server.session.SubscribeManager;
import org.trade.websocket.server.utils.SocketUtil;
import org.trade.websocket.server.utils.TopicUtil;

import java.util.Iterator;
import java.util.List;
import java.util.UUID;

/**
 * 行情数据（数据方向：mqtt > websocket > 用户）
 * 仅做大屏数据透传，相关数据的内容请自行根据需要在发送时进行定义。
 */
@Slf4j
@Service(TopicServiceConst.TOPIC_SYMBOL)
@AllArgsConstructor
public class SymbolService implements IMqttConsumerService {

	@Autowired
	private BladeRedis bladeRedis;

	private static final SubscribeManager subscribeManager = SubscribeManager.getInstance();
	private static final SessionManager sessionManager = SessionManager.getInstance();

	/**
	 * 业务处理
	 * 接收MQ消息下发至socket客户端，数据方向：MQ》socket服务》客户端
	 *
	 * @param uuid        mqtt消息头ID
	 * @param topic       主题名称
	 * @param topicHeader 消息头
	 * @param topicBody   消息体
	 * @return
	 */
	@Override
	public boolean handle(UUID uuid, String topic, TopicHeader topicHeader, Object topicBody) {
		log.debug("WS Server，行情数据[Symbol]，租户[{}]，MQ消息头ID[{}]，全局流水号[{}]，消息开始处理...", topicHeader.getTenantId(), uuid, topicHeader.getFlowId());
		// 转换消息体对象
		SymbolPriceDTO symbolPriceDTO = JSONObject.parseObject(JSON.toJSONString(topicBody), SymbolPriceDTO.class);
		String dataSource = symbolPriceDTO.getDatasource();
		String[] dataSourceSplit = dataSource.split("-");

		// 转换 topic 消息内容值 Socket 对象
		String topicBodyStr = zipTopicBody(symbolPriceDTO);
		JSONObject socketData = TopicUtil.marketSocket(topicHeader.getMsgId(), topicBodyStr);

		// 发送行情源报价深度数据
		String websocketTopic = null;
		if (symbolPriceDTO.getSymbol() != null && symbolPriceDTO.getAccountGroupId() != null)
			websocketTopic = String.format("/%s/symbol/%s/%s", topicHeader.getTenantId(), symbolPriceDTO.getSymbol(), symbolPriceDTO.getAccountGroupId());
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
		return true;
	}

	/**
	 * 压缩报价传输数据
	 * 数据格式：id,buy,buySize,sell,sellSize,dataSource,symbol,accountGroupId
	 * 示例数据：{ "header": { "msgId": "symbol" }, "body": "1735636763941,94044.6,0,94047.325,0,mt5-BTCUSD,BTC,1826081893542576129" }
	 * 源始数据：{ "header": { "msgId": "symbol" }, "body": { "symbol": "BTC", "accountGroupId": "1", "priceData": { "sellSize": "7.39088000", "sell": 94918.725, "buy": "94916.00000000", "id": 1735781921842, "buySize": "0.00720000" }, "dataSource": "binance-BTCUSDT" } }
	 * @param symbolPriceDTO
	 * @return
	 */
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
		if (symbolPriceDTO.getSymbol() == null && symbolPriceDTO.getAccountGroupId() == null && symbolPriceDTO.getDatasource() != null)
			topicBodyStr.append(symbolPriceDTO.getDatasource()); else topicBodyStr.append("0");
		topicBodyStr.append(",");
		// 交易品种
		if (symbolPriceDTO.getSymbol() != null) topicBodyStr.append(symbolPriceDTO.getSymbol()); else topicBodyStr.append("0");
		topicBodyStr.append(",");
		// 交易账户组ID
		if (symbolPriceDTO.getAccountGroupId() != null) topicBodyStr.append(symbolPriceDTO.getAccountGroupId()); else topicBodyStr.append("0");

		return topicBodyStr.toString();
	}
}
