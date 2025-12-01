package org.trade.crm.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 证件类型
 */
@Getter
@AllArgsConstructor
public enum IdentificationType {
	ID_CARD("10", "身份证"),
	PASSPORT("20", "护照"),
	DRIVER_LICENSE("30", "驾驶证");

	/** 编码 */
	@EnumValue
	private final String code;

	/** 名称 */
	private final String name;
}
