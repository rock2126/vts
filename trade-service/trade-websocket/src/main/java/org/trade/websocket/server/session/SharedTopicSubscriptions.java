package org.trade.websocket.server.session;

import java.util.*;
import java.util.function.Consumer;

/** 同一通知主题由多个会话共享；首次连接订阅，最后一个会话断开后取消。 */
public final class SharedTopicSubscriptions {
    private final Map<String, Set<String>> sessions = new HashMap<>();
    private final Consumer<String> subscribe;
    private final Consumer<String> unsubscribe;

    public SharedTopicSubscriptions(Consumer<String> subscribe, Consumer<String> unsubscribe) {
        this.subscribe = subscribe; this.unsubscribe = unsubscribe;
    }

    public synchronized void acquire(String topic, String session) {
        if (topic == null || topic.isBlank()) return;
        Set<String> existing = sessions.get(topic);
        if (existing != null && existing.contains(session)) return;
        if (existing == null) {
            subscribe.accept(topic);
            existing = new HashSet<>();
            sessions.put(topic, existing);
        }
        existing.add(session);
    }

    public synchronized void release(String topic, String session) {
        Set<String> existing = sessions.get(topic);
        if (existing == null || !existing.remove(session)) return;
        if (existing.isEmpty()) {
            sessions.remove(topic);
            unsubscribe.accept(topic);
        }
    }
}
