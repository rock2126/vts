package org.trade.social.handler;

import org.springblade.core.tool.api.R;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestController;
import org.trade.social.exception.BizException;

@ControllerAdvice
@RestController
public class GlobalExceptionHandler {
	@ExceptionHandler(BizException.class)
	public R handleCustomException(BizException ex) {
		return R.fail(ex.getErrorMessage());
	}

}
