package org.springblade.plugin.license.annotation;

import io.jsonwebtoken.lang.Assert;
import lombok.AllArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.plugin.license.cache.LicenseCache;
import org.springblade.plugin.license.constant.AppConstant;
import org.springblade.system.entity.Tenant;
import org.springblade.system.feign.ISysClient;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 平台交易额检查
 */
@Aspect
@Configuration
@AllArgsConstructor
@Slf4j
public class PlatformTradeAmountAop {

	/** 平台月交易额 */
	public static BigDecimal platformMonthTradeAmount = BigDecimal.ZERO;

	@Pointcut("@annotation(org.springblade.plugin.license.annotation.PlatformTradeAmountCheck)")
	public void tradeAmountCheckServicePointCut() {}

	@Around(value = "tradeAmountCheckServicePointCut() && @annotation(platformTradeAmountCheck)")
	public Object logAroundService(ProceedingJoinPoint jointPoint, PlatformTradeAmountCheck platformTradeAmountCheck) throws Throwable {
		tradeLicense();
		return jointPoint.proceed();
	}

	/**
	 * 交易授权
	 */
	public static void tradeLicense() {
		// 当前交易时间是否过期
		String tradeTimeLimitStr = LicenseCache.platformSettingValueByType(AppConstant.TRADE_AUTH_KEY, AppConstant.TRADE_AUTH_TRADE_TIME_LIMIT);
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
		LocalDateTime tradeTimeLimit = LocalDateTime.parse(tradeTimeLimitStr, formatter);
		boolean tradeTimeLimitVerify = LocalDateTime.now().isBefore(tradeTimeLimit);
		if (!tradeTimeLimitVerify)  log.info("平台交易时间限制：{}, 过期：{}", tradeTimeLimitStr, tradeTimeLimitVerify);
		Assert.isTrue(tradeTimeLimitVerify, "当前授权平台交易时间过期!");

		// 当前交易额是否已达上限
		String tradeAmountLimitStr = LicenseCache.platformSettingValueByType(AppConstant.TRADE_AUTH_KEY, AppConstant.TRADE_AUTH_TRADE_AMOUNT_LIMIT);
		Assert.notNull(tradeAmountLimitStr, "获取授权交易额限制失败！");
		BigDecimal tradeAmountLimit = new BigDecimal(tradeAmountLimitStr);
		boolean tradeAmountLimitVerify = platformMonthTradeAmount.compareTo(tradeAmountLimit) <= 0;
		if (!tradeAmountLimitVerify) log.info("当前月交易额：{}, 平台交易额限制：{}, 超出限制：{}", platformMonthTradeAmount, tradeAmountLimitStr, tradeAmountLimitVerify);
		Assert.isTrue(tradeAmountLimitVerify, "当前授权平台月交易额超出限制!");
	}

}

