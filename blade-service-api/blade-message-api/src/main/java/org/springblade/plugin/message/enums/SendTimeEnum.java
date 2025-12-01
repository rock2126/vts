package org.springblade.plugin.message.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 消息状态枚举
 * @author weikun
 */

@Getter
@AllArgsConstructor
public enum SendTimeEnum {


	IMMEDIATE(1, "即时发送"),


	SCHEDULED(0, "定时发送");



	@EnumValue
	private final int status;
	private final String description;
}
