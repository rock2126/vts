package org.trade.operation.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Created by lwb on 2024/10/21.
 * 交易品种偏好查询类型
 */
@Getter
@AllArgsConstructor
public enum PreferenceSymbolType {

//	ALL("all", "全部"),
	VOLUME("volume", "交易量"),
	AMOUNT("amount", "交易额");


	@EnumValue
	private final String type;

	private final String name;
}
