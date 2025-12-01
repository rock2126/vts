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
@ComponentScan({"org.springblade.plugin.license"})
@EnableFeignClients({"org.springblade.plugin.license"})
@MapperScan({"org.springblade.plugin.license.**.mapper.**"})
public class PackageLoadConfig {

}
