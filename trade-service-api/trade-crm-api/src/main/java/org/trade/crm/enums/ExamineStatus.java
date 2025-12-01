package org.trade.crm.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 审核状态
 */
@Getter
@AllArgsConstructor
public enum ExamineStatus {
	TODO("10", "待审核"),
	SUCCESS("20", "成功"),
	DISALLOW("30", "驳回"),
	CANCEL("40", "取消");

	/** 编码 */
	@EnumValue
	private final String code;

	/** 名称 */
	private final String name;
}
