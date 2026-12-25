package org.trade.core.utils;

import com.alibaba.fastjson.JSONObject;
import org.trade.core.entity.SymbolConfEntity;

/**
 * 服务端行情新鲜度校验工具。
 * 默认最大有效时长 15,000ms，允许未来时钟偏移 5,000ms（与前端 orderQuoteIssue 口径一致）。
 */
public final class QuoteFreshnessValidator {

	public static final long DEFAULT_MAX_QUOTE_AGE_MS = 15_000L;
	public static final long MAX_FUTURE_SKEW_MS = 5_000L;

	private QuoteFreshnessValidator() {
	}

	/**
	 * 计算有效行情窗口（毫秒）。若配置了 quotationDelay，取 {@code min(quotationDelay, maxQuoteAgeMs/1000) * 1000}；
	 * 若 quotationDelay 非正数则视为禁止成交（返回 0）。
	 */
	public static long effectiveMaxAgeMs(Integer quotationDelaySeconds, long maxQuoteAgeMs) {
		long capMs = Math.max(0L, maxQuoteAgeMs);
		if (capMs == 0L) {
			return 0L;
		}
		if (quotationDelaySeconds == null) {
			return capMs;
		}
		if (quotationDelaySeconds <= 0) {
			return 0L;
		}
		return Math.min(capMs, quotationDelaySeconds.longValue() * 1000L);
	}

	public static long effectiveMaxAgeMs(SymbolConfEntity symbolConf, long maxQuoteAgeMs) {
		return effectiveMaxAgeMs(symbolConf != null ? symbolConf.getQuotationDelay() : null, maxQuoteAgeMs);
	}

	/**
	 * 判断时间戳是否合法且未过期（[now - maxAgeMs, now + 5000ms]）。
	 */
	public static boolean isTimestampFresh(Long quoteTimestampMs, long nowMs, long maxAgeMs) {
		if (quoteTimestampMs == null || quoteTimestampMs <= 0L || maxAgeMs <= 0L) {
			return false;
		}
		if (quoteTimestampMs > nowMs + MAX_FUTURE_SKEW_MS) {
			return false;
		}
		return (nowMs - quoteTimestampMs) <= maxAgeMs;
	}

	/**
	 * 从 priceData（使用 {@code id}）或 depthJson（使用 {@code ts}）提取报价时间戳。
	 */
	public static Long extractTimestamp(JSONObject json, String... keys) {
		if (json == null || keys == null) {
			return null;
		}
		for (String key : keys) {
			Object raw = json.get(key);
			if (raw == null) {
				continue;
			}
			try {
				long parsed = raw instanceof Number n ? n.longValue() : Long.parseLong(raw.toString().trim());
				if (parsed > 0L) {
					return parsed;
				}
			} catch (NumberFormatException ignored) {
				return null;
			}
		}
		return null;
	}
}
