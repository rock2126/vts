package org.springblade.core.plugin.mqtt.annotation;

import java.lang.annotation.*;

/**
 * MQTT消费锁
 * 用途：保证多实例时，可进行唯一消费，同时避免消息在有效期内重复消费
 * 注解在 IMqttConsumerService、IMqttConsumerCustomService 接口中handle方法上有效；
 *
 */
@Inherited
@Documented
@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
public @interface MqttUniqueConsumptionLock {

	/**
	 * 锁过期时间，默认5秒
	 *
	 * @return
	 */
	int timeout() default 5;



}
