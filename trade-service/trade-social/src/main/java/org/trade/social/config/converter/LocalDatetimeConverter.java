package org.trade.social.config.converter;

import org.apache.commons.lang3.StringUtils;
import org.springframework.core.convert.converter.Converter;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * LocalDatetime converter
 *
 * @author miaoouyang
 * @see 2023-07-11 17:36
 */
public class LocalDatetimeConverter implements Converter<String, LocalDateTime> {
    private final DateTimeFormatter dateTimeFormatter;

    public LocalDatetimeConverter(String pattern) {
        this.dateTimeFormatter = DateTimeFormatter.ofPattern(pattern);
    }
    @Override
    public LocalDateTime convert(String value) {
        if (StringUtils.isBlank(value)) {
            return null;
        }
        return LocalDateTime.parse(value, dateTimeFormatter);
    }
}
