package org.springblade.auth.exception;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;

/**
 * 自定义登录失败异常
 */
@JsonSerialize(using = CustomOauthExceptionSerializer.class)
public class CustomOauthException extends RuntimeException {
	public CustomOauthException(String msg) {
		super(msg);
	}

	/** Kept for serializer compatibility. */
	public int getHttpErrorCode() {
		return 400;
	}

	/** Kept for serializer compatibility. */
	public java.util.Map<String, String> getAdditionalInformation() {
		return null;
	}
}

