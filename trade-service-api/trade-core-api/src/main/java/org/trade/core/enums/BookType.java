package org.trade.core.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 账户组 A/B-Book 路由类型
 */
@Getter
@AllArgsConstructor
public enum BookType {

	B_BOOK("B", "B-Book 内部成交"),
	A_BOOK("A", "A-Book 飞单对冲");

	/** 编码 */
	@EnumValue
	private final String code;

	/** 名称 */
	private final String name;
}
