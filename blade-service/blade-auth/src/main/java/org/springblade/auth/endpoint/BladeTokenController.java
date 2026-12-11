package org.springblade.auth.endpoint;

import io.jsonwebtoken.Jwts;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.zhyd.oauth.model.AuthCallback;
import me.zhyd.oauth.model.AuthResponse;
import me.zhyd.oauth.model.AuthUser;
import me.zhyd.oauth.request.AuthRequest;
import org.springblade.auth.constant.AuthConstant;
import org.springblade.auth.service.BladeClientService;
import org.springblade.auth.service.BladeUserDetails;
import org.springblade.auth.service.BladeUserDetailsServiceImpl;
import org.springblade.auth.utils.TokenUtil;
import org.springblade.common.cache.CacheNames;
import org.springblade.core.jwt.JwtUtil;
import org.springblade.core.jwt.props.JwtProperties;
import org.springblade.core.redis.cache.BladeRedis;
import org.springblade.core.social.props.SocialProperties;
import org.springblade.core.social.utils.SocialUtil;
import org.springblade.core.tenant.annotation.NonDS;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.support.Kv;
import org.springblade.core.tool.utils.BeanUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.StringUtil;
import org.springblade.core.tool.utils.WebUtil;
import org.springblade.system.entity.User;
import org.springblade.system.entity.UserInfo;
import org.springblade.system.entity.UserOauth;
import org.springblade.system.feign.IUserClient;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Date;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * 自定义 Token 颁发端点（替代 spring-security-oauth2 的 /oauth/token）
 * 支持 grant_type: captcha / social / refresh_token / password
 */
@NonDS
@Slf4j
@RestController
@AllArgsConstructor
@Tag(name = "Token颁发接口")
public class BladeTokenController {

	private static final String GRANT_CAPTCHA = "captcha";
	private static final String GRANT_SOCIAL = "social";
	private static final String GRANT_REFRESH = "refresh_token";
	private static final String GRANT_PASSWORD = "password";
	private static final int AUTH_SUCCESS_CODE = 2000;
	private static final String TWO_FACTOR_PENDING_KEY_PREFIX = "blade:token:2fa:pending:";
	private static final String TWO_FACTOR_REFRESH_LINK_PREFIX = "blade:token:2fa:refresh-link:";

	private final BladeClientService bladeClientService;
	private final BladeUserDetailsServiceImpl userDetailsService;
	private final BladeRedis bladeRedis;
	private final IUserClient userClient;
	private final SocialProperties socialProperties;
	private final JwtProperties jwtProperties;

	@PostMapping("/oauth/token")
	@Operation(summary = "Token颁发", description = "grant_type: captcha / social / refresh_token / password")
	public Kv token(HttpServletRequest request,
					@RequestParam("grant_type") String grantType,
					@RequestParam(value = "username", required = false) String username,
					@RequestParam(value = "password", required = false) String password,
					@RequestParam(value = "refresh_token", required = false) String refreshToken,
					@RequestParam(value = "source", required = false) String source,
					@RequestParam(value = "code", required = false) String code,
					@RequestParam(value = "state", required = false) String state) {

		// 1. 从 Basic Auth 头获取 client 凭证
		Map<String, Object> client = authenticateClient(request);

		// 2. 按 grant type 处理
		return switch (grantType) {
			case GRANT_CAPTCHA -> handleCaptchaGrant(request, client, username, password);
			case GRANT_PASSWORD -> handlePasswordGrant(request, client, username, password);
			case GRANT_SOCIAL -> handleSocialGrant(request, client, source, code, state);
			case GRANT_REFRESH -> handleRefreshGrant(request, client, refreshToken);
			default -> throw new BadCredentialsException("Unsupported grant_type: " + grantType);
		};
	}

	// --------------------------------------------------
	// grant type handlers
	// --------------------------------------------------

	private Kv handleCaptchaGrant(HttpServletRequest request, Map<String, Object> client,
								  String username, String password) {
		// 校验验证码
		String captchaKey = request.getHeader(TokenUtil.CAPTCHA_HEADER_KEY);
		String captchaCode = request.getHeader(TokenUtil.CAPTCHA_HEADER_CODE);
		String redisCode = bladeRedis.get(CacheNames.CAPTCHA_KEY + captchaKey);
		if (!StringUtil.equalsIgnoreCase(redisCode, captchaCode)) {
			throw new BadCredentialsException(TokenUtil.CAPTCHA_NOT_CORRECT);
		}
		bladeRedis.del(CacheNames.CAPTCHA_KEY + captchaKey);
		return handlePasswordGrant(request, client, username, password);
	}

	private Kv handlePasswordGrant(HttpServletRequest request, Map<String, Object> client,
								   String username, String password) {
		if (StringUtil.isBlank(username) || StringUtil.isBlank(password)) {
			throw new BadCredentialsException("username and password are required");
		}
		// 加载用户：密码校验及失败次数统计由 BladeUserDetailsServiceImpl 内部处理
		UserDetails userDetails;
		try {
			userDetails = userDetailsService.loadUserByUsername(username);
		} catch (UsernameNotFoundException e) {
				throw new BadCredentialsException(e.getMessage());
		}
		return buildTokenResponse(client, (BladeUserDetails) userDetails, getClientId(client), true);
	}

	private Kv handleSocialGrant(HttpServletRequest request, Map<String, Object> client,
								 String sourceParam, String code, String state) {
		String tenantId = Func.toStr(request.getHeader(TokenUtil.TENANT_HEADER_KEY), TokenUtil.DEFAULT_TENANT_ID);
		// 匹配别名
		String resolvedSource = socialProperties.getAlias().getOrDefault(sourceParam, sourceParam);

		AuthRequest authRequest = SocialUtil.getAuthRequest(resolvedSource, socialProperties);
		AuthCallback callback = new AuthCallback();
		callback.setCode(code);
		callback.setState(state);
		AuthResponse<?> authResponse = authRequest.login(callback);
		if (authResponse.getCode() != AUTH_SUCCESS_CODE) {
			throw new BadCredentialsException("social grant failure: " + authResponse.getMsg());
		}
		AuthUser authUser = (AuthUser) authResponse.getData();

		UserOauth userOauth = Objects.requireNonNull(BeanUtil.copy(authUser, UserOauth.class));
		userOauth.setSource(authUser.getSource());
		userOauth.setTenantId(tenantId);
		userOauth.setUuid(authUser.getUuid());

		R<UserInfo> result = userClient.userAuthInfo(userOauth);
		if (!result.isSuccess()) {
			throw new BadCredentialsException("social grant failure, feign client error");
		}
		User user = result.getData().getUser();
		if (user == null || user.getId() == null) {
			throw new BadCredentialsException("social grant failure, user is null");
		}

		BladeUserDetails bladeUserDetails = new BladeUserDetails(
				user.getId(), tenantId, result.getData().getOauthId(),
				user.getName(), user.getRealName(), user.getDeptId(), user.getPostId(),
				user.getRoleId(), Func.join(result.getData().getRoles()),
				Func.toStr(userOauth.getAvatar(), TokenUtil.DEFAULT_AVATAR),
				userOauth.getUsername(), AuthConstant.ENCRYPT + user.getPassword(),
				result.getData().getDetail(), true, true, true, true,
				AuthorityUtils.commaSeparatedStringToAuthorityList(Func.join(result.getData().getRoles())));

		return buildTokenResponse(client, bladeUserDetails, getClientId(client), false);
	}

	private Kv handleRefreshGrant(HttpServletRequest request, Map<String, Object> client, String refreshTokenStr) {
		if (StringUtil.isBlank(refreshTokenStr)) {
			throw new BadCredentialsException("refresh_token is required");
		}
		// 解析 refresh token
		var claims = JwtUtil.parseJWT(refreshTokenStr);
		if (claims == null) {
			throw new BadCredentialsException("Invalid refresh_token");
		}
		// 未完成 2FA 的 refresh token 禁止换发新令牌，防止绕过二次验证
		String refreshJti = claims.getId();
		if (StringUtil.isNotBlank(refreshJti)
				&& JwtUtil.getRedisTemplate() != null
				&& Boolean.TRUE.equals(JwtUtil.getRedisTemplate().hasKey(TWO_FACTOR_PENDING_KEY_PREFIX + refreshJti))) {
			throw new BadCredentialsException("Please complete Google Authenticator verification first");
		}
		String username = claims.getSubject();
		UserDetails userDetails;
		try {
			userDetails = userDetailsService.loadUserByUsername(username);
		} catch (UsernameNotFoundException e) {
			throw new BadCredentialsException(e.getMessage());
		}
		return buildTokenResponse(client, (BladeUserDetails) userDetails, getClientId(client), false);
	}

	// --------------------------------------------------
	// helpers
	// --------------------------------------------------

	/**
	 * 从 Authorization: Basic xxx 头中校验客户端凭证
	 */
	private Map<String, Object> authenticateClient(HttpServletRequest request) {
		String auth = request.getHeader(HttpHeaders.AUTHORIZATION);
		if (auth == null || !auth.startsWith("Basic ")) {
			throw new BadCredentialsException("Missing client credentials in Authorization header");
		}
		String decoded = new String(Base64.getDecoder().decode(auth.substring(6)), StandardCharsets.UTF_8);
		int colon = decoded.indexOf(':');
		if (colon < 0) throw new BadCredentialsException("Invalid Basic Auth header");
		String clientId = decoded.substring(0, colon);
		String clientSecret = decoded.substring(colon + 1);

		Map<String, Object> client = bladeClientService.authenticate(clientId, clientSecret);
		if (client == null) {
			throw new BadCredentialsException("Invalid client_id or client_secret");
		}
		return client;
	}

	private String getClientId(Map<String, Object> client) {
		return (String) client.get("client_id");
	}

	/**
	 * 判断该登录会话是否需要先完成 Google Authenticator 二次验证
	 */
	private boolean isTwoFactorRequired(BladeUserDetails user, String clientId, boolean checkTwoFactor) {
		if (!checkTwoFactor || user == null) {
			return false;
		}
		// 仅针对 CRM 后台用户（非 client 交易端）且已绑定谷歌验证器
		if (clientId != null && clientId.endsWith("client")) {
			return false;
		}
		if (user.getDetail() == null) {
			return false;
		}
		Object googleStatus = user.getDetail().get("googleStatus");
		return googleStatus != null && "1".equals(String.valueOf(googleStatus));
	}

	/**
	 * 构建 JWT access token + refresh token 并组装响应
	 */
	private Kv buildTokenResponse(Map<String, Object> client, BladeUserDetails user, String clientId, boolean checkTwoFactor) {
		int accessExpiresIn = bladeClientService.getAccessTokenValidity(client);
		int refreshExpiresIn = bladeClientService.getRefreshTokenValidity(client);
		String scope = bladeClientService.getScope(client);

		String accessJti = UUID.randomUUID().toString();
		String refreshJti = UUID.randomUUID().toString();
		String accessToken = buildJwt(user, clientId, accessExpiresIn, false, accessJti);
		String refreshToken = buildJwt(user, clientId, refreshExpiresIn, true, refreshJti);

		// Redis token state tracking
		if (jwtProperties.getState()) {
			String tenantId = user.getTenantId();
			String userId = Func.toStr(user.getUserId());
			JwtUtil.addAccessToken(tenantId, clientId, userId, accessToken, accessExpiresIn);
			if (jwtProperties.getSingle()) {
				JwtUtil.addRefreshToken(tenantId, clientId, userId, refreshToken, refreshExpiresIn);
			}
		}

		boolean googleAuthRequired = isTwoFactorRequired(user, clientId, checkTwoFactor);
		if (googleAuthRequired && JwtUtil.getRedisTemplate() != null) {
			String uid = Func.toStr(user.getUserId());
			JwtUtil.getRedisTemplate().opsForValue().set(TWO_FACTOR_PENDING_KEY_PREFIX + accessJti, uid, accessExpiresIn, TimeUnit.SECONDS);
			JwtUtil.getRedisTemplate().opsForValue().set(TWO_FACTOR_PENDING_KEY_PREFIX + refreshJti, uid, refreshExpiresIn, TimeUnit.SECONDS);
			JwtUtil.getRedisTemplate().opsForValue().set(TWO_FACTOR_REFRESH_LINK_PREFIX + accessJti, refreshJti, accessExpiresIn, TimeUnit.SECONDS);
		}

		return Kv.create()
				.set("access_token", accessToken)
				.set("token_type", "bearer")
				.set("refresh_token", refreshToken)
				.set("expires_in", accessExpiresIn - 1)
				.set("scope", scope)
				.set("user_id", Func.toStr(user.getUserId()))
				.set("account", user.getAccount())
				.set("tenant_id", user.getTenantId())
				.set("client_id", clientId)
				.set("role_id", Func.toStr(user.getRoleId()))
				.set("dept_id", Func.toStr(user.getDeptId()))
				.set("post_id", Func.toStr(user.getPostId()))
				.set("user_name", user.getUsername())
				.set("nick_name", user.getName())
				.set("real_name", user.getRealName())
				.set("role_name", user.getRoleName())
				.set("avatar", user.getAvatar())
				.set("detail", user.getDetail())
				.set("google_auth_required", googleAuthRequired)
				.set("license", "powered by bladex");
	}

	private String buildJwt(BladeUserDetails user, String clientId, int expiresInSeconds, boolean isRefresh, String jti) {
		Date now = new Date();
		Date expiry = new Date(now.getTime() + expiresInSeconds * 1000L);

		// tenant_id / client_id / user_id 必须同时写入 refresh token，judgeRefreshToken 依赖这三个 claims
		var builder = Jwts.builder()
				.id(jti)
				.subject(user.getUsername())
				.issuedAt(now)
				.expiration(expiry)
				.signWith(JwtUtil.getSecretKey())
				.claim("tenant_id", user.getTenantId())
				.claim("client_id", clientId)
				.claim("user_id", Func.toStr(user.getUserId()));

		if (!isRefresh) {
			// access token 额外写入 blade 标准 claims（与 BladeJwtTokenEnhancer 保持一致）
			builder
					.claim("dept_id", Func.toStr(user.getDeptId()))
					.claim("post_id", Func.toStr(user.getPostId()))
					.claim("role_id", Func.toStr(user.getRoleId()))
					.claim("oauth_id", Func.toStr(user.getOauthId()))
					.claim("account", user.getAccount())
					.claim("user_name", user.getUsername())
					.claim("nick_name", user.getName())
					.claim("real_name", user.getRealName())
					.claim("role_name", user.getRoleName())
					.claim("avatar", user.getAvatar())
					.claim("detail", user.getDetail())
					.claim("license", "powered by bladex");
		}
		return builder.compact();
	}
}
