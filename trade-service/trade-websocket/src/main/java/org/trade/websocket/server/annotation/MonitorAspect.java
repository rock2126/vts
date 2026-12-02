package org.trade.websocket.server.annotation;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springblade.core.plugin.mqtt.service.IMqttProducerService;
import org.springblade.core.plugin.mqtt.util.MqttUtil;
import org.springblade.core.plugin.mqtt.vo.TopicHeader;
import org.springblade.core.plugin.mqtt.vo.TopicPackageData;
import org.springblade.core.redis.cache.BladeRedis;
import org.springblade.core.tool.utils.Func;
import org.trade.websocket.bo.SocketData;
import org.trade.websocket.constant.AppConst;
import org.springframework.context.annotation.Configuration;

import static org.trade.websocket.constant.AppConst.CACHE_KEY_TENANT_MONITOR_REPORT;
import static org.trade.websocket.constant.TopicServiceConst.TOPIC_MONITOR;

/**
 * 数据监控切面
 * 方式：
 * 1. 拦截具有注解的MQTT的消费者服务类，把相关数据上报至MQTT监控频道（方便集群部署）
 * 2. 监控服务类接收数据，下发至具有该订阅的 WSClient
 */
@Aspect
@Configuration
@AllArgsConstructor
@Slf4j
public class MonitorAspect {

	// MQTT 服务类
	private final IMqttProducerService mqttSendService;

	private final BladeRedis bladeRedis;


	@Pointcut("@annotation(org.trade.websocket.server.annotation.Monitor)")
	public void monitorDataPointCut() {
	}

	@Around(value = "monitorDataPointCut() && @annotation(monitor)")
	public Object logAroundService(ProceedingJoinPoint jointPoint, Monitor monitor) throws Throwable {
		try {
			report(jointPoint.getArgs(), monitor);
		} catch (RuntimeException failure) {
			log.warn("WebSocket 监控上报失败 type={}", failure.getClass().getSimpleName());
		}
		return jointPoint.proceed();
	}

	private void report(Object[] params, Monitor monitor) {
		String tenantId, msgId, flowId;
		TopicPackageData data;
		if (monitor.source().equals("topic")) {
			// 当前方法参数顺序 (UUID uuid, String topic, TopicHeader topicHeader, Object topicBody)
			TopicHeader sourceHeader = (TopicHeader) params[2];
			tenantId = sourceHeader.getTenantId();
			msgId = sourceHeader.getMsgId();
			flowId = sourceHeader.getFlowId();
			data = new TopicPackageData(new TopicHeader(flowId, tenantId, sourceHeader.getUserId(), AppConst.MESSAGE_ID_MONITOR), new TopicPackageData(sourceHeader, params[3]));
		} else {
			SocketData socketData = (SocketData) params[1];
			tenantId = socketData.getHeader().getTenantId();
			msgId = socketData.getHeader().getMsgId();
			flowId = socketData.getHeader().getFlowId();
			data = new TopicPackageData(new TopicHeader(flowId, tenantId, socketData.getHeader().getUserId(), AppConst.MESSAGE_ID_MONITOR), socketData);
		}

		String monitorReportCacheKey = tenantId.concat(":").concat(CACHE_KEY_TENANT_MONITOR_REPORT);
		// 当前租户是否有开启监控
		if (!Func.toBoolean(bladeRedis.get(monitorReportCacheKey), false).booleanValue()) {
			return;
		}

		// 使用redis 缓存数据ID，保障消息唯一性（消息ID+流水号），有效期 1分钟，避免重复发送监控消息
		String dataId = "ws:monitor:reported:" + tenantId + ":" + msgId + ":" + flowId;
		if (!Boolean.TRUE.equals(bladeRedis.getValueOps().setIfAbsent(dataId, 1, java.time.Duration.ofMinutes(1)))) {
			return;
		}

		// 发送MQTT消息至数据监控频道，组合MQ主题名称，获取真实的主题名称（为了防止用户冲突，拼接租户）
		String sendToTopic = MqttUtil.getRealTopic(TOPIC_MONITOR, tenantId);

		// 发送MQTT消息
		mqttSendService.sendToMqtt(tenantId, sendToTopic, data);
	}

}
