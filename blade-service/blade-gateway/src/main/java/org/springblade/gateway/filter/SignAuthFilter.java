package org.springblade.gateway.filter;


import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.tool.utils.AesUtil;
import org.springblade.gateway.config.NacosConfig;
import org.springblade.gateway.constant.Constants;
import org.springblade.gateway.properties.AuthUrlProperties;
import org.springblade.gateway.util.AESUtils;
import org.springblade.gateway.util.SignUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.ResolvableType;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.core.io.buffer.DataBufferFactory;
import org.springframework.core.io.buffer.DataBufferUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.codec.HttpMessageReader;
import org.springframework.http.codec.multipart.Part;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpRequestDecorator;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.util.MultiValueMap;
import org.springframework.util.PathMatcher;
import org.springframework.util.StringUtils;
import org.springframework.web.reactive.function.server.HandlerStrategies;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import javax.annotation.Resource;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.TimeUnit;

@Component
@EnableConfigurationProperties(value = AuthUrlProperties.class)
@Slf4j
public class SignAuthFilter implements GlobalFilter, Ordered {
	private static final String TOKEN_KEY = "token";

	private static final String OPEN = "1";

	@Resource
	private NacosConfig nacosConfig;

	/**
	 * 过期时间
	 */
	private static final Long expireTime = 300L;

	@Resource
	private RedisTemplate redisTemplate;


	/**
	 * 请求各个微服务 不需要用户认证的URL
	 */
	@Autowired
	private AuthUrlProperties authUrlProperties;

	private static final List<HttpMessageReader<?>> MESSAGE_READERS = HandlerStrategies.withDefaults().messageReaders();

//	@Override
//	public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
//		String requestUrl = exchange.getRequest().getURI().getPath();
//		String currentUrl = requestUrl.replace("//", "/");
//		// 请求路径
//		if (!signUrl(currentUrl) || !OPEN.equals(nacosConfig.getSignOpen())) {
//			log.info("无需签名跳过, URL={}", requestUrl);
//			return chain.filter(exchange);
//		}
//		final Map<String, String> params = new HashMap<>(16);
//		MediaType mediaType = exchange.getRequest().getHeaders().getContentType();
//		final ServerHttpRequest request = exchange.getRequest();
//		String timestamp = request.getHeaders().getFirst("timestamp");
//		String sign = request.getHeaders().getFirst("sign");
//		String nonce = request.getHeaders().getFirst("nonce");
//		if (StringUtils.isEmpty(timestamp) || StringUtils.isEmpty(sign) || StringUtils.isEmpty(nonce)) {
//			throw new IllegalArgumentException("接口签名参数为空");
//		}
//		log.info("参数类型={}，请求报文={}", mediaType, JSON.toJSONString(request));
//		if (mediaType == null) {
//			return checkAuth(params, chain, exchange);
//		}
//		return DataBufferUtils.join(exchange.getRequest().getBody())
//			.flatMap(dataBuffer -> {
//				try {
//					// 提取请求体内容为字符串
//					byte[] bytes = new byte[dataBuffer.readableByteCount()];
//					dataBuffer.read(bytes); // 读取字节
//					String postBody = new String(bytes, StandardCharsets.UTF_8); // 转换为字符串
//					// 如果是加密的需要解密
//					if (AESUtils.isAESCiphertext(postBody)) {
//						postBody = AesUtil.decryptFormBase64ToString(postBody, AESUtils.secretKey);
//					}
//					// 创建一个新的请求体
//					String finalPostBody = postBody;
//					final Flux<DataBuffer> cachedFlux = Flux.defer(() -> {
//						DataBufferFactory factory = exchange.getResponse().bufferFactory();
//						return Flux.just(factory.wrap(finalPostBody.getBytes(StandardCharsets.UTF_8)));
//					});
//					final ServerHttpRequest mutatedRequest = new ServerHttpRequestDecorator(exchange.getRequest()) {
//						@Override
//						public Flux<DataBuffer> getBody() {
//							return cachedFlux;
//						}
//					};
//					final ServerWebExchange mutatedExchange = exchange.mutate().request(mutatedRequest).build();
//					return getParams(mutatedExchange, chain, params);
//				} finally {
//					// 释放 DataBuffer
//					DataBufferUtils.release(dataBuffer);
//				}
//			});
//	}


	@Override
	public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
		String requestUrl = exchange.getRequest().getURI().getPath();
		String currentUrl = requestUrl.replace("//", "/");
		// 请求路径
		if (!signUrl(currentUrl) || !OPEN.equals(nacosConfig.getSignOpen())) {
			log.info("无需签名跳过, URL={}", requestUrl);
			return chain.filter(exchange);
		}
		final Map<String, String> params = new HashMap<>(16);
		MediaType mediaType = exchange.getRequest().getHeaders().getContentType();
		final ServerHttpRequest request = exchange.getRequest();
		String timestamp = request.getHeaders().getFirst("timestamp");
		String sign = request.getHeaders().getFirst("sign");
		String nonce = request.getHeaders().getFirst("nonce");
		if (StringUtils.isEmpty(timestamp) || StringUtils.isEmpty(sign) || StringUtils.isEmpty(nonce)) {
			throw new IllegalArgumentException("接口签名参数为空");
		}
		log.info("参数类型={}，请求报文={}", mediaType, JSON.toJSONString(request));
		if (mediaType == null) {
			return checkAuth(params, chain, exchange);
		}
		return DataBufferUtils.join(exchange.getRequest().getBody()).flatMap(dataBuffer -> {
			DataBufferUtils.retain(dataBuffer);
			final Flux<DataBuffer> cachedFlux = Flux.defer(() -> Flux.just(dataBuffer.slice(0, dataBuffer.readableByteCount())));
			final ServerHttpRequest mutatedRequest = new ServerHttpRequestDecorator(exchange.getRequest()) {
				@Override
				public Flux<DataBuffer> getBody() {
					return cachedFlux;
				}
			};
			final ServerWebExchange mutatedExchange = exchange.mutate().request(mutatedRequest).build();
			return getParams(mutatedExchange, chain, params).doFinally(signalType -> {
				DataBufferUtils.release(dataBuffer);
			});
		});
	}


	/**
	 * 获取APP输入参数
	 *
	 * @param exchange
	 * @param chain
	 * @param params
	 * @return
	 */
	private Mono<Void> getParams(ServerWebExchange exchange, GatewayFilterChain chain, Map<String, String> params) {
		final HttpHeaders headers = exchange.getRequest().getHeaders();
		if (headers.getContentLength() == 0) {
			return chain.filter(exchange);
		}
		final ResolvableType resolvableType;
		final MediaType mediaType = headers.getContentType();
		if (MediaType.MULTIPART_FORM_DATA.isCompatibleWith(mediaType)) {
			resolvableType = ResolvableType.forClassWithGenerics(MultiValueMap.class, String.class, Part.class);
		} else {
			resolvableType = ResolvableType.forClass(String.class);
		}
//		String requestUrl = exchange.getRequest().getURI().getPath();
//		String currentUrl = requestUrl.replace("//", "/");
//		if (fileSkip(currentUrl)) {
//			return checkAuth(params, chain, exchange);
//		}
		return MESSAGE_READERS.stream().filter(reader -> reader.canRead(resolvableType, mediaType)).findFirst()
			.orElseThrow(() -> new IllegalStateException("no suitable HttpMessageReader")).readMono(resolvableType, exchange.getRequest(), Collections.emptyMap()).flatMap(resolvedBody -> {
				String postBody = (String) resolvedBody;
				if (AESUtils.isAESCiphertext(postBody)) {
					postBody = AesUtil.decryptFormBase64ToString(postBody, AESUtils.secretKey);
				}
				Map<String, String> methodParams = new HashMap<>(16);
				if (resolvedBody instanceof MultiValueMap) {
					//存储form-data数据
					saveFormData(postBody, methodParams);
				} else {
					//存储json及x-www-form-urlencoded参数类型
					saveJsonXForm(postBody, methodParams, params, mediaType);
				}
				//处理form-data参数类型
				if (MediaType.MULTIPART_FORM_DATA.isCompatibleWith(mediaType)) {
					String body = sort(methodParams);
					params.put("postBody", body);
				}
				return checkAuth(params, chain, exchange);
			});

	}

	private void saveJsonXForm(String postBody, Map<String, String> methodParams, Map<String, String> params, MediaType mediaType) {
		//如果AES密文加密了是TEXT
		if (MediaType.TEXT_PLAIN.isCompatibleWith(mediaType)||MediaType.APPLICATION_JSON.isCompatibleWith(mediaType)) {
			//处理json数据类型排序
			StringBuilder stringBuilder = new StringBuilder();
			Map<String, String> sortParams = JSON.parseObject(postBody, TreeMap.class);
			for (Map.Entry<String, String> entry : sortParams.entrySet()) {
				String key = entry.getKey();
				Object value = entry.getValue();
				if (!StringUtils.isEmpty(key) && !StringUtils.isEmpty(value)) {
					stringBuilder.append("&").append(key).append("=");
					if (!StringUtils.isEmpty(value)) {
						stringBuilder.append(value);
					}
				}
			}
			params.put("postBody", stringBuilder.toString().replaceFirst("&", ""));
		} else if (MediaType.APPLICATION_FORM_URLENCODED.isCompatibleWith(mediaType)) {
			//处理x-www-form-urlencoded参数类型
			String[] string = postBody.split("&");
			for (int i = 0; i < string.length; i++) {
				String keyvalue = string[i];
				String[] keyvalueStr = keyvalue.split("=");
				methodParams.put(keyvalueStr[0], keyvalueStr[1]);
			}
			String body = sort(methodParams);
			params.put("postBody", body);
		}
	}

	private void saveFormData(Object resolvedBody, Map<String, String> methodParams) {
		log.info("获取formdata");
		MultiValueMap<String, Object> map = (MultiValueMap) resolvedBody;
		map.keySet().forEach(key -> {
			Object obj = map.get(key);
			List<Object> list = (List<Object>) obj;
			for (Object object : list) {
				if (object.getClass().toString().equals(Constants.PART_CLASS_PATH)) {
					continue;
				}
				Field[] fields = object.getClass().getDeclaredFields();
				for (Field field : fields) {
					field.setAccessible(true);
					try {
						methodParams.put(key, field.get(object) + "");
					} catch (IllegalAccessException e) {
						log.error(e.getMessage());
					}
				}
			}
		});
	}

	/**
	 * 表单参数按字母排序
	 *
	 * @param paramMap
	 * @return
	 */
	private String sort(Map<String, String> paramMap) {
		StringBuffer param = new StringBuffer();
		param.append("");
		Map<String, String> sortParams = new TreeMap<String, String>(paramMap);
		for (Map.Entry<String, String> entry : sortParams.entrySet()) {
			String key = entry.getKey();
			String value = entry.getValue();
			if (!StringUtils.isEmpty(value)) {
				param.append("&").append(key).append("=").append(value);
			}
		}
		String urlParam = param.toString().replaceFirst("&", "");
		return urlParam;
	}

	/**
	 * 空参数不参与签名
	 * address=111&baseOrderAmount=222& 只有业务参数参与排序 时间timestamp=23243294732&随机数nonce=xxxx&appKey=sd97329432479324732
	 *
	 * md5(
	 * address=111&baseOrderAmount=222&时间CUO&随机数nonce=xxxx&appkey=sd97329432479324732
	 * )
	 */

	/**
	 * 鉴权
	 *
	 * @param params
	 * @param chain
	 * @return
	 */
	public Mono<Void> checkAuth(Map<String, String> params, GatewayFilterChain chain, ServerWebExchange exchange) {
		sign(params, chain, exchange);
		return chain.filter(exchange);
	}

	private boolean fileSkip(String currentUrl) {
		PathMatcher pathMatcher = new AntPathMatcher();
		if (pathMatcher.match(Constants.FILE_UP_URL, currentUrl)) {
			return true;
		}
		return false;
	}


	/**
	 * 接口验签
	 *
	 * @param params
	 * @param chain
	 * @param exchange
	 */
	private void sign(Map<String, String> params, GatewayFilterChain chain, ServerWebExchange exchange) {
		ServerHttpRequest request = exchange.getRequest();
		String token = request.getHeaders().getFirst(TOKEN_KEY);
		String timestamp = request.getHeaders().getFirst("timestamp");
		String sign = request.getHeaders().getFirst("sign");
		//随机数
		String nonce = request.getHeaders().getFirst("nonce");
		//处理URL的参数
		MediaType mediaType = request.getHeaders().getContentType();
		if (null == mediaType) {
			MultiValueMap<String, String> multiValueMap = request.getQueryParams();
			Map<String, String> map = multiValueMap.toSingleValueMap();
			if (null != map) {
				String sortBody = sort(map);
				params.put("postBody", sortBody);
			}
		}
		params.put("nonce", nonce);
		params.put("timestamp", timestamp);
		params.put("sign", sign);
		log.info("参数类型={},签名参数={}", mediaType, JSON.toJSON(params));
		boolean result = SignUtils.checkSign(params, nacosConfig.getPrivateKey());
		if (!result) {
			log.info("非法请求,参数={}", JSON.toJSON(params));
			//throw new IllegalArgumentException("非法请求，验证失败");
		}
		checkoutNonStr(params.get("nonce"));
	}


	/**
	 * 设置执行级别
	 *
	 * @return
	 */
	@Override
	public int getOrder() {
		return Ordered.HIGHEST_PRECEDENCE;
	}

	private boolean signUrl(String reqUrl) {
		PathMatcher pathMatcher = new AntPathMatcher();
		if (authUrlProperties.getSignUrls().contains(reqUrl)) {
			return true;
		}
		return false;
	}


	private void checkoutNonStr(String nonce) {
		String key = Constants.REQUEST_ID_KEY + nonce;
		boolean isSet = redisTemplate.opsForValue().setIfAbsent(key, "1", 14 * 3600, TimeUnit.SECONDS);
		if (!isSet) {
			//throw new IllegalArgumentException("请勿重复提交");
		}
	}

}
