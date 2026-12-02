package org.trade.websocket.server.session;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/** 按连接 ID 查找会话，按租户和用户维护同一账号的多个设备。 */
public class SessionManager {

	private record Account(String tenantId, String userId) {}
	private record Registration(Account account, Session session) {}

	private static final SessionManager INSTANCE = new SessionManager();
	private final Map<String, Registration> sessions = new ConcurrentHashMap<>();
	private final Map<Account, Set<String>> sessionsByAccount = new HashMap<>();

	public static SessionManager getInstance() {
		return INSTANCE;
	}

	public Session findBySessionId(String id) {
		Registration entry = sessions.get(id);
		return entry == null ? null : entry.session();
	}

	public synchronized List<Session> findByTenantUserId(String tenantId, String userId) {
		Set<String> ids = sessionsByAccount.get(new Account(tenantId, userId));
		if (ids == null) return List.of();
		return ids.stream().map(this::findBySessionId).toList();
	}

	/** 在同一次索引更新中找到需要下线的旧连接，握手未完成的连接不会参与投递。 */
	public synchronized List<Session> registerConnection(Session session, boolean singleDevice) {
		List<Session> previous = singleDevice ? findByTenantUserId(session.getTenantId(), session.getUserId()) : List.of();
		put(session.getId(), session);
		return previous;
	}

	public synchronized Session put(String id, Session session) {
		Account account = new Account(session.getTenantId(), session.getUserId());
		Registration previous = sessions.put(id, new Registration(account, session));
		if (previous != null) removeFromAccount(previous.account(), id);
		if (session.isAuthenticated() && account.userId() != null && !account.userId().isEmpty()) {
			sessionsByAccount.computeIfAbsent(account, ignored -> new LinkedHashSet<>()).add(id);
		}
		return session;
	}

	public synchronized Session removeBySessionId(String id) {
		if (id == null) return null;
		Registration entry = sessions.remove(id);
		if (entry == null) return null;
		removeFromAccount(entry.account(), id);
		return entry.session();
	}

	private void removeFromAccount(Account account, String id) {
		Set<String> ids = sessionsByAccount.get(account);
		if (ids != null) {
			ids.remove(id);
			if (ids.isEmpty()) sessionsByAccount.remove(account);
		}
	}

	public List<Session> toList() {
		List<Session> snapshot = new ArrayList<>(sessions.size());
		sessions.values().forEach(entry -> snapshot.add(entry.session()));
		return snapshot;
	}
}
