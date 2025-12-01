package org.springblade.common.enums;


import lombok.Getter;

@Getter
public enum MessagePushEnum {

	DELEGATED("delegated", 141579l, "订单成交"),
	REGISTER("register", 141572l, "注册"),
	LOGIN("login", 141573l, "登录"),
	DEPOSIT("deposit", 141574l, "入金"),
	WITHDRAWAL("withdrawal", 141578l, "出金"),
	FORCED_LIQUIDATION("forced_liquidation", 141575l, "订单强平"),
	INSUFFICEIENT_MARGIN_ACCOUNT("insufficient_margin_account", 141576l, "账户保证金不足"),
	INSUFFICEIENT_MARGIN_ORDER("insufficient_margin_order", 141577l, "逐仓订单保证金不足"),
	KYC_AUTH("kyc_auth", 141580l, "kyc审核"),
	CODE("code", 141248l, "验证码");

	private final String code;
	private Long templateId;
	private final String description;


	private MessagePushEnum(final String code, Long templateId, final String description) {
		this.code = code;
		this.templateId = templateId;
		this.description = description;
	}

	public static Long getTemplateIdByCode(String code) {
		for (MessagePushEnum message : MessagePushEnum.values()) {
			if (message.code.equals(code)) {
				return message.templateId;
			}
		}
		return null;
	}

	public static String getDescriptionByCode(String code) {
		for (MessagePushEnum message : MessagePushEnum.values()) {
			if (message.code.equals(code)) {
				return message.getDescription();
			}
		}
		return null;
	}
}
