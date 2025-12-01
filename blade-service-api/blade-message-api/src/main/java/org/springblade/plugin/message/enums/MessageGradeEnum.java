package org.springblade.plugin.message.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 消息重要等级枚举
 *
 * @author weikun
 */
@Getter
@AllArgsConstructor
public enum MessageGradeEnum {
	/**
	 * 提醒消息
	 */
	WARN(10),
	/**
	 * 普通消息
	 */
	ORDINARY(20),
	/**
	 * 重要消息
	 */
	SIGNIFICANT(30),
	/**
	 * 紧急消息
	 */
	URGENT(40),

	;

	@EnumValue
	final int code;

}
