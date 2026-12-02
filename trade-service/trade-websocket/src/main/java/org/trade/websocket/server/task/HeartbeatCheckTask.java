package org.trade.websocket.server.task;

import lombok.extern.slf4j.Slf4j;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.core.tool.utils.Func;
import org.trade.websocket.server.session.Session;
import org.trade.websocket.server.session.SessionManager;
import org.trade.websocket.server.session.SubscribeManager;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;

/**
 * session 心跳检查定时任务
 * session管理、订阅管理 无效数据清理，避免过量的脏数据占用内存
 */
@Slf4j
@Component
@Configuration
@EnableScheduling
public class HeartbeatCheckTask {

	/**
	 * 心跳超时秒数
	 */
	@Value("${netty.websocket.heartbeatTimeSeconds:60}")
	private Integer heartbeatTimeSeconds;

	// session 管理器
	private SessionManager sessionManager = SessionManager.getInstance();
	// 订阅管理器
	private SubscribeManager subscribeManager = SubscribeManager.getInstance();

	/**
	 * 定时任务，30秒执行一次
	 */
	@Scheduled(cron = "0/30 * * * * ?")
	private void configureTasks() {
		Date currentDate = DateUtil.now();
		List<Session> sessionList = sessionManager.toList();
		if (Func.isNotEmpty(sessionList)) {
			// 遍历心跳时间，超时清理 session连接和订阅
			sessionList.stream().forEach(session -> {
				long lastTime = session.getLastCommunicateTimeStamp();
				if (currentDate.getTime() - lastTime > 1000L * heartbeatTimeSeconds) {
					session.getChannel().eventLoop().execute(() -> {
						if (System.currentTimeMillis() - session.getLastCommunicateTimeStamp() > 1000L * heartbeatTimeSeconds) {
							session.getChannel().close();
						}
					});
				}
			});
		}

		// 遍历主题，判断session是否还存在。
		List<String> sessionIdList = subscribeManager.toSessionIdList();
		if (Func.isNotEmpty(sessionIdList)) {
			// 遍历清理 无用的 订阅频道信息
			sessionIdList.forEach(sessionId -> {
				Session session = sessionManager.findBySessionId(sessionId);
				if (Func.isEmpty(session)) {
					subscribeManager.removeAllTopicBySession(sessionId);
				}
			});
		}
	}
}
