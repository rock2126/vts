package org.springblade.core.plugin.mqtt.handler;

import lombok.extern.slf4j.Slf4j;
import org.springblade.core.plugin.mqtt.annotation.MqttUniqueConsumptionLock;
import org.springblade.core.redis.cache.BladeRedis;
import org.springblade.core.tool.utils.DigestUtil;
import org.springblade.core.tool.utils.Func;

import java.lang.reflect.Method;
import java.time.Duration;
import java.util.Arrays;

import static org.springblade.core.plugin.mqtt.constant.MqttConstant.CACHE_NAME_CONSUMPTION_LOCK;

@Slf4j
public class MqttUCLockHandle {

	/**
	 * redis 实例
	 */
	private BladeRedis redis;

	public MqttUCLockHandle(BladeRedis redis) {
		this.redis = redis;
	}


	/**
	 * 获取方法上唯一消费锁注解
	 *
	 * @param clazz
	 * @param name
	 * @return
	 */
	public MqttUniqueConsumptionLock getMethodLockAnnotation(Class<?> clazz, String name){
		Method handleMethod = Arrays.stream(clazz.getMethods()).filter(method -> method.getName().equals(name)).findFirst().orElse(null);
		return handleMethod.getDeclaredAnnotation(MqttUniqueConsumptionLock.class);
	}

	/**
	 * 获取锁
	 *
	 * @param lock   参数下标
	 * @return
	 */
	public boolean tryLock(Object param, MqttUniqueConsumptionLock lock) {
		// 获取缓存名称
		String cacheKey = String.format("%s:%s", CACHE_NAME_CONSUMPTION_LOCK, DigestUtil.sha512Hex(Func.toStr(param)));
		// 判断是否已经被其它实例锁定
		long incr = redis.incr(cacheKey);
		if (incr > 1) {
			return false;
		}
		// 设定失效时间
		redis.expire(cacheKey, Duration.ofSeconds(lock.timeout()));
		return true;
	}
}
