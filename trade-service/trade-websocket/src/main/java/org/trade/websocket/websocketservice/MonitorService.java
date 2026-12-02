package org.trade.websocket.websocketservice;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.plugin.mqtt.util.MqttUtil;
import org.springblade.core.redis.cache.BladeRedis;
import org.springblade.core.tool.constant.BladeConstant;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.SpringUtil;
import org.trade.websocket.bo.SocketData;
import org.trade.websocket.constant.SocketServiceConst;
import org.trade.websocket.constant.TopicServiceConst;
import org.trade.websocket.dto.MonitorDataBody;
import org.trade.websocket.server.service.ISocketService;
import org.trade.websocket.server.session.Session;
import org.trade.websocket.server.session.SessionManager;
import org.trade.websocket.server.session.SubscribeManager;
import org.springframework.stereotype.Component;

import java.util.List;

import static org.trade.websocket.constant.AppConst.CACHE_KEY_TENANT_MONITOR_REPORT;

/**
 * 数据监控（消息方向： websocket>mqtt）
 * body格式如下:
 * {
 *      tenantId: '000000',
 *      targetStatus: false,  // false关闭监控， true打开监控
 * }
 * 机制：
 * 打开监控时，所有注解 Monitor 方法数据均根据租户归属自动上报至MQ监控频道
 */
@Slf4j
@Component(SocketServiceConst.WEBSOCKET_SERVICE_MONITOR)
public class MonitorService implements ISocketService {
	/**
	 * Redis连接
	 */
	private static BladeRedis bladeRedis;

	public static BladeRedis getBladeRedis() {
		if (bladeRedis == null) {
			bladeRedis = SpringUtil.getBean(BladeRedis.class);
		}
		return bladeRedis;
	}

	private final SessionManager sessionManager = SessionManager.getInstance();
	private final SubscribeManager subscribeManager = SubscribeManager.getInstance();

	/**
	 * 数据方向：客户端》socket服务》MQ
	 *
	 * @param direction 消息方向，1端侧上送（用户>服务器），2服务器下发（服务器>用户）
	 * @param data      数据内容
	 * @return
	 */
	@Override
	public boolean handle(String direction, SocketData data) {
		// 转换消息体对象
		MonitorDataBody body = JSONObject.parseObject(JSON.toJSONString(data.getBody()), MonitorDataBody.class);
		Session session = sessionManager.findBySessionId(Session.buildId(data.getChannel()));
		// 非管理租户一律只能订阅自身租户（直接修正自身）
		String tenantId = session.getTenantId().equals(BladeConstant.ADMIN_TENANT_ID)
			&& session.hasRole(org.springblade.core.tool.constant.RoleConstant.ADMINISTRATOR) ? Func.toStr(body.getTenantId(), session.getTenantId()) : session.getTenantId();
		// 监控哪个租户的数据
		String monitorReportCacheKey = tenantId.concat(":").concat(CACHE_KEY_TENANT_MONITOR_REPORT);

		// websocket 数据监控主题
		String websocketTopic = String.format("/%s/monitor", tenantId);

		// 是关闭或 停止监控
		boolean openMonitor = body.isTargetStatus();

		if (openMonitor) {
			subscribeManager.put(websocketTopic, session);
			// 每次都订阅，mqtt已处理重复订阅
			MqttUtil.addListenTopic(MqttUtil.getRealTopic(TopicServiceConst.TOPIC_MONITOR, tenantId));
			// 设置租户数据监控为打开状态
			getBladeRedis().set(monitorReportCacheKey, true);
		} else {
			subscribeManager.removeTopic(websocketTopic, session);
			// 验证本机是否还有此租户主题订阅，没有时则清理订阅信息
			List<String> list = subscribeManager.findAllSessionIdByTopic(websocketTopic);
			if (Func.isEmpty(list)) {
				// 移除MQ订阅
				MqttUtil.removeListenTopic(MqttUtil.getRealTopic(TopicServiceConst.TOPIC_MONITOR, tenantId));
				// 删除租户数据监控标识
				getBladeRedis().del(monitorReportCacheKey);
			}
		}
		return true;
	}

}
