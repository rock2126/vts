package org.trade.crm.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 注册方式
 */
@Getter
@AllArgsConstructor
public enum RegisterWay {
	PHONE("10", "手机"),
	EMAIL("20", "邮箱");

	/** 编码 */
	@EnumValue
	private final String code;

	/** 名称 */
	private final String name;
}
