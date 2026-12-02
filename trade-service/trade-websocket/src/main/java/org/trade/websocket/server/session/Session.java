package org.trade.websocket.server.session;

import io.netty.channel.Channel;
import lombok.Data;
import org.springblade.core.tool.constant.RoleConstant;
import java.util.Arrays;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * websocket session 对象
 */
@Data
public class Session {

	/**
	 * sessionID
	 */
	private String id;

	/**
	 * 租户ID
	 */
	private String tenantId;
	/**
	 * 终端手机号
	 */
	private String userId;
	private String roleIds;
	private String roleNames;

	public boolean hasRole(String role) {
		return isAuthenticated && roleNames != null && Arrays.asList(roleNames.split(",")).contains(role);
	}

	public boolean canMonitorTenant() {
		return hasRole(RoleConstant.ADMINISTRATOR) || hasRole(RoleConstant.ADMIN);
	}

	private String deptIds;
	private String postIds;

	/**
	 * 是否需要鉴权
	 */
	private boolean isAuthenticated = false;

	/**
	 * 终端连接（方便反向通知）
	 */
	private Channel channel = null;

	/**
	 * 订阅频道列表
	 */
	private List<String> subscribeList = null;

	/**
	 * 最后活动时间
	 */
	private volatile long lastCommunicateTimeStamp;

	/**
	 * 业务属性
	 */
	private final Map<Object, Object> attributes;

	public Session() {
		attributes = new TreeMap<>();
	}

	/**
	 * 构建sessionID
	 *
	 * @param channel
	 * @return
	 */
	public static String buildId(Channel channel) {
		return channel.id().asLongText();
	}

	/**
	 * 构建session
	 *
	 * @param channel
	 * @return
	 */
	public static Session buildSession(Channel channel) {
		return buildSession(channel, null);
	}

	/**
	 * 构建session
	 *
	 * @param channel
	 * @param userId
	 * @return
	 */
	public static Session buildSession(Channel channel, String userId) {
		Session session = new Session();
		// 连接通道，便于后续回复
		session.setChannel(channel);
		session.setId(buildId(channel));
		session.setUserId(userId);
		// 最后活跃时间
		session.setLastCommunicateTimeStamp(System.currentTimeMillis());
		return session;
	}

	public Collection<Object> getAttributeNames() {
		return this.attributes.keySet();
	}

	public Map<Object, Object> getAttributes() {
		return this.attributes;
	}

	public Object getAttribute(Object name) {
		return this.attributes.get(name);
	}

	public void setAttribute(Object name, Object value) {
		this.attributes.put(name, value);
	}

	public Object removeAttribute(Object name) {
		return this.attributes.remove(name);
	}

}
