package org.trade.agent.enums;


import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

@Component
public class StringToLevelTypeEnumConverter implements Converter<String, LevelTypeEnum> {
	@Override
	public LevelTypeEnum convert(String source) {
		for (LevelTypeEnum levelType : LevelTypeEnum.values()) {
			if (levelType.getType().equalsIgnoreCase(source)) {
				return levelType;
			}
		}
		throw new IllegalArgumentException("Unknown level type: " + source);
	}
}
