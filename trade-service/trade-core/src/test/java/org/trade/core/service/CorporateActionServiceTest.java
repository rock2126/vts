package org.trade.core.service;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;

import static org.junit.jupiter.api.Assertions.*;

class CorporateActionServiceTest {

	@Test
	void perShareLongPositionDeductsWithholdingTaxAndAppliesFxRate() {
		var res = CorporateActionService.calculateAdjustment(
			"PER_SHARE",
			"BUY",
			new BigDecimal("2.5"),
			new BigDecimal("100"),
			new BigDecimal("0.25"),
			new BigDecimal("30"),
			new BigDecimal("1.0"),
			2
		);
		// 2.5 * 100 * 0.25 = 62.50; tax 30% = 18.75; net = 43.75
		assertEquals(0, res.grossAmount().compareTo(new BigDecimal("62.50")));
		assertEquals(0, res.taxAmount().compareTo(new BigDecimal("18.75")));
		assertEquals(0, res.taxRate().compareTo(new BigDecimal("30")));
		assertEquals(new BigDecimal("43.75"), res.adjustmentAmount());
	}

	@Test
	void perShareShortPositionDebitsFullGrossDividendWithoutTaxDeduction() {
		var res = CorporateActionService.calculateAdjustment(
			"PER_SHARE",
			"SELL",
			new BigDecimal("2"),
			new BigDecimal("100"),
			new BigDecimal("0.50"),
			new BigDecimal("30"),
			new BigDecimal("0.128"),
			2
		);
		// 2 * 100 * 0.50 = 100 HKD; short debit = -100 * 0.128 = -12.80 USD
		assertEquals(0, res.grossAmount().compareTo(new BigDecimal("100")));
		assertEquals(0, res.taxAmount().compareTo(BigDecimal.ZERO));
		assertEquals(0, res.taxRate().compareTo(BigDecimal.ZERO));
		assertEquals(new BigDecimal("-12.80"), res.adjustmentAmount());
	}

	@Test
	void perLotTemplateIgnoresContractSize() {
		var res = CorporateActionService.calculateAdjustment(
			"PER_LOT",
			"BUY",
			new BigDecimal("3"),
			new BigDecimal("100"),
			new BigDecimal("10"),
			new BigDecimal("10"),
			new BigDecimal("1"),
			2
		);
		// 3 * 10 = 30; tax 10% = 3; net = 27.00
		assertEquals(new BigDecimal("27.00"), res.adjustmentAmount());
	}

	@Test
	void convertsUtc8CutoffToDatabaseZone() {
		LocalDateTime utc8 = CorporateActionService.parseDateTime("2026-12-10 16:00:00");
		LocalDateTime shanghai = CorporateActionService.utc8ToDbLocal(utc8, ZoneId.of("Asia/Shanghai"));
		assertEquals(LocalDateTime.of(2026, 12, 10, 16, 0, 0), shanghai);
		LocalDateTime utc = CorporateActionService.utc8ToDbLocal(utc8, ZoneId.of("UTC"));
		assertEquals(LocalDateTime.of(2026, 12, 10, 8, 0, 0), utc);
	}
}
