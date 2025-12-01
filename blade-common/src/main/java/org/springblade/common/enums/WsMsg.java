package org.springblade.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * websocket 消息
 */
@Getter
@AllArgsConstructor
public enum WsMsg {
	MSG_TYPE("10", "消息类型"),

	DEPOSIT("20", "入金状态通知");


	/** 编码 */
	private final String code;

	/** 名称 */
	private final String name;
}
