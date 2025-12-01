package org.springblade.common.handler;

import io.undertow.server.RequestTooBigException;
import org.springblade.common.utils.I18nUtil;
import org.springblade.core.api.crypto.annotation.encrypt.ApiEncrypt;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.api.ResultCode;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.multipart.MultipartException;
import org.springframework.web.servlet.HandlerMapping;

import javax.validation.ConstraintViolation;
import javax.validation.ConstraintViolationException;
import java.util.Set;


@Order(-2147483648)
@ControllerAdvice
public class AssertExceptionHandler {

	@ExceptionHandler(IllegalArgumentException.class)
	@ResponseBody
	@ResponseStatus(value= HttpStatus.OK)
	public R handlerAssertException(IllegalArgumentException ex, WebRequest request){
		String errorMessage = (ex.getCause() != null) ? ex.getCause().getMessage() :ex.getMessage();
		// 获取原控制器方法的 @ApiEncrypt 注解信息
		HandlerMethod handlerMethod = (HandlerMethod) request.getAttribute(
			HandlerMapping.BEST_MATCHING_HANDLER_ATTRIBUTE,
			RequestAttributes.SCOPE_REQUEST
		);
		boolean needEncrypt = handlerMethod != null
			&& (handlerMethod.hasMethodAnnotation(ApiEncrypt.class)
			|| handlerMethod.getBeanType().isAnnotationPresent(ApiEncrypt.class));
		if (needEncrypt) {
			request.setAttribute("NEED_ENCRYPT", true, RequestAttributes.SCOPE_REQUEST);
		}
		return R.fail(errorMessage);
	}


	@ExceptionHandler({ConstraintViolationException.class})
	@ResponseBody
	@ResponseStatus(HttpStatus.OK)
	public R handleError(ConstraintViolationException e) {
		Set<ConstraintViolation<?>> violations = e.getConstraintViolations();
		ConstraintViolation<?> violation = (ConstraintViolation)violations.iterator().next();
		String message = String.format("%s",violation.getMessage());
		return R.fail(ResultCode.PARAM_VALID_ERROR, message);
	}


	@ExceptionHandler(MultipartException.class)
	@ResponseBody
	@ResponseStatus(HttpStatus.OK)
	public R handleMultipartException(MultipartException  ex) {
		Throwable rootCause = ex.getRootCause();
		if (rootCause instanceof RequestTooBigException) {
			String message= I18nUtil.language("resource.file.size");
			return R.fail(ResultCode.FAILURE, message);
		}
		return R.fail(ResultCode.FAILURE, ex.getMessage());
	}





}
