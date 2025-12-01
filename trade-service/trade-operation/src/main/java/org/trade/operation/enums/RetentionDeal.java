package org.trade.operation.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum RetentionDeal {

	AMOUNT("amount", "入金用户"),
	REGIST("regist", "交易用户");


	@EnumValue
	private final String type;

	private final String name;

}
