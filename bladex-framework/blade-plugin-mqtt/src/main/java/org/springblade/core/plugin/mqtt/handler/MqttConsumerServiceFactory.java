package org.springblade.core.plugin.mqtt.handler;

import org.springblade.core.plugin.mqtt.service.IMqttConsumerService;
import org.springblade.core.plugin.mqtt.vo.TopicHeader;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static org.springblade.core.plugin.mqtt.constant.MqttConstant.SERVICE_RECEIVE_UNKNOWN_TOPIC;

/**
 * @Description MQTT服务类 策略工厂
 * @Author zhaoxz
 * @Date 2021/12/26
 */
@Service
public class MqttConsumerServiceFactory {

	@Resource
	private Map<String, IMqttConsumerService> strategyMaps = new ConcurrentHashMap<>(3);


	/**
	 * 获取当前策略
	 *
	 * @param topic
	 * @return
	 * @throws Exception
	 */
	public IMqttConsumerService getStrategy(TopicHeader header, String topic) {
		// 从策略工厂获取 服务类，为空则以未知消息处理
		IMqttConsumerService strategy = strategyMaps.get(topic);
		if (strategy == null) {
			strategy = strategyMaps.get(SERVICE_RECEIVE_UNKNOWN_TOPIC);
		}
		return strategy;
	}

}
