package org.springblade.auth.exception;

import org.springblade.core.tool.api.R;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

/**
 * 登录发生异常时的处理器（已移除 OAuth2 依赖）
 */
@Component("customWebResponseExceptionTranslator")
public class CustomWebResponseExceptionTranslator {

	public ResponseEntity<?> translate(Exception e) throws Exception {
		return ResponseEntity.status(HttpStatus.BAD_REQUEST.value()).body(R.fail(HttpStatus.BAD_REQUEST.value(), e.getMessage()));
	}
}

