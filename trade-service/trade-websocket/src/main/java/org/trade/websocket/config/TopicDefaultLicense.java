package org.trade.websocket.config;

import lombok.extern.slf4j.Slf4j;
import org.springblade.core.plugin.mqtt.props.MqttProperties;
import org.springblade.core.plugin.mqtt.util.MqttUtil;
import org.trade.websocket.constant.TopicServiceConst;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

/**
 * MQTT 默认监听
 */
@Slf4j
@Component
@ConditionalOnProperty(value = MqttProperties.PROPERTIES_PREFIX + ".enabled", matchIfMissing = true)
public class TopicDefaultLicense implements ApplicationRunner {

	@Override
	public void run(ApplicationArguments args) throws Exception {
		List<String> defaultLicenseTopics = Arrays.asList(
				// 监听系统公告主题
				MqttUtil.getRealTopic(TopicServiceConst.TOPIC_NOTICE, ""),
				// 监听指定频道订阅主题
				MqttUtil.getRealTopic(TopicServiceConst.TOPIC_DIRECTED, ""),
				// 监听行情数据订阅主题
				MqttUtil.getRealTopic(TopicServiceConst.TOPIC_SYMBOL, ""),
				// 监听行情深度数据订阅主题
				MqttUtil.getRealTopic(TopicServiceConst.TOPIC_DEPTH, ""),
				// 监听交易数据订阅主题
				MqttUtil.getRealTopic(TopicServiceConst.TOPIC_TRADE, ""),
				//业务点对点用户发送
			    MqttUtil.getRealTopic(TopicServiceConst.TOPIC_MSG, "")

		);

		log.info("WS Server，启动默认监听，监听主题列表[{}]", defaultLicenseTopics);
		MqttUtil.addListenTopic(defaultLicenseTopics);
	}
}
