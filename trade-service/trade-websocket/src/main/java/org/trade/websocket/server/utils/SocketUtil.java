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

import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import io.netty.util.AttributeKey;
import java.util.stream.Collectors;

import static org.trade.websocket.constant.AppConst.MESSAGE_ID_FORBID_MORE_CLIENT_CONNECTION;

@Slf4j
public class SocketUtil {

	// 保存在本地连接属性，不进入会话 DTO、日志或持久化。
	private static final AttributeKey<String> ACCOUNT_AUTH = AttributeKey.valueOf(SocketUtil.class, "accountAuth");
	private static final AttributeKey<Session> PENDING_SESSION = AttributeKey.valueOf(SocketUtil.class, "pendingHandshake");

	public static String accountAuthorization(Channel channel) {
		return channel.attr(ACCOUNT_AUTH).get();
	}

	/**
	 * session 管理
	 */
	private static final SessionManager sessionManager = SessionManager.getInstance();
	private static final org.trade.websocket.server.session.SharedTopicSubscriptions personalTopics =
		new org.trade.websocket.server.session.SharedTopicSubscriptions(MqttUtil::addListenTopic, MqttUtil::removeListenTopic);

	/**
	 * 订阅管理
	 */
	private static final SubscribeManager subscribeManager = SubscribeManager.getInstance();

	/**
	 * 转换cookie参数
	 *
	 * @param cookies
	 * @param paramMap
	 */
	public static void translateParamsByCookie(String cookies, Map<String, String> paramMap) {
		if (cookies != null) {
			for (String cookie : cookies.split(";")) addParameter(cookie.trim(), paramMap);
		}
	}

	/**
	 * 转换uri参数
	 *
	 * @param uri
	 * @param paramMap
	 */
	public static void translateParamsByUri(String uri, Map<String, String> paramMap) {
		if (uri == null) return;
		int query = uri.indexOf('?');
		if (query < 0) return;
		for (String field : uri.substring(query + 1).split("&")) addParameter(field, paramMap);
	}

	private static void addParameter(String field, Map<String, String> parameters) {
		int separator = field.indexOf('=');
		if (separator > 0 && separator < field.length() - 1) {
			parameters.put(field.substring(0, separator), field.substring(separator + 1));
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
		Session session = channel.attr(PENDING_SESSION).getAndSet(null);
		if (session == null || !channel.isActive()) return;
		String tenantId = session.getTenantId();
		String userId = session.getUserId();
		boolean singleDevice = session.isAuthenticated() && SystemUtil.isForbidMoreClientConnection(tenantId);
		List<Session> previous = sessionManager.registerConnection(session, singleDevice);
		if (!session.isAuthenticated()) return;
		for (Session old : previous) {
			var header = new SocketHeader(Func.toStr(System.currentTimeMillis()), MESSAGE_ID_FORBID_MORE_CLIENT_CONNECTION, tenantId, userId);
			sendTextMessage(old.getChannel(), JsonUtil.toJson(new SocketData(header, null)))
				.addListener(io.netty.channel.ChannelFutureListener.CLOSE);
		}

		personalTopics.acquire(Func.toStr(session.getAttribute(SessionKey.InboundTopic_P2P)), session.getId());
		// 查询会话数量
		List<Session> sessionList = sessionManager.findByTenantUserId(tenantId, userId);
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
		Session session = sessionManager.removeBySessionId(sessionId);
		if (Func.isEmpty(session)) {
			return;
		}
		// 断开连接，移除所有订阅
		subscribeManager.removeAllTopicBySession(session.getId());

		// 按完整主题和会话计数，多个标签页或同账号连接不会重复订阅、提前取消。
		String inboundTopicP2P = Func.toStr(session.getAttribute(SessionKey.InboundTopic_P2P));
		try {
			personalTopics.release(inboundTopicP2P, session.getId());
		} catch (RuntimeException failure) {
			log.warn("释放会话订阅失败 session={}", sessionId, failure);
		}

		// 关闭远程长连接
		if (Func.isNotEmpty(session.getChannel())) {
			session.getChannel().close();
		}

		if (!session.isAuthenticated()) return;

		// 查询会话数量
		List<Session> sessionList = sessionManager.findByTenantUserId(session.getTenantId(), session.getUserId());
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
		boolean guest = token != null && "visitor".equals(token.trim());
		BladeUser user;
		SystemUtil.Login login = null;
		if (guest) {
			user = new BladeUser();
			user.setTenantId("000000");
			user.setUserId(123456789L);
		} else {
			login = SystemUtil.userLoginAuth(token);
			user = login == null ? null : login.user();
		}

		if (Func.isEmpty(user)) { // 鉴权失败
			log.warn("WS Server， 客户端[{}]，终端鉴权，鉴权失败，未获取到有效用户！", sessionId);
			return null;
		}
		String userId = Func.toStr(user.getUserId());
		String tenantId = user.getTenantId();

		Session session = Session.buildSession(channel);
		// 设置 session 属性
		session.setTenantId(user.getTenantId());
		session.setUserId(userId);
		session.setAuthenticated(!guest);
		session.setRoleIds(user.getRoleId());
		session.setRoleNames(user.getRoleName());
		session.setDeptIds(user.getDeptId());
		session.setPostIds(user.getPostId());
		if (login != null) {
			channel.attr(ACCOUNT_AUTH).set("bearer " + token);
			var expiry = channel.eventLoop().schedule(() -> { channel.close(); },
				login.expiresAtMillis() - System.currentTimeMillis(), TimeUnit.MILLISECONDS);
			channel.closeFuture().addListener(closed -> {
				channel.attr(ACCOUNT_AUTH).set(null);
				expiry.cancel(false);
			});
		}
		session.setAttribute(SessionKey.UserName, user.getUserName());
		// 个人p2p频道，以{租户_userid}组合主题
		if (!guest) {
			session.setAttribute(SessionKey.InboundTopic_P2P, MqttUtil.getRealTopic(TopicServiceConst.TOPIC_P2P, tenantId + "_" + userId));
		}

		channel.attr(PENDING_SESSION).set(session);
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
		log.debug("WS Server，消息发送，接收人[{}-{}]", tenantId, userId);
		// 查询用户session
		List<Session> sessionList = sessionManager.findByTenantUserId(tenantId, userId);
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
		if (sessionIds == null || sessionIds.isEmpty()) return true;
		String json = JsonUtil.toJson(data);
		sessionIds.forEach(sessionId -> {
			Session session = sessionManager.findBySessionId(sessionId);
			if (session != null && session.getChannel().isActive()) {
				sendTextMessage(session.getChannel(), json);
			}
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
