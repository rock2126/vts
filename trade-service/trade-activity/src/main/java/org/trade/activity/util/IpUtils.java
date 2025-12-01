package org.trade.activity.util;

import javax.servlet.http.HttpServletRequest;

public class IpUtils {
	/**
	 * 获取客户端真实IP地址
	 * @param request HttpServletRequest对象
	 * @return 真实IP或空字符串（若无法获取）
	 */
	public static String getClientIp(HttpServletRequest request) {
		// 1. 检查反向代理头（按优先级排序）
		String[] headers = {
			"X-Forwarded-For",   // 标准代理头（如Nginx、Cloudflare）
			"Proxy-Client-IP",    // Apache代理
			"WL-Proxy-Client-IP", // WebLogic
			"HTTP_CLIENT_IP",     // 部分场景
			"HTTP_X_FORWARDED_FOR"
		};
		String ip = null;
		for (String header : headers) {
			ip = request.getHeader(header);
			if (ip != null && ip.length() != 0 && !"unknown".equalsIgnoreCase(ip)) {
				break;
			}
		}
		// 2. 处理X-Forwarded-For多级代理的情况
		if (ip != null && ip.contains(",")) {
			ip = ip.split(",")[0].trim(); // 取第一个IP
		}
		// 3. 回退到remoteAddr
		if (ip == null || ip.isEmpty()) {
			ip = request.getRemoteAddr();
		}
		return "0:0:0:0:0:0:0:1".equals(ip) ? "127.0.0.1" : ip;
	}
}
