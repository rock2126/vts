package org.springblade.plugin.email.config;

import lombok.AllArgsConstructor;
import org.springblade.plugin.email.builder.MailBuilder;
import org.springblade.plugin.email.props.CloudflareSmtpProperties;
import org.springblade.plugin.email.props.EmailProperties;
import org.springblade.plugin.email.service.IEmailConfigService;
import org.springblade.plugin.email.service.IEmailPlatFromService;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 邮件配置类
 * @author Ricky
 * @since 2021/5/10 22:03
 */
@Configuration(proxyBeanMethods = false)
@AllArgsConstructor
@EnableConfigurationProperties({EmailProperties.class, CloudflareSmtpProperties.class})
public class EmailConfiguration {

	private final IEmailConfigService configService;
	private final IEmailPlatFromService platFromService;
	private final CloudflareSmtpProperties cloudflareSmtpProperties;

	@Bean
	public MailBuilder mailBuilder() {
		return new MailBuilder(configService, platFromService, cloudflareSmtpProperties);
	}
}
