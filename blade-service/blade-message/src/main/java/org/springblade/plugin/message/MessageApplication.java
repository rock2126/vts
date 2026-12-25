package org.springblade.plugin.message;

import org.springblade.common.constant.AppNameConstant;
import org.springblade.core.cloud.client.BladeCloudApplication;
import org.springblade.core.cloud.feign.EnableBladeFeign;
import org.springblade.core.launch.BladeApplication;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.amqp.RabbitAutoConfiguration;
import org.springframework.context.annotation.ComponentScan;

/**
 * Message启动器
 *
 * @author weikun
 */
@EnableBladeFeign
@BladeCloudApplication
//@EnableAutoConfiguration(exclude = RabbitAutoConfiguration.class) // NOTE: 保留 RabbitTemplate 自动注入
public class MessageApplication {

	public static void main(String[] args) {
		BladeApplication.run(AppNameConstant.BLADE_MESSAGE, MessageApplication.class, args);
	}

}

