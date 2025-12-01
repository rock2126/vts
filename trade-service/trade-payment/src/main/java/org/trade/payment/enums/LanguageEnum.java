package org.trade.payment.enums;

public enum LanguageEnum {

	ZHTW("zh-TW", "繁体"),
	ENUS("en-US", "英语"),
	VIVN("vi-VN", "越南语");


	private final String code;
	private final String info;

	LanguageEnum(String code, String info)
	{
		this.code = code;
		this.info = info;
	}

	public String getCode()
	{
		return code;
	}

	public String getInfo()
	{
		return info;
	}
}
