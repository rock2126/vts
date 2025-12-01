package org.trade.agent.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;

public enum LevelTypeEnum {
	/**
	 *  	  `level_mode` varchar(20) NOT NULL COMMENT '代理商等级模式 (等级single,多等级multiple)',
	 */
	SINGLE("single", "等级"),
	MULTIPLE("multiple", "多层级"),
	SINGLE_MULTIPLE("single,multiple", "等级多层级");

	@EnumValue
	private final String type;
	private final String desc;
	@JsonValue
	public String getType() {
		return this.type;
	}

	public String getDesc() {
		return this.desc;
	}

	private LevelTypeEnum(final String type, final String desc) {
		this.type = type;
		this.desc = desc;
	}
}
