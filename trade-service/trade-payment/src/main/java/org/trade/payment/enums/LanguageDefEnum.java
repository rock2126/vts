package org.trade.payment.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

public enum LanguageDefEnum {

	YES(1, "是"),
	NO(0, "否");

	@EnumValue
	private final Integer code;
	private final String info;

	LanguageDefEnum(Integer code, String info)
	{
		this.code = code;
		this.info = info;
	}

	public Integer getCode()
	{
		return code;
	}

	public String getInfo()
	{
		return info;
	}
}
