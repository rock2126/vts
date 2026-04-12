package org.trade.payment.enums;

public enum LanguageEnum {

	ZHCN("zh-CN", "简体"),
	ZHTW("zh-TW", "繁体"),
	ENUS("en-US", "英语"),
	VIVN("vi-VN", "越南语"),
	IDID("id-ID", "印尼语"),
	THTH("th-TH", "泰语"),
	MSMY("ms-MY", "马来语"),
	JAJP("ja-JP", "日语");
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
