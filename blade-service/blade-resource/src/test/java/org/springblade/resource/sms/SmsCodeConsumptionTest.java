package org.springblade.resource.sms;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springblade.core.redis.cache.BladeRedis;
import org.springblade.core.redis.config.RedisTemplateConfiguration;
import org.springblade.core.redis.serializer.ProtoStuffSerializer;
import org.springblade.core.sms.AliSmsTemplate;
import org.springblade.core.sms.model.SmsCode;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.time.Duration;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import static org.junit.jupiter.api.Assertions.*;

class SmsCodeConsumptionTest {
	@Test
	@EnabledIfEnvironmentVariable(named = "VTS_SYMBOL_CACHE_TEST_PORT", matches = "\\d+")
	void aVerificationCodeCanBeConsumedOnlyOnce() throws Exception {
		var factory = new LettuceConnectionFactory("127.0.0.1", Integer.parseInt(System.getenv("VTS_SYMBOL_CACHE_TEST_PORT")));
		factory.afterPropertiesSet();
		var pool = Executors.newFixedThreadPool(2);
		try {
			var template = new RedisTemplateConfiguration().redisTemplate(factory, new ProtoStuffSerializer());
			template.afterPropertiesSet();
			var redis = new BladeRedis(template, new StringRedisTemplate(factory));
			var sms = new AliSmsTemplate(null, null, redis);
			var code = new SmsCode().setId(UUID.randomUUID().toString()).setPhone("+15555550100").setValue("000001");
			redis.setEx(sms.cacheKey(code.getPhone(), code.getId()), "123456", Duration.ofSeconds(60));
			assertFalse(sms.validateMessage(code));
			code.setValue("123456");
			Callable<Boolean> check = () -> sms.validateMessage(code);
			var first = pool.submit(check);
			var second = pool.submit(check);
			assertNotEquals(first.get(), second.get());
		} finally {
			pool.shutdownNow();
			factory.destroy();
		}
	}
}
