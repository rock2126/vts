//package org.springblade.gateway.exception;
//
//
//import lombok.extern.slf4j.Slf4j;
//import org.springblade.core.tool.api.R;
//import org.springframework.http.HttpStatus;
//import org.springframework.stereotype.Component;
//import org.springframework.web.bind.annotation.ExceptionHandler;
//import org.springframework.web.bind.annotation.ResponseStatus;
//
//
//@Slf4j
//@Component
//public class GateWayExceptionHandlerAdvice {
//
//	@ExceptionHandler(value = {IllegalArgumentException.class})
//	public R handle(IllegalArgumentException ex) {
//		log.error("网关异常code:{},msg:{}", ex.getMessage());
//		return R.fail(ex.getMessage());
//	}
//
//	@ExceptionHandler(value = {Throwable.class})
//	@ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
//	public R handle(Throwable throwable) {
//		if (throwable instanceof IllegalArgumentException) {
//			return handle((IllegalArgumentException) throwable);
//		} else {
//			return R.fail("服务器繁忙，请稍后再试");
//		}
//	}
//}
