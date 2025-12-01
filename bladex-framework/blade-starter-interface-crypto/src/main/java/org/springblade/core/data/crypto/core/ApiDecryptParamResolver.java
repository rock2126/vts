/*
 *      Copyright (c) 2018-2028, DreamLu All rights reserved.
 *
 *  Redistribution and use in source and binary forms, with or without
 *  modification, are permitted provided that the following conditions are met:
 *
 *  Redistributions of source code must retain the above copyright notice,
 *  this list of conditions and the following disclaimer.
 *  Redistributions in binary form must reproduce the above copyright
 *  notice, this list of conditions and the following disclaimer in the
 *  documentation and/or other materials provided with the distribution.
 *  Neither the name of the dreamlu.net developer nor the names of its
 *  contributors may be used to endorse or promote products derived from
 *  this software without specific prior written permission.
 *  Author: DreamLu 卢春梦 (596392912@qq.com)
 */

package org.springblade.core.data.crypto.core;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.data.crypto.bean.CryptoInfoBean;
import org.springblade.core.data.crypto.config.ApiCryptoProperties;
import org.springblade.core.data.crypto.enums.CryptoType;
import org.springblade.core.data.crypto.exception.DecryptBodyFailException;
import org.springblade.core.data.crypto.util.ApiCryptoUtil;
import org.springblade.core.tool.jackson.JsonUtil;
import org.springblade.core.tool.utils.Charsets;
import org.springblade.core.tool.utils.StringUtil;
import org.springframework.core.MethodParameter;
import org.springframework.lang.Nullable;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

import javax.servlet.http.HttpServletRequest;
import java.lang.reflect.Parameter;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * param 参数 解析
 *
 * @author L.cm
 */
@RequiredArgsConstructor
@Slf4j
public class ApiDecryptParamResolver implements HandlerMethodArgumentResolver {

	private final ApiCryptoProperties properties;

	private static final AntPathMatcher PATH_MATCHER = new AntPathMatcher();

	private final Map<String, Boolean> urlMatchCache = new ConcurrentHashMap<>(64);

	@Override
	public boolean supportsParameter(MethodParameter parameter) {
		HttpServletRequest request = getCurrentRequest();
		String requestUri = request.getRequestURI();
		// 检查 URL 是否在加密列表中
		return urlMatchCache.computeIfAbsent(requestUri, uri ->
			properties.getEncryptUrls().stream()
				.anyMatch(pattern -> PATH_MATCHER.match(pattern, uri))
		);
	}

	@Nullable
	@Override
	public Object resolveArgument(MethodParameter methodParameter, ModelAndViewContainer mavContainer,
								  NativeWebRequest webRequest, WebDataBinderFactory binderFactory) {
		Parameter parameter = methodParameter.getParameter();
		String text = webRequest.getParameter(properties.getParamName());
		if (StringUtil.isBlank(text)) {
			return null;
		}
		HttpServletRequest request = getCurrentRequest();
		if (request == null) {
			throw new DecryptBodyFailException("无法获取当前请求上下文");
		}
		try{
			CryptoInfoBean infoBean = new CryptoInfoBean(CryptoType.AES, properties.getAesKey());
			byte[] textBytes = text.getBytes(Charsets.UTF_8);
			byte[] decryptData = ApiCryptoUtil.decryptData(properties, textBytes, infoBean);
			return JsonUtil.readValue(decryptData, parameter.getType());
		}catch (DecryptBodyFailException e) {
			log.error("参数解密失败 URI: {}", request.getRequestURI(), e);
			throw new DecryptBodyFailException(e.getMessage());
		} catch (Exception e) {
			log.error("参数处理异常 URI: {}", request.getRequestURI(), e);
			throw new DecryptBodyFailException(e.getMessage());
		}
	}

	private HttpServletRequest getCurrentRequest() {
		RequestAttributes attrs = RequestContextHolder.getRequestAttributes();
		if (attrs instanceof ServletRequestAttributes) {
			return ((ServletRequestAttributes) attrs).getRequest();
		}
		return null;
	}
}
