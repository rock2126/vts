package org.trade.crm.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

public enum TeamlateCodeEnum {

	SMS_VALIDATE_CODE("sms-validate-code", "发送手机验证码"),
	EMAIL_VALIDATE_CODE("email-validate-code","发送邮件验证码"),
	EMAIL_REGISTER_SUCCESS("email-register-success","注册用户");



	@EnumValue
	private final String code;
	private final String name;

	public String getCode() {
		return this.code;
	}

	public String getName() {
		return this.name;
	}

	private TeamlateCodeEnum(final String code, final String name) {
		this.code = code;
		this.name = name;
	}
}
