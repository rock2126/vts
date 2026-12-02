package org.trade.websocket.server.session;

import org.springblade.core.tool.utils.Func;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/** 订阅变更在同一把锁下更新两个索引；行情推送直接读取不可变的接收者快照。 */
public class SubscribeManager {

	private static final SubscribeManager INSTANCE = new SubscribeManager();
	private final Map<String, List<String>> sessionsByTopic = new ConcurrentHashMap<>();
	private final Map<String, Set<String>> topicsBySession = new HashMap<>();

	public static SubscribeManager getInstance() {
		return INSTANCE;
	}

	public List<String> findAllSessionIdByTopic(String topic) {
		return sessionsByTopic.get(topic);
	}

	public synchronized List<String> findAllTopicBySession(Session session) {
		Set<String> topics = topicsBySession.get(session.getId());
		return topics == null ? null : List.copyOf(topics);
	}

	public synchronized void put(String topics, Session session) {
		String id = session.getId();
		for (String topic : Func.toStrList(topics)) {
			if (topicsBySession.computeIfAbsent(id, ignored -> new LinkedHashSet<>()).add(topic)) {
				List<String> recipients = new ArrayList<>(sessionsByTopic.getOrDefault(topic, List.of()));
				recipients.add(id);
				sessionsByTopic.put(topic, List.copyOf(recipients));
			}
		}
	}

	public synchronized void removeTopic(String topics, Session session) {
		String id = session.getId();
		Set<String> subscribed = topicsBySession.get(id);
		if (subscribed == null) return;
		for (String topic : Func.toStrList(topics)) {
			if (subscribed.remove(topic)) removeRecipient(topic, id);
		}
		if (subscribed.isEmpty()) topicsBySession.remove(id);
	}

	public synchronized void removeAllTopicBySession(String sessionId) {
		Set<String> topics = topicsBySession.remove(sessionId);
		if (topics != null) topics.forEach(topic -> removeRecipient(topic, sessionId));
	}

	private void removeRecipient(String topic, String id) {
		sessionsByTopic.computeIfPresent(topic, (key, recipients) ->
			recipients.size() == 1 ? null : recipients.stream().filter(other -> !id.equals(other)).toList());
	}

	public synchronized List<String> toSessionIdList() {
		return new ArrayList<>(topicsBySession.keySet());
	}
}
