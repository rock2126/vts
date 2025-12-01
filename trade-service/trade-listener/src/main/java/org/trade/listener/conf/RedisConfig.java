package org.trade.listener.conf;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

/**
 * redis配置类
 */
@Configuration
public class RedisConfig {

	@Autowired
	private ResourceLoader resourceLoader;

	@Bean
	public RedisScript<Boolean> orderLimitTrigger() {
		Resource resource = resourceLoader.getResource("classpath:lua/order_limit_trigger.lua");
		return RedisScript.of(resource, Boolean.class);
	}

//	@Bean
//	public RedisScript<Boolean> updateProfit() {
//		Resource resource = resourceLoader.getResource("classpath:lua/update_profit.lua");
//		return RedisScript.of(resource, Boolean.class);
//	}

	@Bean
	public RedisScript<Boolean> deleteBagOrder() {
		Resource resource = resourceLoader.getResource("classpath:lua/delete_bag_order.lua");
		return RedisScript.of(resource, Boolean.class);
	}
}
