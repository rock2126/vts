package org.trade.core.service;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.util.Assert;
import org.springframework.util.StringUtils;
import org.trade.core.enums.MoneyRecordsType;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Corporate action (cash dividend) lifecycle: event management, UTC+8 position snapshot,
 * review workflow, and idempotent account balance adjustments.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CorporateActionService {

	private static final DateTimeFormatter DT_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
	private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
	private static final ZoneOffset BUSINESS_OFFSET = ZoneOffset.ofHours(8);
	private static final Set<String> VALID_SYMBOL_TYPES = Set.of("STOCK", "STOCK_INDEX", "STOCK_ETF");
	private static final Set<String> VALID_TEMPLATES = Set.of("PER_SHARE", "PER_LOT");
	private static final BigDecimal HUNDRED = new BigDecimal("100");

	private final JdbcTemplate jdbc;
	private final IAccountService accountService;
	private final PlatformTransactionManager transactionManager;

	public record EventRequest(
		Long id,
		String eventType,
		String eventName,
		String serverName,
		String symbolType,
		String symbol,
		String calcTemplate,
		String exDividendDate,
		String positionCutoffTime,
		String dividendCurrency,
		String accountCurrency,
		Integer currencyPrecision,
		BigDecimal exchangeRate,
		BigDecimal dividendAmount,
		BigDecimal longTaxRate
	) {}

	public record ReviewRequest(String remark) {}

	public record ExecuteRequest(List<Long> adjustmentIds, Long eventId) {}

	public record CalcResult(BigDecimal grossAmount, BigDecimal taxAmount, BigDecimal taxRate, BigDecimal adjustmentAmount) {}

	public record PageResult(List<Map<String, Object>> records, long total, long current, long size) {}

	public record ExecuteSummary(int total, int succeeded, int skipped, int failed, List<String> errors) {}

	public List<Map<String, Object>> listSymbols(String symbolType) {
		StringBuilder sql = new StringBuilder(
			"SELECT s.id, s.symbol, s.alias, s.classify, "
				+ "COALESCE(c.contract_size, 1) AS contractSize, "
				+ "COALESCE(NULLIF(c.profit_currency, ''), NULLIF(c.prepayment_currency, ''), 'USD') AS currency "
				+ "FROM trade_symbols s "
				+ "LEFT JOIN trade_symbol_conf c ON c.id = s.symbol_conf_id "
				+ "WHERE s.is_deleted = 0 "
		);
		List<Object> args = new ArrayList<>();
		if ("STOCK".equals(symbolType) || "STOCK_ETF".equals(symbolType)) {
			sql.append("AND s.classify = ? ");
			args.add("50");
		} else if ("STOCK_INDEX".equals(symbolType)) {
			sql.append("AND s.classify = ? ");
			args.add("40");
		} else {
			sql.append("AND s.classify IN ('40', '50') ");
		}
		sql.append("ORDER BY s.sort_num ASC, s.symbol ASC");
		return jdbc.queryForList(sql.toString(), args.toArray());
	}

	public PageResult pageEvents(String eventName, String symbolType, String status, long current, long size) {
		long page = Math.max(1, current);
		long pageSize = Math.min(100, Math.max(1, size));
		StringBuilder where = new StringBuilder("WHERE is_deleted = 0 ");
		List<Object> args = new ArrayList<>();
		if (StringUtils.hasText(eventName)) {
			where.append("AND event_name LIKE ? ");
			args.add("%" + eventName.trim() + "%");
		}
		if (StringUtils.hasText(symbolType)) {
			where.append("AND symbol_type = ? ");
			args.add(symbolType.trim());
		}
		if (StringUtils.hasText(status)) {
			where.append("AND status = ? ");
			args.add(status.trim());
		}

		Long total = jdbc.queryForObject("SELECT COUNT(*) FROM trade_corporate_action_event " + where, Long.class, args.toArray());
		long totalCount = total == null ? 0L : total;

		List<Object> pageArgs = new ArrayList<>(args);
		pageArgs.add(pageSize);
		pageArgs.add((page - 1) * pageSize);

		List<Map<String, Object>> rows = jdbc.queryForList(
			"SELECT id, event_type AS eventType, event_name AS eventName, server_name AS serverName, "
				+ "symbol_type AS symbolType, symbol, calc_template AS calcTemplate, "
				+ "DATE_FORMAT(ex_dividend_date, '%Y-%m-%d') AS exDividendDate, "
				+ "DATE_FORMAT(position_cutoff_time, '%Y-%m-%d %H:%i:%s') AS positionCutoffTime, "
				+ "dividend_currency AS dividendCurrency, account_currency AS accountCurrency, "
				+ "currency_precision AS currencyPrecision, exchange_rate AS exchangeRate, "
				+ "dividend_amount AS dividendAmount, long_tax_rate AS longTaxRate, "
				+ "status, snapshot_count AS snapshotCount, "
				+ "DATE_FORMAT(snapshot_time, '%Y-%m-%d %H:%i:%s') AS snapshotTime, "
				+ "review_remark AS reviewRemark, reviewed_by AS reviewedBy, "
				+ "DATE_FORMAT(reviewed_at, '%Y-%m-%d %H:%i:%s') AS reviewedAt, "
				+ "create_user AS createUser, "
				+ "DATE_FORMAT(create_time, '%Y-%m-%d %H:%i:%s') AS createTime "
				+ "FROM trade_corporate_action_event "
				+ where
				+ "ORDER BY id DESC LIMIT ? OFFSET ?",
			pageArgs.toArray()
		);
		for (Map<String, Object> row : rows) {
			row.put("id", String.valueOf(row.get("id")));
		}
		return new PageResult(rows, totalCount, page, pageSize);
	}

	@Transactional(rollbackFor = Exception.class)
	public Map<String, Object> saveEvent(EventRequest req, String operator) {
		validateEventRequest(req);
		String eventType = StringUtils.hasText(req.eventType()) ? req.eventType().trim() : "CASH_DIVIDEND";
		String serverName = StringUtils.hasText(req.serverName()) ? req.serverName().trim() : "VTS";
		String symbol = req.symbol().trim();
		String dividendCurrency = req.dividendCurrency().trim().toUpperCase(Locale.ROOT);
		String accountCurrency = req.accountCurrency().trim().toUpperCase(Locale.ROOT);
		LocalDate exDate = LocalDate.parse(req.exDividendDate().trim(), DATE_FORMAT);
		LocalDateTime cutoffTime = parseDateTime(req.positionCutoffTime().trim());
		int precision = req.currencyPrecision() == null ? 2 : req.currencyPrecision();
		BigDecimal rate = dividendCurrency.equals(accountCurrency) && req.exchangeRate() == null
			? BigDecimal.ONE : req.exchangeRate();

		Long eventId = req.id();
		if (eventId == null) {
			eventId = IdWorker.getId();
			jdbc.update(
				"INSERT INTO trade_corporate_action_event ("
					+ "id, event_type, event_name, server_name, symbol_type, symbol, calc_template, "
					+ "ex_dividend_date, position_cutoff_time, dividend_currency, account_currency, "
					+ "currency_precision, exchange_rate, dividend_amount, long_tax_rate, status, create_user, create_time"
					+ ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'DRAFT', ?, ?)",
				eventId, eventType, req.eventName().trim(), serverName, req.symbolType().trim(), symbol,
				req.calcTemplate().trim(), exDate, Timestamp.valueOf(cutoffTime),
				dividendCurrency, accountCurrency, precision, rate,
				req.dividendAmount(), req.longTaxRate(), operator, Timestamp.valueOf(businessNow())
			);
		} else {
			Map<String, Object> existing = loadEventForUpdate(eventId);
			String status = String.valueOf(existing.get("status"));
			Assert.isTrue("DRAFT".equals(status) || "REJECTED".equals(status), "仅草稿或已驳回状态的事件允许编辑");
			jdbc.update(
				"UPDATE trade_corporate_action_event SET "
					+ "event_name = ?, server_name = ?, symbol_type = ?, symbol = ?, calc_template = ?, "
					+ "ex_dividend_date = ?, position_cutoff_time = ?, dividend_currency = ?, account_currency = ?, "
					+ "currency_precision = ?, exchange_rate = ?, dividend_amount = ?, long_tax_rate = ?, "
					+ "status = 'DRAFT', review_remark = NULL, reviewed_by = NULL, reviewed_at = NULL "
					+ "WHERE id = ? AND is_deleted = 0",
				req.eventName().trim(), serverName, req.symbolType().trim(), symbol, req.calcTemplate().trim(),
				exDate, Timestamp.valueOf(cutoffTime), dividendCurrency, accountCurrency,
				precision, rate, req.dividendAmount(), req.longTaxRate(), eventId
			);
		}
		return Map.of("id", String.valueOf(eventId));
	}

	@Transactional(rollbackFor = Exception.class)
	public void deleteEvent(Long eventId) {
		Map<String, Object> event = loadEventForUpdate(eventId);
		String status = String.valueOf(event.get("status"));
		Assert.isTrue("DRAFT".equals(status) || "REJECTED".equals(status), "仅草稿或已驳回状态的事件可删除");
		Long executedCount = jdbc.queryForObject(
			"SELECT COUNT(*) FROM trade_corporate_action_adjustment WHERE event_id = ? AND status = 'EXECUTED'",
			Long.class, eventId
		);
		Assert.isTrue(executedCount == null || executedCount == 0L, "已存在已执行的资金调整记录，无法删除");
		jdbc.update("DELETE FROM trade_corporate_action_adjustment WHERE event_id = ? AND status <> 'EXECUTED'", eventId);
		jdbc.update("UPDATE trade_corporate_action_event SET is_deleted = 1 WHERE id = ?", eventId);
	}

	@Transactional(rollbackFor = Exception.class)
	public Map<String, Object> generateSnapshot(Long eventId) {
		Map<String, Object> event = loadEventForUpdate(eventId);
		String status = String.valueOf(event.get("status"));
		Assert.isTrue("DRAFT".equals(status) || "REJECTED".equals(status), "仅草稿或已驳回状态的事件可生成持仓快照");

		String eventName = String.valueOf(event.get("event_name"));
		String serverName = String.valueOf(event.get("server_name"));
		String symbol = String.valueOf(event.get("symbol"));
		String calcTemplate = String.valueOf(event.get("calc_template"));
		String dividendCurrency = String.valueOf(event.get("dividend_currency"));
		String accountCurrency = String.valueOf(event.get("account_currency"));
		int precision = ((Number) event.get("currency_precision")).intValue();
		BigDecimal exchangeRate = toBigDecimal(event.get("exchange_rate"));
		BigDecimal dividendAmount = toBigDecimal(event.get("dividend_amount"));
		BigDecimal longTaxRate = toBigDecimal(event.get("long_tax_rate"));
		LocalDateTime cutoffTime = ((Timestamp) event.get("position_cutoff_time")).toLocalDateTime();
		Timestamp cutoffDbLocal = Timestamp.valueOf(utc8ToDbLocal(cutoffTime, ZoneId.systemDefault()));

		// Clear prior non-executed snapshot entries so re-snapshotting stays clean and idempotent
		jdbc.update("DELETE FROM trade_corporate_action_adjustment WHERE event_id = ? AND status <> 'EXECUTED'", eventId);

		BigDecimal defaultContractSize = querySymbolContractSize(symbol);
		List<Map<String, Object>> positions = jdbc.queryForList(
			"SELECT b.id AS position_id, b.trade_account_id, b.account_group_id, b.symbol, b.buy_sell, "
				+ "b.order_volume, a.client_id, u.account AS user_account "
				+ "FROM trade_bag_order b "
				+ "JOIN trade_account a ON a.id = b.trade_account_id AND a.is_deleted = 0 "
				+ "LEFT JOIN blade_user u ON u.id = a.client_id "
				+ "WHERE b.symbol = ? "
				+ "AND UPPER(a.currency_unit) = ? "
				+ "AND b.create_time <= ? "
				+ "AND (b.status = '10' OR (b.status = '20' AND b.finish_time > ?)) "
				+ "ORDER BY b.id ASC",
			symbol, accountCurrency, cutoffDbLocal, cutoffDbLocal
		);

		LocalDateTime nowTime = businessNow();
		int inserted = 0;
		for (Map<String, Object> pos : positions) {
			Long positionId = ((Number) pos.get("position_id")).longValue();
			Long exists = jdbc.queryForObject(
				"SELECT COUNT(*) FROM trade_corporate_action_adjustment WHERE event_id = ? AND position_id = ?",
				Long.class, eventId, positionId
			);
			if (exists != null && exists > 0L) {
				continue;
			}
			String rawBuySell = String.valueOf(pos.get("buy_sell"));
			String direction = "20".equals(rawBuySell) || "SELL".equalsIgnoreCase(rawBuySell) ? "SELL" : "BUY";
			BigDecimal volume = toBigDecimal(pos.get("order_volume"));
			CalcResult calc = calculateAdjustment(
				calcTemplate, direction, volume, defaultContractSize, dividendAmount, longTaxRate, exchangeRate, precision
			);

			jdbc.update(
				"INSERT INTO trade_corporate_action_adjustment ("
					+ "id, event_id, event_name, client_id, user_account, trade_account_id, account_group_id, "
					+ "server_name, position_id, symbol, buy_sell, order_volume, contract_size, "
					+ "dividend_amount, tax_rate, dividend_currency, account_currency, exchange_rate, "
					+ "gross_amount, tax_amount, adjustment_amount, status, create_time"
					+ ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'PENDING', ?)",
				IdWorker.getId(),
				eventId,
				eventName,
				pos.get("client_id") == null ? null : ((Number) pos.get("client_id")).longValue(),
				pos.get("user_account") == null ? null : String.valueOf(pos.get("user_account")),
				((Number) pos.get("trade_account_id")).longValue(),
				pos.get("account_group_id") == null ? null : ((Number) pos.get("account_group_id")).longValue(),
				serverName,
				positionId,
				symbol,
				direction,
				volume,
				defaultContractSize,
				dividendAmount,
				calc.taxRate(),
				dividendCurrency,
				accountCurrency,
				exchangeRate,
				calc.grossAmount(),
				calc.taxAmount(),
				calc.adjustmentAmount(),
				Timestamp.valueOf(nowTime)
			);
			inserted++;
		}

		Long totalCount = jdbc.queryForObject(
			"SELECT COUNT(*) FROM trade_corporate_action_adjustment WHERE event_id = ?", Long.class, eventId
		);
		int count = totalCount == null ? 0 : totalCount.intValue();
		jdbc.update(
			"UPDATE trade_corporate_action_event SET snapshot_count = ?, snapshot_time = ? WHERE id = ?",
			count, Timestamp.valueOf(nowTime), eventId
		);
		return Map.of("eventId", String.valueOf(eventId), "snapshotCount", count, "inserted", inserted);
	}

	@Transactional(rollbackFor = Exception.class)
	public void submitForReview(Long eventId) {
		Map<String, Object> event = loadEventForUpdate(eventId);
		String status = String.valueOf(event.get("status"));
		Assert.isTrue("DRAFT".equals(status) || "REJECTED".equals(status), "仅草稿或已驳回状态的事件可提交审核");
		if (event.get("snapshot_time") == null) {
			generateSnapshot(eventId);
		}
		jdbc.update(
			"UPDATE trade_corporate_action_event SET status = 'PENDING_REVIEW', review_remark = NULL WHERE id = ?",
			eventId
		);
	}

	@Transactional(rollbackFor = Exception.class)
	public void approveEvent(Long eventId, String remark, String operator) {
		Map<String, Object> event = loadEventForUpdate(eventId);
		Assert.isTrue("PENDING_REVIEW".equals(String.valueOf(event.get("status"))), "仅待审核状态的事件允许审核通过");
		jdbc.update(
			"UPDATE trade_corporate_action_event SET status = 'APPROVED', review_remark = ?, reviewed_by = ?, reviewed_at = ? WHERE id = ?",
			StringUtils.hasText(remark) ? remark.trim() : null, operator, Timestamp.valueOf(businessNow()), eventId
		);
	}

	@Transactional(rollbackFor = Exception.class)
	public void rejectEvent(Long eventId, String remark, String operator) {
		Map<String, Object> event = loadEventForUpdate(eventId);
		Assert.isTrue("PENDING_REVIEW".equals(String.valueOf(event.get("status"))), "仅待审核状态的事件允许驳回");
		jdbc.update(
			"UPDATE trade_corporate_action_event SET status = 'REJECTED', review_remark = ?, reviewed_by = ?, reviewed_at = ? WHERE id = ?",
			StringUtils.hasText(remark) ? remark.trim() : "审核驳回", operator, Timestamp.valueOf(businessNow()), eventId
		);
	}

	public PageResult pageAdjustments(
		String tradeAccountId,
		String eventName,
		String symbol,
		String buySell,
		String status,
		String startTime,
		String endTime,
		Long eventId,
		long current,
		long size
	) {
		long page = Math.max(1, current);
		long pageSize = Math.min(100, Math.max(1, size));
		StringBuilder where = new StringBuilder("WHERE e.is_deleted = 0 ");
		List<Object> args = new ArrayList<>();
		if (eventId != null) {
			where.append("AND a.event_id = ? ");
			args.add(eventId);
		}
		if (StringUtils.hasText(tradeAccountId)) {
			where.append("AND CAST(a.trade_account_id AS CHAR) LIKE ? ");
			args.add("%" + tradeAccountId.trim() + "%");
		}
		if (StringUtils.hasText(eventName)) {
			where.append("AND a.event_name LIKE ? ");
			args.add("%" + eventName.trim() + "%");
		}
		if (StringUtils.hasText(symbol)) {
			where.append("AND a.symbol LIKE ? ");
			args.add("%" + symbol.trim() + "%");
		}
		if (StringUtils.hasText(buySell)) {
			where.append("AND a.buy_sell = ? ");
			args.add(buySell.trim().toUpperCase(Locale.ROOT));
		}
		if (StringUtils.hasText(status)) {
			where.append("AND a.status = ? ");
			args.add(status.trim().toUpperCase(Locale.ROOT));
		}
		if (StringUtils.hasText(startTime)) {
			where.append("AND a.create_time >= ? ");
			args.add(Timestamp.valueOf(parseDateTime(startTime.trim())));
		}
		if (StringUtils.hasText(endTime)) {
			where.append("AND a.create_time <= ? ");
			args.add(Timestamp.valueOf(parseDateTime(endTime.trim())));
		}

		Long total = jdbc.queryForObject(
			"SELECT COUNT(*) FROM trade_corporate_action_adjustment a "
				+ "JOIN trade_corporate_action_event e ON e.id = a.event_id " + where,
			Long.class, args.toArray()
		);
		long totalCount = total == null ? 0L : total;

		List<Object> pageArgs = new ArrayList<>(args);
		pageArgs.add(pageSize);
		pageArgs.add((page - 1) * pageSize);

		List<Map<String, Object>> rows = jdbc.queryForList(
			"SELECT a.id, a.event_id AS eventId, a.event_name AS eventName, "
				+ "e.status AS eventStatus, a.client_id AS clientId, a.user_account AS userAccount, "
				+ "a.trade_account_id AS tradeAccountId, a.server_name AS serverName, "
				+ "a.position_id AS positionId, a.symbol, a.buy_sell AS buySell, "
				+ "a.order_volume AS orderVolume, a.contract_size AS contractSize, "
				+ "a.dividend_amount AS dividendAmount, a.tax_rate AS taxRate, "
				+ "a.dividend_currency AS dividendCurrency, a.account_currency AS accountCurrency, "
				+ "a.exchange_rate AS exchangeRate, a.gross_amount AS grossAmount, "
				+ "a.tax_amount AS taxAmount, a.adjustment_amount AS adjustmentAmount, "
				+ "a.status, a.money_record_order_no AS moneyRecordOrderNo, "
				+ "a.error_message AS errorMessage, a.executed_by AS executedBy, "
				+ "DATE_FORMAT(a.executed_at, '%Y-%m-%d %H:%i:%s') AS executedAt, "
				+ "DATE_FORMAT(a.create_time, '%Y-%m-%d %H:%i:%s') AS createTime "
				+ "FROM trade_corporate_action_adjustment a "
				+ "JOIN trade_corporate_action_event e ON e.id = a.event_id "
				+ where
				+ "ORDER BY a.id DESC LIMIT ? OFFSET ?",
			pageArgs.toArray()
		);
		for (Map<String, Object> row : rows) {
			row.put("id", String.valueOf(row.get("id")));
			row.put("eventId", String.valueOf(row.get("eventId")));
			row.put("tradeAccountId", String.valueOf(row.get("tradeAccountId")));
			row.put("positionId", String.valueOf(row.get("positionId")));
			if (row.get("clientId") != null) {
				row.put("clientId", String.valueOf(row.get("clientId")));
			}
		}
		return new PageResult(rows, totalCount, page, pageSize);
	}

	public ExecuteSummary executeAdjustments(ExecuteRequest req, String operator) {
		List<Long> targetIds = new ArrayList<>();
		if (req != null && req.adjustmentIds() != null && !req.adjustmentIds().isEmpty()) {
			targetIds.addAll(req.adjustmentIds());
		} else if (req != null && req.eventId() != null) {
			List<Long> ids = jdbc.queryForList(
				"SELECT id FROM trade_corporate_action_adjustment WHERE event_id = ? AND status IN ('PENDING', 'FAILED') ORDER BY id ASC",
				Long.class, req.eventId()
			);
			targetIds.addAll(ids);
		}
		Assert.isTrue(!targetIds.isEmpty(), "没有可执行的现金调整明细");

		TransactionTemplate requiresNew = new TransactionTemplate(transactionManager);
		requiresNew.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);

		int succeeded = 0;
		int skipped = 0;
		int failed = 0;
		List<String> errors = new ArrayList<>();

		for (Long adjId : targetIds) {
			try {
				String outcome = requiresNew.execute(txStatus -> executeSingleAdjustment(adjId, operator));
				if ("EXECUTED".equals(outcome)) {
					succeeded++;
				} else {
					skipped++;
				}
			} catch (Exception ex) {
				failed++;
				String msg = ex.getMessage() == null ? ex.getClass().getSimpleName() : ex.getMessage();
				errors.add("#" + adjId + ": " + msg);
				log.warn("Corporate action adjustment {} execution failed: {}", adjId, msg);
				requiresNew.executeWithoutResult(txStatus ->
					jdbc.update(
						"UPDATE trade_corporate_action_adjustment SET status = 'FAILED', error_message = ? "
							+ "WHERE id = ? AND status IN ('PENDING', 'FAILED')",
						truncate(msg, 500), adjId
					)
				);
			}
		}
		return new ExecuteSummary(targetIds.size(), succeeded, skipped, failed, errors);
	}

	private String executeSingleAdjustment(Long adjId, String operator) {
		List<Map<String, Object>> rows = jdbc.queryForList(
			"SELECT a.id, a.event_id, a.event_name, a.trade_account_id, a.position_id, a.symbol, "
				+ "a.buy_sell, a.adjustment_amount, a.status, e.status AS event_status "
				+ "FROM trade_corporate_action_adjustment a "
				+ "JOIN trade_corporate_action_event e ON e.id = a.event_id "
				+ "WHERE a.id = ? FOR UPDATE",
			adjId
		);
		Assert.isTrue(!rows.isEmpty(), "现金调整明细不存在");
		Map<String, Object> row = rows.get(0);
		String status = String.valueOf(row.get("status"));
		if ("EXECUTED".equals(status) || "SKIPPED".equals(status)) {
			return "SKIPPED";
		}
		Assert.isTrue("APPROVED".equals(String.valueOf(row.get("event_status"))), "关联事件尚未审核通过，无法执行余额调整");

		Long eventId = ((Number) row.get("event_id")).longValue();
		Long accountId = ((Number) row.get("trade_account_id")).longValue();
		Long positionId = ((Number) row.get("position_id")).longValue();
		BigDecimal amount = toBigDecimal(row.get("adjustment_amount"));
		String orderNo = "CA_" + eventId + "_" + positionId;
		String remark = String.format("公司行动分红[%s] %s 仓位#%d", row.get("event_name"), row.get("symbol"), positionId);

		Long existingLedger = jdbc.queryForObject(
			"SELECT COUNT(*) FROM trade_money_records WHERE order_no = ? AND type = ?",
			Long.class, orderNo, MoneyRecordsType.DIVIDEND.getCode()
		);
		if ((existingLedger == null || existingLedger == 0L) && amount.compareTo(BigDecimal.ZERO) != 0) {
			accountService.accountChangeLock(accountId, MoneyRecordsType.DIVIDEND, amount, remark, operator, orderNo);
		}

		jdbc.update(
			"UPDATE trade_corporate_action_adjustment SET status = 'EXECUTED', money_record_order_no = ?, "
				+ "error_message = NULL, executed_by = ?, executed_at = ? WHERE id = ?",
			orderNo, operator, Timestamp.valueOf(businessNow()), adjId
		);
		return "EXECUTED";
	}

	@Transactional(rollbackFor = Exception.class)
	public void skipAdjustment(Long adjId, String operator) {
		int updated = jdbc.update(
			"UPDATE trade_corporate_action_adjustment SET status = 'SKIPPED', executed_by = ?, executed_at = ? "
				+ "WHERE id = ? AND status IN ('PENDING', 'FAILED')",
			operator, Timestamp.valueOf(businessNow()), adjId
		);
		Assert.isTrue(updated == 1, "仅待执行或失败状态的明细允许跳过");
	}

	static CalcResult calculateAdjustment(
		String calcTemplate,
		String direction,
		BigDecimal orderVolume,
		BigDecimal contractSize,
		BigDecimal dividendAmount,
		BigDecimal longTaxRate,
		BigDecimal exchangeRate,
		int precision
	) {
		BigDecimal units = "PER_LOT".equals(calcTemplate)
			? orderVolume
			: orderVolume.multiply(contractSize);
		BigDecimal gross = units.multiply(dividendAmount).setScale(8, RoundingMode.HALF_UP);
		boolean isBuy = "BUY".equalsIgnoreCase(direction);
		BigDecimal effectiveTaxRate = isBuy ? longTaxRate : BigDecimal.ZERO;
		BigDecimal tax = isBuy
			? gross.multiply(effectiveTaxRate).divide(HUNDRED, 8, RoundingMode.HALF_UP)
			: BigDecimal.ZERO.setScale(8, RoundingMode.HALF_UP);
		BigDecimal netDividend = isBuy ? gross.subtract(tax) : gross.negate();
		BigDecimal adjustment = netDividend.multiply(exchangeRate).setScale(precision, RoundingMode.HALF_UP);
		return new CalcResult(gross, tax, effectiveTaxRate, adjustment);
	}

	static LocalDateTime utc8ToDbLocal(LocalDateTime utc8Time, ZoneId dbZone) {
		return utc8Time.atZone(BUSINESS_OFFSET).withZoneSameInstant(dbZone).toLocalDateTime();
	}

	static LocalDateTime parseDateTime(String raw) {
		String s = raw.trim().replace('T', ' ');
		if (s.endsWith("Z")) {
			s = s.substring(0, s.length() - 1);
		}
		if (s.length() == 10) {
			s = s + " 00:00:00";
		} else if (s.length() == 16) {
			s = s + ":00";
		} else if (s.length() > 19) {
			s = s.substring(0, 19);
		}
		return LocalDateTime.parse(s, DT_FORMAT);
	}

	private void validateEventRequest(EventRequest req) {
		Assert.notNull(req, "请求参数不能为空");
		Assert.hasText(req.eventName(), "请输入事件名称");
		Assert.isTrue(req.eventName().trim().length() <= 128, "事件名称过长");
		Assert.isTrue(req.symbolType() != null && VALID_SYMBOL_TYPES.contains(req.symbolType().trim()), "交易品种类型无效");
		Assert.hasText(req.symbol(), "请选择交易品种");
		Assert.isTrue(req.calcTemplate() != null && VALID_TEMPLATES.contains(req.calcTemplate().trim()), "计算模板无效");
		Assert.hasText(req.exDividendDate(), "请选择除息日");
		Assert.hasText(req.positionCutoffTime(), "请选择持仓截止时间");
		Assert.hasText(req.dividendCurrency(), "请填写分红币种");
		Assert.hasText(req.accountCurrency(), "请填写账户币种");
		int precision = req.currencyPrecision() == null ? 2 : req.currencyPrecision();
		Assert.isTrue(precision >= 0 && precision <= 8, "币种精度需在 0~8 之间");
		Assert.notNull(req.exchangeRate(), "请填写汇率");
		Assert.isTrue(req.exchangeRate().compareTo(BigDecimal.ZERO) > 0, "汇率必须大于 0");
		Assert.notNull(req.dividendAmount(), "请填写分红金额");
		Assert.isTrue(req.dividendAmount().compareTo(BigDecimal.ZERO) > 0, "分红金额必须大于 0");
		Assert.notNull(req.longTaxRate(), "请填写多仓税率");
		Assert.isTrue(
			req.longTaxRate().compareTo(BigDecimal.ZERO) >= 0 && req.longTaxRate().compareTo(HUNDRED) <= 0,
			"多仓税率需在 0~100 之间"
		);
	}

	private Map<String, Object> loadEventForUpdate(Long eventId) {
		List<Map<String, Object>> rows = jdbc.queryForList(
			"SELECT * FROM trade_corporate_action_event WHERE id = ? AND is_deleted = 0 FOR UPDATE",
			eventId
		);
		Assert.isTrue(!rows.isEmpty(), "公司行动事件不存在");
		return rows.get(0);
	}

	private BigDecimal querySymbolContractSize(String symbol) {
		List<BigDecimal> rows = jdbc.queryForList(
			"SELECT COALESCE(c.contract_size, 1) FROM trade_symbols s "
				+ "LEFT JOIN trade_symbol_conf c ON c.id = s.symbol_conf_id "
				+ "WHERE s.symbol = ? AND s.is_deleted = 0 LIMIT 1",
			BigDecimal.class, symbol
		);
		return rows.isEmpty() || rows.get(0) == null || rows.get(0).compareTo(BigDecimal.ZERO) <= 0
			? BigDecimal.ONE : rows.get(0);
	}

	private static BigDecimal toBigDecimal(Object val) {
		if (val == null) return BigDecimal.ZERO;
		if (val instanceof BigDecimal bd) return bd;
		return new BigDecimal(String.valueOf(val));
	}

	private static LocalDateTime businessNow() {
		return LocalDateTime.ofInstant(Instant.now(), BUSINESS_OFFSET);
	}

	private static String truncate(String s, int max) {
		return s.length() <= max ? s : s.substring(0, max);
	}
}
