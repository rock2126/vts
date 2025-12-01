package org.trade.follow.config;


import org.springframework.context.annotation.Configuration;
import org.springframework.format.FormatterRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.trade.follow.config.converter.LocalDateConverter;
import org.trade.follow.config.converter.LocalDatetimeConverter;
import org.trade.follow.util.DateUtils;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addFormatters(FormatterRegistry registry) {
        registry.addConverter(new LocalDateConverter(DateUtils.PATTERN));
        registry.addConverter(new LocalDatetimeConverter(DateUtils.TIMESTAMP));
    }
}
