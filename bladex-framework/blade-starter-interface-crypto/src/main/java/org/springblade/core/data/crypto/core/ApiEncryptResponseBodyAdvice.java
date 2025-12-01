package org.springblade.core.data.crypto.core;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.data.crypto.bean.CryptoInfoBean;
import org.springblade.core.data.crypto.config.ApiCryptoProperties;
import org.springblade.core.data.crypto.exception.EncryptBodyFailException;
import org.springblade.core.data.crypto.util.ApiCryptoUtil;
import org.springblade.core.tool.jackson.JsonUtil;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.MethodParameter;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.MediaType;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.lang.NonNull;
import org.springframework.lang.Nullable;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;


/**
 * 响应数据的加密处理<br>
 * 本类只对控制器参数中含有<strong>{@link org.springframework.web.bind.annotation.ResponseBody}</strong>
 * 或者控制类上含有<strong>{@link org.springframework.web.bind.annotation.RestController}</strong>
 * 以及package为<strong><code>org.springblade.core.api.signature.annotation.encrypt</code></strong>下的注解有效
 *
 * @author licoy.cn, L.cm
 * @see ResponseBodyAdvice
 */
@Slf4j
@Order(Ordered.HIGHEST_PRECEDENCE)
@AutoConfiguration
@ControllerAdvice
@ConditionalOnProperty(value = ApiCryptoProperties.PREFIX + ".enabled", havingValue = "true", matchIfMissing = true)
@RequiredArgsConstructor
public class ApiEncryptResponseBodyAdvice implements ResponseBodyAdvice<Object> {
	private final ApiCryptoProperties properties;

	private static final AntPathMatcher PATH_MATCHER = new AntPathMatcher();

	private final Map<String, Boolean> urlMatchCache = new ConcurrentHashMap<>(64);
	@Override
	public boolean supports(MethodParameter returnType, @NonNull Class converterType) {
		HttpServletRequest request = getCurrentRequest();
		// 根据配置的URI列表判断是否需要加密
		String requestUri = request.getRequestURI();
		return urlMatchCache.computeIfAbsent(requestUri, uri ->
			properties.getEncryptUrls().stream()
				.anyMatch(pattern -> PATH_MATCHER.match(pattern, uri))
		);
	}

	@Nullable
	@Override
	public Object beforeBodyWrite(Object body, @NonNull MethodParameter returnType, @NonNull MediaType selectedContentType,
								  @NonNull Class selectedConverterType, @NonNull ServerHttpRequest request, @NonNull ServerHttpResponse response) {
		if (body == null) {
			return null;
		}
		response.getHeaders().setContentType(MediaType.TEXT_PLAIN);
		CryptoInfoBean cryptoInfoBean = ApiCryptoUtil.getEncryptInfo(properties);
		if (cryptoInfoBean != null) {
			byte[] bodyJsonBytes = JsonUtil.toJsonAsBytes(body);
			return ApiCryptoUtil.encryptData(properties, bodyJsonBytes, cryptoInfoBean);
		}
		throw new EncryptBodyFailException();
	}
	private HttpServletRequest getCurrentRequest() {
		RequestAttributes attrs = RequestContextHolder.getRequestAttributes();
		if (attrs instanceof ServletRequestAttributes) {
			return ((ServletRequestAttributes) attrs).getRequest();
		}
		return null;
	}


}
