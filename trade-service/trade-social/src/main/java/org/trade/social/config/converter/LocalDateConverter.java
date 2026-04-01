package org.trade.social.config.converter;

import org.apache.commons.lang3.StringUtils;
import org.springframework.core.convert.converter.Converter;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * LocalDate converter
 *
 * @author miaoouyang
 * @see 2023-07-11 17:06
 */
public class LocalDateConverter implements Converter<String, LocalDate> {
    private final DateTimeFormatter dateTimeFormatter;

    public LocalDateConverter(String pattern) {
        this.dateTimeFormatter = DateTimeFormatter.ofPattern(pattern);
    }

    @Override
    public LocalDate convert(String value) {
        if (StringUtils.isBlank(value)) {
            return null;
        }
        return LocalDate.parse(value, dateTimeFormatter);
    }
}
