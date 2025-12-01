package org.trade.websocket.server.session;

import lombok.extern.slf4j.Slf4j;
import org.springblade.core.tool.utils.Func;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiConsumer;
import java.util.stream.Collectors;

/**
 * @Description session管理器
 * @Author zhaoxz
 * @Date 2021/12/20
 */
@Slf4j
public class SessionManager {

	private static volatile SessionManager instance = null;
	/**
	 * 生成的sessionID和Session的对应关系
	 */
	private Map<String, Session> sessionIdMap;
	/**
	 * 用户ID和netty生成的sessionID的对应关系
	 * 一对多，同一个用户，在不同设备登录，例如admin在多个浏览器登录，且账号不互踢
	 */
	private Map<String, List<String>> userIdMap;

	/**
	 * 获取实例
	 * @return
	 */
	public static SessionManager getInstance() {
		if (instance == null) {
			synchronized (SessionManager.class) {
				if (instance == null) {
					instance = new SessionManager();
				}
			}
		}
		return instance;
	}

	public SessionManager() {
		this.sessionIdMap = new ConcurrentHashMap<>();
		this.userIdMap = new ConcurrentHashMap<>();
	}

	public boolean containsKey(String sessionId) {
		return sessionIdMap.containsKey(sessionId);
	}

	public boolean containsSession(Session session) {
		return sessionIdMap.containsValue(session);
	}

	/**
	 * 根据sessionId 查找session
	 *
	 * @param sessionId
	 * @return
	 */
	public Session findBySessionId(String sessionId) {
		return sessionIdMap.get(sessionId);
	}

	/**
	 * 根据sessionId列表返回session列表
	 *
	 * @param list
	 * @return
	 */
	public List<Session> findBySessionId(List<String> list) {
		return list.stream().map(sessionId -> sessionIdMap.get(sessionId)).collect(Collectors.toList());
	}

	/**
	 * 根据手机号获取session信息
	 *
	 * @param userId 用户ID
	 * @return
	 */
	public List<Session> findByTenantUserId(String userId) {
		List<String> sessionIdList = this.userIdMap.get(userId);
		if (Func.isEmpty(sessionIdList)) {
			return null;
		}
		return this.findBySessionId(sessionIdList);
	}

	/**
	 * 保存session信息
	 *
	 * @param sessionId
	 * @param session   session对象
	 * @return
	 */
	public synchronized Session put(String sessionId, Session session) {
		// 用户ID不为空，处理用户ID与sessionID的映射
		if (Func.isNotEmpty(session.getUserId())) {
			List<String> sessionIds = this.userIdMap.get(session.getUserId());
			if (Func.isEmpty(sessionIds)) {
				sessionIds = new ArrayList<>();
				sessionIds.add(sessionId);
				this.userIdMap.put(session.getUserId(), sessionIds);
			} else {
				// 不为空，判断是否存在此ID
				if (!sessionIds.contains(sessionId)) {
					sessionIds.add(sessionId);
				}
			}
		}
		sessionIdMap.put(sessionId, session);
		return session;
	}

	/**
	 * 根据sessionId移除session对象
	 *
	 * @param sessionId
	 * @return
	 */
	public synchronized Session removeBySessionId(String sessionId) {
		if (Func.isEmpty(sessionId)) {
			return null;
		}
		Session session = sessionIdMap.remove(sessionId);

		if (Func.isEmpty(session)) {
			return null;
		}
		// 存在用户关系映射，删除映射关系
		if (Func.isNotEmpty(session.getUserId())) {
			List<String> sessionIds = userIdMap.get(session.getUserId());
			// 存在一个用户多个session，按照sessionID移除
			if (Func.isNotEmpty(sessionIds) && sessionIds.contains(sessionId)) {
				sessionIds.remove(sessionId);
				// 移除后剩余数量为0，移除键值对
				if (Func.isEmpty(sessionIds) || sessionIds.size() == 0) {
					userIdMap.remove(session.getUserId());
				}
			}
		}
		return session;
	}

	public Set<String> keySet() {
		return sessionIdMap.keySet();
	}

	public void forEach(BiConsumer<? super String, ? super Session> action) {
		sessionIdMap.forEach(action);
	}

	public Set<Entry<String, Session>> entrySet() {
		return sessionIdMap.entrySet();
	}

	/**
	 * 获取会话列表
	 * @return
	 */
	public List<Session> toList() {
		return this.sessionIdMap.entrySet().stream().map(e -> e.getValue()).collect(Collectors.toList());
	}

}
