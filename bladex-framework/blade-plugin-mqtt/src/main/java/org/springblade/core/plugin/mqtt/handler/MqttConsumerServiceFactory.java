package org.springblade.core.plugin.mqtt.handler;

import org.springblade.core.plugin.mqtt.annotation.CustomServiceRule;
import org.springblade.core.plugin.mqtt.service.IMqttConsumerCustomService;
import org.springblade.core.plugin.mqtt.service.IMqttConsumerService;
import org.springblade.core.plugin.mqtt.util.MqttUtil;
import org.springblade.core.plugin.mqtt.vo.TopicHeader;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.RegexUtil;

import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @Description MQTT服务类 策略工厂
 * @Author zhaoxz
 * @Date 2021/12/26
 */
public class MqttConsumerServiceFactory {

	/**
	 * 标准主题
	 */
	private Map<String, IMqttConsumerService> strategyMaps;

	/**
	 * 自定义主题
	 */
	private Map<String, IMqttConsumerCustomService> customStrategyMaps;

	/**
	 * 主题对应的服务类，<主题名，服务类beanName>
	 */
	private Map<String, String> currentTopicServiceMap = new HashMap<>();


	public MqttConsumerServiceFactory(Map<String, IMqttConsumerService> strategyMaps, Map<String, IMqttConsumerCustomService> customStrategyMaps) {
		this.strategyMaps = strategyMaps;
		this.customStrategyMaps = customStrategyMaps;
	}

	/**
	 * 获取当前服务类
	 *
	 * @param header 备选参数
	 * @param topic  主题名称
	 * @return
	 */
	public IMqttConsumerService getStrategy(TopicHeader header, String topic) {
		String beanName = currentTopicServiceMap.get(topic);

		// 从主题中拆分服务名
		if (Func.isEmpty(beanName)) {
			beanName = MqttUtil.getBusinessServiceName(topic);
			currentTopicServiceMap.put(topic, beanName);
		}

		if (Func.isEmpty(beanName)) {
			return null;
		}
		return strategyMaps.get(beanName);
	}

	/**
	 * 获取自定义服务类
	 *
	 * @param topic
	 * @return
	 */
	public IMqttConsumerCustomService getCustomStrategy(String topic) {
		String beanName = currentTopicServiceMap.get(topic);
		// 从注解类中匹配
		if (Func.isEmpty(beanName)) {
			// 过滤并转换Map至 CustomServiceRule
			Map<String, CustomServiceRule> ruleMap = filterAndCastResultToCustomServiceRuleMap(topic);
			if (Func.isNotEmpty(ruleMap)) {
				// 排序，非正则在前，避免普通、正则同时匹配，转换对象到 beanName，并取第一个
				beanName = ruleMap.entrySet().stream().sorted(new Comparator<Map.Entry<String, CustomServiceRule>>() {
					@Override
					public int compare(Map.Entry<String, CustomServiceRule> o1, Map.Entry<String, CustomServiceRule> o2) {
						// 将布尔属性为false的对象排在前面
						if (o1.getValue().isRegex() && !o2.getValue().isRegex()) {
							return 1;
						} else if (!o1.getValue().isRegex() && o2.getValue().isRegex()) {
							return -1;
						} else {
							return 0;
						}
					}
				}).map(item -> item.getKey()).findFirst().orElse(null);

				if (Func.isNotEmpty(beanName)) {
					currentTopicServiceMap.put(topic, beanName);
				}
			}
		}

		if (Func.isEmpty(beanName)) {
			return null;
		}
		return customStrategyMaps.get(beanName);
	}

	/**
	 * 过滤并转换结果为注解Map
	 *
	 * @param topic
	 * @return
	 */
	private Map<String, CustomServiceRule> filterAndCastResultToCustomServiceRuleMap(String topic) {
		return customStrategyMaps.entrySet().stream().filter(item -> {
			IMqttConsumerCustomService service = item.getValue();
			if (service.getClass().isAnnotationPresent(CustomServiceRule.class)) {
				CustomServiceRule rule = service.getClass().getAnnotation(CustomServiceRule.class);
				if ((rule.isRegex() && RegexUtil.match(rule.topic(), topic)) || rule.topic().equals(topic)) {
					return true;
				}
			}
			return false;
		}).collect(Collectors.toMap(item -> item.getKey(), item -> item.getValue().getClass().getAnnotation(CustomServiceRule.class)));
	}

}
