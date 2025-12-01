package org.trade.core.conf;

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

import java.util.List;

/**
 * redis配置类
 */
@Configuration
public class RedisConfig {

	@Autowired
	private ResourceLoader resourceLoader;

	@Bean
	public RedisScript<Boolean> updateLimitOrder() {
		Resource resource = resourceLoader.getResource("classpath:lua/update_limit_order.lua");
		return RedisScript.of(resource, Boolean.class);
	}

	@Bean
	public RedisScript<Boolean> updateBagOrder() {
		Resource resource = resourceLoader.getResource("classpath:lua/update_bag_order.lua");
		return RedisScript.of(resource, Boolean.class);
	}

	@Bean
	public RedisScript<Boolean> deleteBagOrder() {
		Resource resource = resourceLoader.getResource("classpath:lua/delete_bag_order.lua");
		return RedisScript.of(resource, Boolean.class);
	}

	@Bean
	public RedisScript<List> orderBaseInfo() {
		Resource resource = resourceLoader.getResource("classpath:lua/order_base_info.lua");
		return RedisScript.of(resource, List.class);
	}
}
