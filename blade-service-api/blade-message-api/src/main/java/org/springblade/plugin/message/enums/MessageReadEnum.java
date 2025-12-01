package org.springblade.plugin.message.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 消息是否已读枚举
 *
 * @author weikun
 */
@Getter
@AllArgsConstructor
public enum MessageReadEnum {

	/**
	 * 已读
	 */
	READ(0),
	/**
	 * 未读
	 */
	UNREAD(1),

	;

	@EnumValue
	final int code;

}
