package org.trade.websocket.websocketservice;

import java.util.Arrays;
import org.trade.core.feign.IAccountClient;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.dto.SymbolDepthDTO;
import org.springblade.common.dto.SymbolPriceDTO;
import org.springblade.core.redis.cache.BladeRedis;
import org.springblade.core.tool.utils.Func;
import lombok.RequiredArgsConstructor;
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
@RequiredArgsConstructor
@Component(SocketServiceConst.WEBSOCKET_SERVICE_SUBSCRIBE)
public class SubscribeService implements ISocketService {

	private final BladeRedis bladeRedis;
	private final IAccountClient accountClient;

	private final SessionManager sessionManager = SessionManager.getInstance();
	private final SubscribeManager subscribeManager = SubscribeManager.getInstance();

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
		if (subscribeBody == null || Func.isBlank(subscribeBody.getTopic())) {
			// 回复客户端消息，租户错误
			log.warn("WS Server，频道订阅[{}]，租户[{}]，用户[{}]，流水号[{}]，订阅内容为空，返回码[{}]", header.getMsgId(), header.getTenantId(), header.getUserId(), header.getFlowId(), ServerRespVO.msg_error);
			SocketUtil.sendMessage(data.getChannel(), new ServerRespVO(header.getMsgId(), header.getFlowId(), ServerRespVO.msg_error));
			return true;
		}

		Session session = sessionManager.findBySessionId(Session.buildId(data.getChannel()));
		var topics = Func.toStrList(subscribeBody.getTopic());
		if (session == null || topics.isEmpty() || !topics.stream().allMatch(topic -> allowsTopic(session, topic)
			&& (subscribeBody.isCancel() || (canSubscribeAccount(session, topic) && canSubscribeMarket(session, topic))))) {
			log.error("WS Server，频道订阅[{}]，租户[{}]，用户[{}]，流水号[{}]，订阅内容非法，返回码[{}]", header.getMsgId(), header.getTenantId(), header.getUserId(), header.getFlowId(), ServerRespVO.subscribe_tenant_error);
			SocketUtil.sendMessage(data.getChannel(), new ServerRespVO(header.getMsgId(), header.getFlowId(), ServerRespVO.subscribe_tenant_error));
			return true;
		}

		if (!data.getChannel().isActive()) return false;
		if (subscribeBody.isCancel()) { // 取消订阅
			subscribeManager.removeTopic(subscribeBody.getTopic(), session);
		} else { // 订阅
			subscribeManager.put(subscribeBody.getTopic(), session);
		}

		// 回复客户端消息
		SocketUtil.sendMessage(data.getChannel(), new ServerRespVO(header.getMsgId(), header.getFlowId(), ServerRespVO.success));

		// 返回最后一次的信息
		if (subscribeBody.isCancel()) return true;
		for (String subscribeTopic : topics) {
			returnLastInfo(data, subscribeTopic, header);
		}

		return true;
	}

	static boolean allowsTopic(Session session, String topic) {
		String[] parts = topic.split("/", -1);
		if (parts.length < 3 || !parts[0].isEmpty() || !parts[1].equals(session.getTenantId())) return false;
		return switch (parts[2]) {
			case "symbol", "depth" -> parts.length == 5 && !parts[3].isBlank() && !parts[4].isBlank();
			case "public" -> parts.length == 4 && "1".equals(parts[3]);
			case "monitor", "big-screen" -> parts.length == 3 && session.canMonitorTenant();
			case "role" -> hasMembership(session, parts, session.getRoleIds());
			case "dept" -> hasMembership(session, parts, session.getDeptIds());
			case "post" -> hasMembership(session, parts, session.getPostIds());
			case "user", "msg" -> session.isAuthenticated() && parts.length == 4 && parts[3].equals(session.getUserId());
			default -> session.isAuthenticated();
		};
	}

	private static boolean hasMembership(Session session, String[] parts, String assigned) {
		return session.isAuthenticated() && parts.length == 4 && !parts[3].isBlank() && assigned != null
			&& Arrays.asList(assigned.split(",")).contains(parts[3]);
	}

	private boolean canSubscribeMarket(Session session, String topic) {
		String[] parts = topic.split("/", -1);
		if ((!"symbol".equals(parts[2]) && !"depth".equals(parts[2])) || parts.length != 5) return true;
		String symbol = parts[3];
		String accountGroupId = parts[4];
		Object symbolInfo = bladeRedis.get(RedisKey.SYMBOL_INFO + "::" + symbol);
		Object symbolConfig = bladeRedis.getHashOps().get(RedisKey.TRADE_GROUP_SYMBOL_CONF, symbol + "-" + accountGroupId);
		return symbolInfo != null && symbolConfig != null;
	}

	private boolean canSubscribeAccount(Session session, String topic) {
		String[] parts = topic.split("/", -1);
		if (!"trade".equals(parts[2])) return true;
		if (parts.length != 4) return false;
		String authorization = SocketUtil.accountAuthorization(session.getChannel());
		if (authorization == null) return false;
		try {
			long accountId = Long.parseLong(parts[3]);
			if (accountId <= 0) return false;
			var allowed = accountClient.canViewAccount(accountId, authorization);
			return allowed != null && allowed.isSuccess() && Boolean.TRUE.equals(allowed.getData());
		} catch (NumberFormatException invalidId) {
			return false;
		} catch (RuntimeException unavailable) {
			log.warn("交易账户订阅鉴权暂不可用 type={}", unavailable.getClass().getSimpleName());
			return false;
		}
	}

	/**
	 * 订阅行情或深度，返回最后信息
	 * @param data
	 * @param topic
	 * @param header
	 */
	private void returnLastInfo(SocketData data, String topic, SocketHeader header) {
		try {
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
