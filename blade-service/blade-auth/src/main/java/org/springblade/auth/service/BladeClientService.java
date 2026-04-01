package org.springblade.auth.service;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springblade.auth.constant.AuthConstant;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 客户端信息服务（读取 blade_client 表）
 */
@Slf4j
@Service
@AllArgsConstructor
public class BladeClientService {

	private final DataSource dataSource;

	/**
	 * 根据 clientId 加载客户端（返回原始 record map）
	 */
	public Map<String, Object> loadClientById(String clientId) {
		try {
			JdbcTemplate jdbc = new JdbcTemplate(dataSource);
			List<Map<String, Object>> rows = jdbc.queryForList(AuthConstant.DEFAULT_SELECT_STATEMENT, clientId);
			if (rows.isEmpty()) return null;
			return rows.get(0);
		} catch (Exception e) {
			log.warn("Failed to load client [{}]: {}", clientId, e.getMessage());
			return null;
		}
	}

	/**
	 * 校验客户端凭证（clientId + clientSecret）
	 * blade_client 中 client_secret 为明文，SQL 拼接了 {noop} 前缀。
	 * 这里直接明文比对即可。
	 */
	public Map<String, Object> authenticate(String clientId, String clientSecret) {
		Map<String, Object> client = loadClientById(clientId);
		if (client == null) return null;
		// client_secret 字段已被 SQL concat 了 '{noop}' 前缀，取 stored 原始值对比
		String stored = (String) client.get("client_secret");
		// stored 形如 "{noop}saber_secret"，去掉前缀 "{noop}" 后与传入值比对
		String raw = stored != null && stored.startsWith("{noop}") ? stored.substring(6) : stored;
		if (!clientSecret.equals(raw)) return null;
		return client;
	}

	/** 获取 access token 有效期（秒） */
	public int getAccessTokenValidity(Map<String, Object> client) {
		Object v = client.get("access_token_validity");
		if (v instanceof Number n) return n.intValue();
		return 3600;
	}

	/** 获取 refresh token 有效期（秒） */
	public int getRefreshTokenValidity(Map<String, Object> client) {
		Object v = client.get("refresh_token_validity");
		if (v instanceof Number n) return n.intValue();
		return 604800;
	}

	/** 获取授权 scope */
	public String getScope(Map<String, Object> client) {
		Object s = client.get("scope");
		return s != null ? s.toString() : "all";
	}

	/** 获取支持的 grant types */
	public Set<String> getAuthorizedGrantTypes(Map<String, Object> client) {
		Object v = client.get("authorized_grant_types");
		if (v == null) return new HashSet<>();
		return new HashSet<>(Arrays.asList(v.toString().split(",")));
	}
}
