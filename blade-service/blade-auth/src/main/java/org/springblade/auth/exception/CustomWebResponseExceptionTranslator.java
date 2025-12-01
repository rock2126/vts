package org.springblade.auth.exception;

import org.springblade.auth.utils.TokenUtil;
import org.springblade.core.tool.api.R;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.provider.error.WebResponseExceptionTranslator;
import org.springframework.stereotype.Component;

/**
 * 添加 CustomWebResponseExceptionTranslator，登录发生异常时指定 exceptionTranslator
 */
@Component("customWebResponseExceptionTranslator")
public class CustomWebResponseExceptionTranslator implements WebResponseExceptionTranslator {

	@Override
	public ResponseEntity translate(Exception e) throws Exception {
		return ResponseEntity.status(HttpStatus.BAD_REQUEST.value()).body(R.fail(HttpStatus.BAD_REQUEST.value(), e.getMessage()));

		// TODO 原 OAuth2 登录失败返回
//		OAuth2Exception oAuth2Exception = (OAuth2Exception) e;
//		return ResponseEntity
//			.status(oAuth2Exception.getHttpErrorCode())
//			.body(new CustomOauthException(oAuth2Exception.getMessage()));
	}
}
