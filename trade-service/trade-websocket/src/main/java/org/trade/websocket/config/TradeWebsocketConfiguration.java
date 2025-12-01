package org.trade.websocket.config;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
@ComponentScan({"org.springblade", "org.trade"})
@EnableFeignClients({"org.springblade", "org.trade"})
@MapperScan({"org.springblade.**.mapper.**", "org.trade.**.mapper.**"})
public class TradeWebsocketConfiguration {
}
