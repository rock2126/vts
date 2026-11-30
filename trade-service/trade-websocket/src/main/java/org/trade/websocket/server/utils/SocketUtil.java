package org.trade.websocket.server.utils;

import com.alibaba.fastjson.JSONObject;
import io.netty.channel.Channel;
import io.netty.handler.codec.http.websocketx.TextWebSocketFrame;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.plugin.mqtt.util.MqttUtil;
import org.springblade.core.plugin.mqtt.vo.TopicHeader;
import org.springblade.core.secure.BladeUser;
import org.springblade.core.tool.jackson.JsonUtil;
import org.springblade.core.tool.utils.Func;
import org.trade.websocket.bo.SocketData;
import org.trade.websocket.bo.SocketHeader;
import org.trade.websocket.constant.TopicServiceConst;
import org.trade.websocket.enmus.SessionKey;
import org.trade.websocket.enmus.SystemEventCallback;
import org.trade.websocket.server.session.Session;
import org.trade.websocket.server.session.SessionManager;
import org.trade.websocket.server.session.SubscribeManager;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.trade.websocket.constant.AppConst.MESSAGE_ID_FORBID_MORE_CLIENT_CONNECTION;

@Slf4j
public class SocketUtil {

	/**
	 * session 管理
	 */
	private static SessionManager sessionManager = SessionManager.getInstance();

	/**
	 * 订阅管理
	 */
	private static SubscribeManager subscribeManager = SubscribeManager.getInstance();

	/**
	 * 转换cookie参数
	 *
	 * @param cookies
	 * @param paramMap
	 */
	public static void translateParamsByCookie(String cookies, Map<String, String> paramMap) {
		if (Func.isNotEmpty(cookies)) {
			String[] cookieArray = cookies.split(";");
			if (null != cookieArray && cookieArray.length > 1) {
				Arrays.stream(cookieArray).forEach(item -> {
					int equalsIndex = item.indexOf("=");
					// 空value不记录，等号下标+1与本段长度一致，则说明value为空
					if (equalsIndex + 1 == item.length()) {
						return;
					}
					paramMap.put(item.substring(0, equalsIndex), item.substring(equalsIndex + 1));
				});
			}
		}
	}

	/**
	 * 转换uri参数
	 *
	 * @param uri
	 * @param paramMap
	 */
	public static void translateParamsByUri(String uri, Map<String, String> paramMap) {
		if (Func.isNotEmpty(uri) && uri.contains("/") && uri.contains("?")) {
			String[] uriArray = uri.split("\\?");
			if (null != uriArray && uriArray.length > 1) {
				String[] paramsArray = uriArray[1].split("&");
				Arrays.stream(paramsArray).forEach(item -> {
					int equalsIndex = item.indexOf("=");
					// 空value不记录，等号下标+1与本段长度一致，则说明value为空
					if (equalsIndex + 1 == item.length()) {
						return;
					}
					paramMap.put(item.substring(0, equalsIndex), item.substring(equalsIndex + 1));
				});
			}
		}
	}

	/**
	 * 转校websocket消息头至 topic(mq)公共消息头（websocket>mqtt）
	 *
	 * @param msgId        mqtt的消息ID
	 * @param socketHeader socket消息头
	 * @return topic(mq)消息头
	 */
	public static TopicHeader escapeTopicHeader(String msgId, SocketHeader socketHeader) {
		// 设置消息头
		TopicHeader header = JSONObject.parseObject(Func.toJson(socketHeader), TopicHeader.class);
		// 消息ID
		if (Func.isNotEmpty(msgId)) {
			header.setMsgId(msgId);
		}
		return header;
	}

	/**
	 * 客户端连接
	 *
	 * @param channel
	 */
	public static void clientConnection(Channel channel) {
		// 已经经过鉴权，此处不可能为空
		Session session = sessionManager.findBySessionId(Session.buildId(channel));
		if (Func.isEmpty(session) || Func.isAnyBlank(session.getUserId(), session.getTenantId())) {
			log.debug("WS Server，客户端[{}]，无效连接，未鉴权或鉴权失败！", Session.buildId(channel));
			return;
		}

		String tenantId = session.getTenantId();
		String userId = session.getUserId();

		MqttUtil.addListenTopic(Func.toStr(session.getAttribute(SessionKey.InboundTopic_P2P)));
		// 查询会话数量
		List<Session> sessionList = sessionManager.findByTenantUserId(userId);
		int sessionNum = Func.isEmpty(sessionList) ? 0 : sessionList.size();
		log.debug("WS Server， 客户端[{}]连接，用户[{}-{}]连接成功，当前连接数量[{}]", session.getId(), tenantId, userId, sessionNum);
		// 更新用户会话连接信息
		SystemUtil.updateClientInfo(session, sessionNum);

		// 用户上线回调，消息体：{租户ID}|{用户ID}|{连接数量}
		TopicUtil.sendSystemEventCallback(tenantId, SystemEventCallback.USER_ONLINE,
				String.format("%s|%s|%s", tenantId, userId, sessionNum));
	}

	/**
	 * 客户端断开连接
	 *
	 * @param sessionId
	 */
	public static void clientDisConnection(String sessionId) {
		Session session = sessionManager.findBySessionId(sessionId);
		if (Func.isEmpty(session)) {
			return;
		}
		// 断开连接，移除所有订阅
		subscribeManager.removeAllTopicBySession(session.getId());

		// 移除MQ监听 判断用户是否还有连接存在 和 主题对比
		String inboundTopicP2P = Func.toStr(session.getAttribute(SessionKey.InboundTopic_P2P));
		if (Func.isNotEmpty(inboundTopicP2P)) {
			List<Session> sessionList = sessionManager.findByTenantUserId(session.getUserId());
			// 移除个人的MQTT频道监听，如果此人存在多个会话连接，则不能移除
			if (Func.isNotEmpty(sessionList) && sessionList.size() == 1) {
				log.debug("WS Server， 客户端[{}]，用户[{}-{}]离线，移除MQTT主题[{}]监听",
						session.getId(), session.getTenantId(), session.getUserId(), inboundTopicP2P);
				MqttUtil.removeListenTopic(inboundTopicP2P);
			}
		}

		// 关闭远程长连接
		if (Func.isNotEmpty(session.getChannel())) {
			session.getChannel().close();
		}
		sessionManager.removeBySessionId(sessionId);

		// 查询会话数量
		List<Session> sessionList = sessionManager.findByTenantUserId(session.getUserId());
		int sessionNum = Func.isEmpty(sessionList) ? 0 : sessionList.size();
		log.debug("WS Server， 客户端[{}]，用户[{}-{}]离线，当前连接数量[{}]", session.getId(), session.getUserId(), session.getTenantId(), sessionNum);

		SystemUtil.updateClientInfo(session, sessionNum);

		// 用户离线回调，消息体：{租户ID}|{用户ID}|{连接数量}
		TopicUtil.sendSystemEventCallback(session.getTenantId(), SystemEventCallback.USER_OFFLINE,
				String.format("%s|%s|%s", session.getTenantId(), session.getUserId(), sessionNum));
	}

	/**
	 * 登录鉴权
	 *
	 * @param channel
	 * @param token
	 * @return
	 */
	public static BladeUser loginAuth(Channel channel, String token) {
		String sessionId = Session.buildId(channel);

		// 设置游客
		BladeUser user = null;
		if (token!=null && token.trim().equals("visitor")) {
			user = new BladeUser();
			user.setTenantId("000000");
			user.setUserId(123456789L);
		} else
			user = SystemUtil.userLoginAuth(token);

		if (Func.isEmpty(user)) { // 鉴权失败
			log.warn("WS Server， 客户端[{}]，终端鉴权，鉴权失败，未获取到有效用户！", sessionId);
			return null;
		}
		String userId = Func.toStr(user.getUserId());
		String tenantId = user.getTenantId();

		// 判断当前用户是否存在连接，是否允许同用户多终端连接，不允许时则断开老连接
		if (SystemUtil.isForbidMoreClientConnection(user.getTenantId())) {
			List<Session> currentUserSession = sessionManager.findByTenantUserId(userId);
			if (Func.isNotEmpty(currentUserSession)) {
				// 发送多终端连接禁止消息，断开老连接
				currentUserSession.forEach(session -> {
					sendMessage(session.getChannel(), new SocketData(
							new SocketHeader(Func.toStr(System.currentTimeMillis()), MESSAGE_ID_FORBID_MORE_CLIENT_CONNECTION, tenantId, userId)
							, null));
					clientDisConnection(session.getId());
				});
			}
		}


		Session session = sessionManager.findBySessionId(Session.buildId(channel));
		if (Func.isEmpty(session)) {
			session = Session.buildSession(channel);
		}

		// 设置 session 属性
		session.setTenantId(user.getTenantId());
		session.setUserId(userId);
		session.setAuthenticated(true);
		session.setAttribute(SessionKey.UserName, user.getUserName());
		// 个人p2p频道，以{租户_userid}组合主题
		session.setAttribute(SessionKey.InboundTopic_P2P, MqttUtil.getRealTopic(TopicServiceConst.TOPIC_P2P, String.format("%s_%s", user.getTenantId(), userId)));

		sessionManager.put(session.getId(), session);
		log.info("WS Server， 客户端[{}]，终端鉴权，鉴权成功，当前用户[{}-{}]", sessionId, user.getTenantId(), userId);
		return user;
	}

	/**
	 * 发送单个消息，同时刷新 session 心跳时间戳，防止服务端主动推送时被心跳检测误判为超时下线
	 *
	 * @param channel
	 * @param data
	 */
	public static void sendMessage(Channel channel, Object data) {
		if (log.isDebugEnabled()) {
			log.debug("WS Server，客户端[{}]，消息发送，消息内容[{}]", Session.buildId(channel), Func.toJson(data));
		}
		sendTextMessage(channel, JsonUtil.toJson(data));
	}

	/** Reuse one serialized frame across subscribers. */
	public static io.netty.channel.ChannelFuture sendTextMessage(Channel channel, String json) {
		io.netty.channel.ChannelFuture sent = channel.writeAndFlush(new TextWebSocketFrame(json));
		// 服务端推送数据视为有效通信，刷新心跳时间戳避免被误判超时
		Session session = sessionManager.findBySessionId(Session.buildId(channel));
		if (session != null) {
			session.setLastCommunicateTimeStamp(System.currentTimeMillis());
		}
		return sent;
	}

	/**
	 * 发送指定用户消息，用户存在多个连接时，则全部收到消息
	 *
	 * @param tenantId
	 * @param userId
	 */
	public static boolean sendMessageToUser(String tenantId, String userId, Object data) {
		log.debug("WS Server，消息发送，接收人[{}-{}]，消息内容[{}]", tenantId, userId, Func.toJson(data));
		// 查询用户session
		List<Session> sessionList = sessionManager.findByTenantUserId(userId);
		if (Func.isEmpty(sessionList)) {
			return false;
		}
		sessionList.forEach(session -> {
			sendMessage(session.getChannel(), data);
		});
		return true;
	}

	/**
	 * 发送消息至指定租户的所有人
	 *
	 * @param tenantId
	 * @param data
	 * @return
	 */
	public static boolean sendMessageToTenant(String tenantId, Object data) {
		List<Session> list = sessionManager.toList();
		list.stream().forEach(session -> {
			// 未鉴权 或者  非同一个租户的 不进行发送
			if (!session.isAuthenticated() || !tenantId.equals(session.getTenantId())) {
				return;
			}
			sendMessage(session.getChannel(), data);
		});
		return true;
	}

	/**
	 * 指定主题发送
	 *
	 * @param tenantId
	 * @param topic
	 * @param data
	 * @return
	 */
	public static boolean sendMessageToTopic(String tenantId, String topic, Object data) {
		List<String> sessionIds = subscribeManager.findAllSessionIdByTopic(topic);
		if (Func.isEmpty(sessionIds)) {
			return true;
		}
		return sendMessageBySessionId(sessionIds, data);
	}

	/**
	 * 指定 session 发送用户消息
	 *
	 * @param sessionIds
	 * @param data
	 * @return
	 */
	public static boolean sendMessageBySessionId(List<String> sessionIds, Object data) {
		sessionIds.stream().forEach(sessionId -> {
			Session session = sessionManager.findBySessionId(sessionId);
			log.debug("发送消息至用户[{}]，租户[{}]，data={}", session.getUserId(), session.getTenantId(), data);
			sendMessage(session.getChannel(), data);
		});
		return true;
	}

	/**
	 * 获取连接Session
	 *
	 * @param channel
	 * @return
	 */
	public static Session getTenantIdByChannel(Channel channel) {
		Session session = sessionManager.findBySessionId(Session.buildId(channel));
		if (Func.isEmpty(session)) {
			return null;
		}
		return session;
	}

	/**
	 * 获取当前租户的会话列表
	 *
	 * @param tenantId
	 * @return
	 */
	public static List<Session> getSessionList(String tenantId) {
		List<Session> sessionList = sessionManager.toList();
		if (Func.isEmpty(sessionList)) {
			return null;
		}
		return sessionList.stream().filter(session -> tenantId.equals(session.getTenantId())).collect(Collectors.toList());
	}

}
