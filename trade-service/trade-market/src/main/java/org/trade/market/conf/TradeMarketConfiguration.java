package org.trade.market.conf;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@Configuration(proxyBeanMethods = false)
@ComponentScan({"org.springblade", "org.trade"})
@EnableFeignClients({"org.springblade", "org.trade"})
@MapperScan({"org.springblade.**.mapper.**", "org.trade.**.mapper.**"})
@EnableScheduling
@EnableAsync
public class TradeMarketConfiguration {
}
