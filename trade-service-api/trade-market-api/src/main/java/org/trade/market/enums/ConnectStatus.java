package org.trade.market.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ConnectStatus {

	CONNECTING("10", "连接中"),
	DISCONNECT("20", "连接断开");

	/** 编码 */
	@EnumValue
	private final String code;

	/** 名称 */
	private final String name;

}
