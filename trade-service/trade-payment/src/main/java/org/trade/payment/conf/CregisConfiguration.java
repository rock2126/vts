package org.trade.payment.conf;

import com.cregis.core.client.CregisClient;
import com.cregis.core.client.HutoolCregisClient;
import com.cregis.spring.starter.config.CregisProps;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Cregis 加密支付配置
 * 手动注册 CregisClient，兼容 Spring Boot 3.x（spring.factories 已废弃）
 */
@Configuration
@EnableConfigurationProperties(CregisProps.class)
public class CregisConfiguration {

    @Bean
    @ConfigurationProperties(prefix = "cregis")
    public CregisProps cregisProps() {
        return new CregisProps();
    }

    @Bean
    public CregisClient cregisClient(CregisProps cregisProps) {
        return new HutoolCregisClient();
    }
}
