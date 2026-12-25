package org.trade.agent.conf;

import lombok.extern.slf4j.Slf4j;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.api.ResultCode;
import org.springframework.beans.propertyeditors.StringTrimmerEditor;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.sql.SQLException;

@Slf4j
@Order(Ordered.HIGHEST_PRECEDENCE)
@RestControllerAdvice
public class GlobalControllerAdvice {

	@InitBinder
	public void initBinder(WebDataBinder binder) {
		binder.registerCustomEditor(String.class, new StringTrimmerEditor(true));
	}

	@ExceptionHandler({IllegalArgumentException.class, IllegalStateException.class})
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	public R<Void> handleBusinessException(RuntimeException ex) {
		log.warn("Agent business validation rejected: {}", ex.getMessage());
		return R.fail(ResultCode.PARAM_VALID_ERROR, ex.getMessage());
	}

	@ExceptionHandler(SecurityException.class)
	@ResponseStatus(HttpStatus.FORBIDDEN)
	public R<Void> handleSecurityException(SecurityException ex) {
		log.warn("Agent access denied: {}", ex.getMessage());
		return R.fail(ResultCode.UN_AUTHORIZED, ex.getMessage());
	}

	@ExceptionHandler({DataAccessException.class, SQLException.class})
	@ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
	public R<Void> handleDatabaseException(Exception ex) {
		log.error("Agent database error (sanitized before client response)", ex);
		return R.fail(ResultCode.INTERNAL_SERVER_ERROR, "系统繁忙，请稍后再试");
	}

}
