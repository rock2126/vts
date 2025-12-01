package org.trade.payment.common;

import org.springblade.core.plugin.mqtt.service.impl.MqttProducerService;
import org.springblade.core.tool.utils.SpringUtil;
import org.springframework.stereotype.Component;

@Component
public class MqttService {

	private MqttProducerService MqttProducerService;

	private MqttProducerService getMqttProducerService() {
		if (MqttProducerService == null) {
			MqttProducerService = SpringUtil.getBean(MqttProducerService.class);
		}
		return MqttProducerService;
	}

}
