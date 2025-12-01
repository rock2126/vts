package org.trade.operation.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum RetentionType {

	DAY("day", "按15天"),
	MONTH("month", "按月");


	@EnumValue
	private final String type;

	private final String name;

}
