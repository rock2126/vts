package org.trade.websocket.websocketservice;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.dto.SymbolDepthDTO;
import org.springblade.common.dto.SymbolPriceDTO;
import org.springblade.core.redis.cache.BladeRedis;
import org.springblade.core.tool.utils.Func;
import org.springframework.beans.factory.annotation.Autowired;
import org.springblade.common.constant.RedisKey;
import org.trade.websocket.bo.ServerRespVO;
import org.trade.websocket.bo.SocketData;
import org.trade.websocket.bo.SocketHeader;
import org.trade.websocket.constant.SocketServiceConst;
import org.trade.websocket.dto.SubscribeBody;
import org.trade.websocket.server.service.ISocketService;
import org.trade.websocket.server.session.Session;
import org.trade.websocket.server.session.SessionManager;
import org.trade.websocket.server.session.SubscribeManager;
import org.trade.websocket.server.utils.SocketUtil;
import org.springframework.stereotype.Component;
import org.trade.websocket.server.utils.TopicUtil;
import org.trade.websocket.topicservice.DepthService;
import org.trade.websocket.topicservice.SymbolService;

/**
 * 频道订阅 消息
 * body格式如下:
 * {
 *      topic: '000000/sss', 订阅主题，多个逗号分隔
 *      cancel: false,  // true取消订阅
 * }
 */
@Slf4j
@Component(SocketServiceConst.WEBSOCKET_SERVICE_SUBSCRIBE)
public class SubscribeService implements ISocketService {

	@Autowired
	private BladeRedis bladeRedis;

	private SessionManager sessionManager = SessionManager.getInstance();
	private SubscribeManager subscribeManager = SubscribeManager.getInstance();

	/**
	 * 业务处理
	 *
	 * @param direction 消息类型
	 * @param data      数据内容
	 * @return
	 * @throws Exception
	 */
	@Override
	public boolean handle(String direction, SocketData data) {
		SocketHeader header = data.getHeader();

		// 转换消息体对象
		SubscribeBody subscribeBody = JSONObject.parseObject(JSON.toJSONString(data.getBody()), SubscribeBody.class);

		// 校验topic合法性， 空值
		if (Func.isEmpty(subscribeBody.getTopic())) {
			// 回复客户端消息，租户错误
			log.warn("WS Server，频道订阅[{}]，租户[{}]，用户[{}]，流水号[{}]，订阅内容为空，返回码[{}]", header.getMsgId(), header.getTenantId(), header.getUserId(), header.getFlowId(), ServerRespVO.msg_error);
			SocketUtil.sendMessage(data.getChannel(), new ServerRespVO(header.getMsgId(), header.getFlowId(), ServerRespVO.msg_error));
			return true;
		}

		boolean isValid = Func.toStrList(subscribeBody.getTopic()).stream().anyMatch(topic -> {
			String[] topicArray = Func.split(topic, "/");
			// 检查是否属于同一个租户（前面已经检查消息头租户和会话本身的一致性，此处直接从消息头获取）
			if (topicArray.length < 2 || Func.isEmpty(header.getTenantId()) || !header.getTenantId().equals(topicArray[1])) {
				// 主题租户是否与用户租户不匹配
				return true;
			}
			return false;
		});
		// 存在非法订阅信息
		if (isValid) {
			log.error("WS Server，频道订阅[{}]，租户[{}]，用户[{}]，流水号[{}]，订阅内容非法，返回码[{}]", header.getMsgId(), header.getTenantId(), header.getUserId(), header.getFlowId(), ServerRespVO.subscribe_tenant_error);
			SocketUtil.sendMessage(data.getChannel(), new ServerRespVO(header.getMsgId(), header.getFlowId(), ServerRespVO.subscribe_tenant_error));
			return true;
		}

		// TODO 验证dataSource和symbol是否存在

		// 获取到session 会话信息
		Session session = sessionManager.findBySessionId(Session.buildId(data.getChannel()));
		if (subscribeBody.isCancel()) { // 取消订阅
			subscribeManager.removeTopic(subscribeBody.getTopic(), session);
		} else { // 订阅
			subscribeManager.put(subscribeBody.getTopic(), session);
		}

		// 回复客户端消息
		SocketUtil.sendMessage(data.getChannel(), new ServerRespVO(header.getMsgId(), header.getFlowId(), ServerRespVO.success));

		// 返回最后一次的信息
		String[] subscribeSplit = subscribeBody.getTopic().split(",");
		for (String subscribeTopic : subscribeSplit) {
			returnLastInfo(data, subscribeTopic, header);
		}

		return true;
	}

	/**
	 * 订阅行情或深度，返回最后信息
	 * @param data
	 * @param topic
	 * @param header
	 */
	private void returnLastInfo(SocketData data, String topic, SocketHeader header) {
		try {
			// TODO
			String[] topicSplit = topic.split("/");
			if(topicSplit.length == 5) {
				String type = topicSplit[2];
				String three = topicSplit[3];
				String four = topicSplit[4];
				if (type.equals("symbol")) {
					// 如果是订阅行情，返回最后一口报价
					String priceInfo = (String) bladeRedis.getHashOps().get(RedisKey.MARKET_SPREAD_PRICE, three + "-" + four);
					if (priceInfo != null) {
						String priceInfoStr = SymbolService.zipTopicBody(JSON.parseObject(priceInfo, SymbolPriceDTO.class));
						JSONObject lastPrice = TopicUtil.marketSocket("symbol", priceInfoStr);
						SocketUtil.sendMessage(data.getChannel(), lastPrice);
					}
				} else if (type.equals("depth")) {
					// 如果是订阅深度，返回最后深度薄
					String depthInfo = (String) bladeRedis.getHashOps().get(RedisKey.MARKET_SPREAD_DEPTH, three + "-" + four);
					if (depthInfo != null) {
						String depthInfoStr = DepthService.zipTopicBody(JSON.parseObject(depthInfo, SymbolDepthDTO.class));
						JSONObject lastDepth = TopicUtil.marketSocket("depth", depthInfoStr);
						SocketUtil.sendMessage(data.getChannel(), lastDepth);
					}
				}
			}
		} catch (Exception e) {
			log.error("订阅行情或深度返回异常 Exception: ", e);
		}
	}
}
