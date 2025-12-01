package org.trade.websocket.server.session;

import lombok.extern.slf4j.Slf4j;
import org.springblade.core.tool.utils.Func;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * @Description 订阅管理器
 * @Author zhaoxz
 * @Date 2021/12/20
 */
@Slf4j
public class SubscribeManager {

	private static volatile SubscribeManager instance = null;
	/**
	 * 租户频道 和 SessionId列表 的对应关系
	 * key规则：{租户}_{topic}
	 * value: list(sessionID列表）
	 */
	private Map<String, List<String>> topicMap;
	/**
	 * 用户sessionId和 订阅 频道列表 的对应关系
	 * key规则：sessionId
	 * value: list（topic列表）
	 */
	private Map<String, List<String>> sessionIdMap;

	/**
	 * 获取实例
	 *
	 * @return
	 */
	public static SubscribeManager getInstance() {
		if (instance == null) {
			synchronized (SubscribeManager.class) {
				if (instance == null) {
					instance = new SubscribeManager();
				}
			}
		}
		return instance;
	}

	/**
	 * 构造函数
	 */
	public SubscribeManager() {
		this.topicMap = new ConcurrentHashMap<>();
		this.sessionIdMap = new ConcurrentHashMap<>();
	}

	/**
	 * 获取该订阅下，session列表
	 *
	 * @param topic
	 * @return
	 */
	public List<String> findAllSessionIdByTopic(String topic) {
		return topicMap.get(topic);
	}

	/**
	 * 获取所有的订阅
	 *
	 * @param session
	 * @return
	 */
	public List<String> findAllTopicBySession(Session session) {
		return sessionIdMap.get(session.getId());
	}

	/**
	 * 保存主题
	 *
	 * @param topics
	 * @param session
	 */
	public synchronized void put(String topics, Session session) {
		// 处理用户map
		List<String> currentTopicList = sessionIdMap.get(session.getId());
		// 当前连接下无订阅信息，创建数组
		if (Func.isEmpty(currentTopicList)) {
			currentTopicList = new ArrayList<>();
			sessionIdMap.put(session.getId(), currentTopicList);
		}
		List<String> topicList = Func.toStrList(topics);
		for (int i = 0; i < topicList.size(); i++) {
			// 判断当前对应的list中是否包括当前topic
			String topic = topicList.get(i);
			if (!currentTopicList.contains(topic)) {
				currentTopicList.add(topic);
			}
			// 获取当前topic中对应的session列表
			List<String> sessionIdList = topicMap.get(topic);
			if (Func.isEmpty(sessionIdList)) {
				sessionIdList = new ArrayList<>();
				topicMap.put(topic, sessionIdList);
			}
			// 判断当前对应的list中是否包括当前sessionId
			if (!sessionIdList.contains(session.getId())) {
				sessionIdList.add(session.getId());
			}
		}
	}

	/**
	 * 移除主题
	 *
	 * @param topics  主题，多个逗号分隔
	 * @param session
	 */
	public synchronized void removeTopic(String topics, Session session) {
		Func.toStrList(topics).forEach(topic -> {
			// 获取当前topic对应的sessionId列表
			List<String> sessionIdList = topicMap.get(topic);
			if (Func.isEmpty(sessionIdList)) {
				return;
			}
			// 包括当前的sessionId则进行移除
			if (sessionIdList.contains(session.getId())) {
				sessionIdList.remove(session.getId());
				// 移除后list为空，则移除对应的key
				if (Func.isEmpty(sessionIdList)) {
					topicMap.remove(topic);
				}
			}

			// 处理sessionIdMap,根据sessionID 取消组内订阅
			List<String> topicList = sessionIdMap.get(session.getId());
			if (Func.isEmpty(topicList)) {
				return;
			}
			topicList.remove(topic);
			if (Func.isEmpty(topicList)) {
				sessionIdMap.remove(session.getId());
			}
		});
	}

	/**
	 * 取消session的所有订阅
	 *
	 * @param sessionId
	 */
	public synchronized void removeAllTopicBySession(String sessionId) {
		if (Func.isEmpty(sessionId)) {
			return;
		}
		// 根据sessionID 取消组内订阅
		List<String> topicList = sessionIdMap.remove(sessionId);
		if (Func.isEmpty(topicList)) {
			return;
		}
		// 遍历主题，从主题中移除当前sessionId
		topicList.forEach(tenantTopic -> {
			// 获取当前主题的sessionId列表
			List<String> sessionIdList = topicMap.get(tenantTopic);
			if (Func.isEmpty(sessionIdList)) {
				return;
			}
			if (sessionIdList.contains(sessionId)) {
				sessionIdList.remove(sessionId);
				if (Func.isEmpty(sessionIdList)) {
					topicMap.remove(tenantTopic);
				}
			}
		});
	}

	/**
	 * 获取sessionId列表
	 *
	 * @return
	 */
	public List<String> toSessionIdList() {
		return sessionIdMap.entrySet().stream().map(e -> e.getKey()).collect(Collectors.toList());
	}

}
