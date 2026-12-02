package org.trade.core.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * LP 对冲状态
 */
@Getter
@AllArgsConstructor
public enum LpStatus {

	NONE(0,    "未对冲"),
	SENT(1,    "已发送"),
	FILLED(2,  "已成交"),
	REJECTED(3,"被拒绝"),
	PARTIAL(4, "部分成交"),
	CANCELED(6, "已撤销或过期"),
	UNCONFIRMED(7, "发送结果待核对"),
	PARTIAL_CLOSED(8, "部分成交后余量已撤销");

	/** 编码 */
	@EnumValue
	private final int code;

	/** 名称 */
	private final String name;
}
