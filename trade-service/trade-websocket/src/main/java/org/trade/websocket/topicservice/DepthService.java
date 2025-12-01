package org.trade.websocket.topicservice;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.dto.DepthDataDTO;
import org.springblade.common.dto.SymbolDepthDTO;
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
 * 行情深度数据（数据方向：mqtt > websocket > 用户）
 * 仅做大屏数据透传，相关数据的内容请自行根据需要在发送时进行定义。
 */
@Slf4j
@Service(TopicServiceConst.TOPIC_DEPTH)
@AllArgsConstructor
public class DepthService implements IMqttConsumerService {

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
		SymbolDepthDTO symbolDepthDTO = JSONObject.parseObject(JSON.toJSONString(topicBody), SymbolDepthDTO.class);
		String dataSource = symbolDepthDTO.getDatasource();
		String[] dataSourceSplit = dataSource.split("-");

		// 转换 topic 消息内容值 Socket 对象
		String topicBodyStr = zipTopicBody(symbolDepthDTO);
		JSONObject socketData = TopicUtil.marketSocket(topicHeader.getMsgId(), topicBodyStr);

		// 发送行情源报价深度数据
		String websocketTopic = null;
		if (symbolDepthDTO.getSymbol() != null && symbolDepthDTO.getAccountGroupId() != null)
			websocketTopic = String.format("/%s/depth/%s/%s", topicHeader.getTenantId(), symbolDepthDTO.getSymbol(), symbolDepthDTO.getAccountGroupId());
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
		return true;
	}

	/**
	 * 压缩深度传输数据
	 * 数据格式：asks(price_amount;price_amount;...),bids(price_amount;price_amount;...),dataSource,symbol,accountGroupId,ts
	 * 示例数据：{ "header": { "msgId": "depth" }, "body": "94399.495_3.40948;94400.275_0.00052;94400.895_2.06585;94400.905_0.00499;94401.005_0.19438;94401.215_0.0424;94401.915_0.0424;94402.115_0.078;94402.125_0.84533;94402.135_0.15867;94402.405_0.07399;94402.415_0.11009;94402.715_0.00774;94402.865_0.00006;94404.395_0.04126;94404.455_0.02648;94404.715_0.0424;94406.055_0.05296;94406.635_0.05296;94407.435_0.00011,94396.77_0.21542;94396.63_0.0018;94396.3_0.00006;94396.29_0.08861;94396.26_0.00011;94396_0.0072;94395_0.00008;94394.16_0.00012;94393.93_0.00008;94393.58_0.00029;94393.27_0.003;94393.12_0.00008;94392.8_0.0424;94392.28_0.00012;94392_0.00729;94390.78_0.00017;94390.24_0.00012;94389.76_0.00006;94389.24_0.00012;94389.09_0.00015,binance-BTCUSDT,BTC,1,1735634057242" }
	 * 源始数据：{ "header": { "msgId": "depth" }, "body": { "symbol": "BTC", "accountGroupId": "1", "asks": "[{\"amount\":0.01153000,\"price\":95044.75500000},{\"amount\":0.00012000,\"price\":95044.76500000},{\"amount\":0.00023000,\"price\":95044.82500000},{\"amount\":0.00018000,\"price\":95044.96500000},{\"amount\":0.00732000,\"price\":95046.71500000},{\"amount\":0.00023000,\"price\":95046.93500000},{\"amount\":0.00018000,\"price\":95046.95500000},{\"amount\":0.00023000,\"price\":95047.04500000},{\"amount\":0.00062000,\"price\":95047.93500000},{\"amount\":0.00018000,\"price\":95048.14500000},{\"amount\":0.00018000,\"price\":95048.15500000},{\"amount\":0.00048000,\"price\":95048.16500000},{\"amount\":0.06748000,\"price\":95048.17500000},{\"amount\":0.00567000,\"price\":95048.32500000},{\"amount\":0.00030000,\"price\":95048.38500000},{\"amount\":0.00040000,\"price\":95048.59500000},{\"amount\":0.00072000,\"price\":95048.88500000},{\"amount\":0.00011000,\"price\":95049.61500000},{\"amount\":0.00097000,\"price\":95049.63500000},{\"amount\":0.00047000,\"price\":95050.35500000}]", "bids": "[{\"amount\":4.47765000,\"price\":95042.03000000},{\"amount\":0.92662000,\"price\":95041.93000000},{\"amount\":0.00220000,\"price\":95041.91000000},{\"amount\":0.69619000,\"price\":95041.90000000},{\"amount\":0.26144000,\"price\":95040.00000000},{\"amount\":0.54786000,\"price\":95039.99000000},{\"amount\":0.07800000,\"price\":95039.82000000},{\"amount\":0.27310000,\"price\":95039.75000000},{\"amount\":0.04210000,\"price\":95039.20000000},{\"amount\":0.04210000,\"price\":95039.00000000},{\"amount\":0.12102000,\"price\":95038.81000000},{\"amount\":0.00020000,\"price\":95037.99000000},{\"amount\":0.14124000,\"price\":95037.26000000},{\"amount\":0.77361000,\"price\":95037.07000000},{\"amount\":0.00006000,\"price\":95036.38000000},{\"amount\":0.03874000,\"price\":95036.16000000},{\"amount\":0.05060000,\"price\":95036.00000000},{\"amount\":0.04210000,\"price\":95035.50000000},{\"amount\":0.15778000,\"price\":95035.29000000},{\"amount\":0.00941000,\"price\":95035.28000000}]", "dataSource": "binance-BTCUSDT", "ts": 1735782006442 } }
	 * @param symbolDepthDTO
	 * @return
	 */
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
		if (symbolDepthDTO.getSymbol() == null && symbolDepthDTO.getAccountGroupId() == null && symbolDepthDTO.getDatasource() != null)
			topicBodyStr.append(symbolDepthDTO.getDatasource()); else topicBodyStr.append("0");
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
