package org.trade.social.config;


import org.springframework.context.annotation.Configuration;
import org.springframework.format.FormatterRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.trade.social.config.converter.LocalDateConverter;
import org.trade.social.config.converter.LocalDatetimeConverter;
import org.trade.social.util.DateUtils;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addFormatters(FormatterRegistry registry) {
        registry.addConverter(new LocalDateConverter(DateUtils.PATTERN));
        registry.addConverter(new LocalDatetimeConverter(DateUtils.TIMESTAMP));
    }
}
