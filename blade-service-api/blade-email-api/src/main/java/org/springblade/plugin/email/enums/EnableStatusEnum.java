package org.springblade.plugin.email.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 启用类型枚举
 *
 * @author Ricky
 * @since 2020/5/26 10:30
 */
@Getter
@AllArgsConstructor
public enum EnableStatusEnum {

	/**
	 * 关闭
	 */
	DISABLE(1),
	/**
	 * 启用
	 */
	ENABLE(2),
	;

	/**
	 * 类型编号
	 */
	final int num;
}
