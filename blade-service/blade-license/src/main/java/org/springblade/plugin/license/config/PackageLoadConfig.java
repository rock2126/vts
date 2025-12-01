package org.springblade.plugin.license.config;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;

/**
 * 控制包加载
 */
@Order(-1)
@Configuration
@ComponentScan({"org.springblade.core.plugin.license", "org.trade"})
@EnableFeignClients({"org.springblade.core.plugin.license", "org.trade"})
@MapperScan({"org.springblade.core.plugin.license.**.mapper.**", "org.trade.**.mapper.**"})
public class PackageLoadConfig {

}
