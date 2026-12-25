package org.trade.core.job;

import io.jsonwebtoken.lang.Assert;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.trade.core.service.ITradeRecordsService;
import org.trade.core.vo.CollectTradeAmountVO;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.TemporalAdjusters;
import java.util.concurrent.atomic.AtomicReference;

/**
 * 每天晚上0点 统计月交易额
 */
@Slf4j
@Component
public class CollectMonthTradeAmountCron {

	private static final String PLATFORM_TRADE_AMOUNT_AOP_CLASS =
		"org.springblade.plugin.license.annotation.PlatformTradeAmountAop";
	private static final DateTimeFormatter LICENSE_TIME_FORMATTER =
		DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
	private static final AtomicReference<BigDecimal> PLATFORM_MONTH_TRADE_AMOUNT =
		new AtomicReference<>(BigDecimal.ZERO);

	@Autowired
	private ITradeRecordsService tradeRecordsService;

	@Value("${vts.license.enabled:false}")
	private boolean licenseEnabled;

	/**
	 * 统计月交易额
	 */
	@Scheduled(cron = "1 0 0 * * ? ")
	public void collectMonthTradeAmount() {
		if (!licenseEnabled) {
			return;
		}
		refreshMonthTradeAmount(tradeRecordsService);
	}

	/**
	 * 刷新当前月交易额缓存（并同步至 PlatformTradeAmountAop，如其在 classpath 中）
	 */
	public static BigDecimal refreshMonthTradeAmount(ITradeRecordsService tradeRecordsService) {
		LocalDateTime now = LocalDateTime.now();
		LocalDateTime firstMonth = LocalDateTime.of(
			now.toLocalDate().with(TemporalAdjusters.firstDayOfMonth()), LocalTime.MIN);
		CollectTradeAmountVO collectTradeAmountVO = tradeRecordsService.collectTradeAmount(firstMonth, now);
		BigDecimal tradeAmount = (collectTradeAmountVO != null && collectTradeAmountVO.getTradeAmount() != null)
			? collectTradeAmountVO.getTradeAmount()
			: BigDecimal.ZERO;
		updatePlatformMonthTradeAmount(tradeAmount);
		log.info("月交易额: {}", tradeAmount.toPlainString());
		return tradeAmount;
	}

	public static BigDecimal getPlatformMonthTradeAmount() {
		return PLATFORM_MONTH_TRADE_AMOUNT.get();
	}

	public static void updatePlatformMonthTradeAmount(BigDecimal tradeAmount) {
		BigDecimal normalized = tradeAmount != null ? tradeAmount : BigDecimal.ZERO;
		PLATFORM_MONTH_TRADE_AMOUNT.set(normalized);
		syncExternalAopTradeAmount(normalized);
	}

	/**
	 * 校验平台交易授权（优先调用 PlatformTradeAmountAop.tradeLicense，否则按配置限制校验）
	 */
	public static void verifyTradeLicense(String tradeTimeLimitStr, String tradeAmountLimitStr) {
		if (invokeExternalTradeLicenseIfPresent()) {
			return;
		}
		Assert.isTrue(tradeTimeLimitStr != null && !tradeTimeLimitStr.isBlank(), "获取授权交易时间限制失败！");
		LocalDateTime tradeTimeLimit;
		try {
			tradeTimeLimit = LocalDateTime.parse(tradeTimeLimitStr.trim(), LICENSE_TIME_FORMATTER);
		} catch (DateTimeParseException e) {
			throw new IllegalArgumentException("授权交易时间限制格式错误！", e);
		}
		boolean tradeTimeLimitVerify = LocalDateTime.now().isBefore(tradeTimeLimit);
		if (!tradeTimeLimitVerify) {
			log.info("平台交易时间限制：{}, 过期：{}", tradeTimeLimitStr, true);
		}
		Assert.isTrue(tradeTimeLimitVerify, "当前授权平台交易时间过期!");

		Assert.isTrue(tradeAmountLimitStr != null && !tradeAmountLimitStr.isBlank(), "获取授权交易额限制失败！");
		BigDecimal tradeAmountLimit;
		try {
			tradeAmountLimit = new BigDecimal(tradeAmountLimitStr.trim());
		} catch (NumberFormatException e) {
			throw new IllegalArgumentException("获取授权交易额限制失败！", e);
		}
		BigDecimal currentMonthTradeAmount = getPlatformMonthTradeAmount();
		boolean tradeAmountLimitVerify = currentMonthTradeAmount.compareTo(tradeAmountLimit) <= 0;
		if (!tradeAmountLimitVerify) {
			log.info("当前月交易额：{}, 平台交易额限制：{}, 超出限制：{}",
				currentMonthTradeAmount.toPlainString(), tradeAmountLimitStr, true);
		}
		Assert.isTrue(tradeAmountLimitVerify, "当前授权平台月交易额超出限制!");
	}

	private static void syncExternalAopTradeAmount(BigDecimal tradeAmount) {
		try {
			Class<?> aopClass = Class.forName(PLATFORM_TRADE_AMOUNT_AOP_CLASS);
			Field field = aopClass.getField("platformMonthTradeAmount");
			field.set(null, tradeAmount);
		} catch (ClassNotFoundException ignored) {
			// blade-license-api is optional on trade-core classpath
		} catch (ReflectiveOperationException e) {
			log.debug("Unable to sync platformMonthTradeAmount to PlatformTradeAmountAop: {}", e.getMessage());
		}
	}

	private static boolean invokeExternalTradeLicenseIfPresent() {
		try {
			Class<?> aopClass = Class.forName(PLATFORM_TRADE_AMOUNT_AOP_CLASS);
			Method method = aopClass.getMethod("tradeLicense");
			method.invoke(null);
			return true;
		} catch (ClassNotFoundException ignored) {
			return false;
		} catch (InvocationTargetException e) {
			Throwable target = e.getTargetException();
			if (target instanceof RuntimeException runtimeException) {
				throw runtimeException;
			}
			throw new IllegalStateException("License verification failed", target);
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException("Unable to invoke PlatformTradeAmountAop.tradeLicense", e);
		}
	}

	void setLicenseEnabled(boolean licenseEnabled) {
		this.licenseEnabled = licenseEnabled;
	}

	void setTradeRecordsService(ITradeRecordsService tradeRecordsService) {
		this.tradeRecordsService = tradeRecordsService;
	}
}
