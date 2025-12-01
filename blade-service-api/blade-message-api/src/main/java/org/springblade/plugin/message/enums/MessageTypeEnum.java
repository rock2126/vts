package org.springblade.plugin.message.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 消息相关枚举
 *
 * @author weikun
 */
@Getter
@AllArgsConstructor
public enum MessageTypeEnum {


	/**
	 * 公告
	 */
	GROUP(2),
//	/**
//	 * 审批流
//	 */
	APPROVAL(3),
//	/**
//	 * 按角色群发
//	 */
	ROLE(4),
//	/**
//	 * 订单
//	 */
	ORDER(5),

	/**
	 * 单发
	 */
	SINGLE(1),

	/**
	 * 一天一次
	 */
	ONCEADAY(6),

	/**
	 * 相同订单一天一次
	 */
	ORDER_ONCEADAY(7),

	;

	@EnumValue
	final int code;

}
