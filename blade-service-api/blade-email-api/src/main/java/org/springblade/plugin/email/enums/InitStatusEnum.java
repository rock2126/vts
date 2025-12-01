package org.springblade.plugin.email.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 初始化状态枚举
 * @author Ricky
 * @since 2021/5/18 17:47
 */
@Getter
@AllArgsConstructor
public enum InitStatusEnum {

	/**
	 * 未同步
	 */
	NOT_HANDING(0),
	/**
	 * 同步中
	 */
	HANDING(1),
	/**
	 * 已同步
	 */
	COMPLETED(2),
	;

	/**
	 * 类型编号
	 */
	final int num;
}
