package org.trade.payment.conf;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.context.annotation.Configuration;

/**
 * @description: nacos公共配置文件
 * @author: zhanpeng.chen
 * @date: 2020-12-31 15:43
 */
@Configuration
@RefreshScope
@Data
public class YmlConfig {

	@Value("${channel.ipAddress}")
	private String channelIpAddress;

}
