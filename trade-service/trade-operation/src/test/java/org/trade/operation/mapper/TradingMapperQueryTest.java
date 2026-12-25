package org.trade.operation.mapper;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import org.apache.ibatis.builder.xml.XMLMapperBuilder;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springblade.common.utils.OrderByUtil;
import org.trade.operation.enums.StatSymbolOrderBy;
import org.trade.operation.enums.UserTradingOrderByField;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

class TradingMapperQueryTest {

	private static MybatisConfiguration config;

	@BeforeAll
	static void loadMapper() throws Exception {
		config = new MybatisConfiguration();
		String resource = "org/trade/operation/mapper/TradingMapper.xml";
		try (var stream = TradingMapperQueryTest.class.getClassLoader().getResourceAsStream(resource)) {
			assertNotNull(stream, "TradingMapper.xml must be on classpath");
			new XMLMapperBuilder(stream, config, resource, config.getSqlFragments()).parse();
		}
	}

	private static String boundSql(String statementId, Object param) {
		return config.getMappedStatement("org.trade.operation.mapper.TradingMapper." + statementId)
			.getBoundSql(param)
			.getSql()
			.replaceAll("\\s+", " ")
			.trim();
	}

	@Test
	void findUserTradingByPageMapsEveryWhitelistedSortFieldAndRejectsUncheckedInput() {
		for (UserTradingOrderByField field : UserTradingOrderByField.values()) {
			Map<String, Object> inner = new HashMap<>();
			inner.put("orderByField", field.getColumnAlias());
			inner.put("orderBy", OrderByUtil.OrderBy.ASC);

			String sql = boundSql("findUserTradingByPage", Map.of("map", inner));
			assertTrue(sql.contains("ORDER BY " + field.getSqlExpression() + " ASC"),
				"Expected ORDER BY " + field.getSqlExpression() + " ASC in: " + sql);

			// Verify every td.<alias> referenced in ORDER BY is actually projected inside the td subquery.
			if (field.getSqlExpression().startsWith("td.")) {
				String alias = field.getSqlExpression().substring("td.".length());
				int tdStart = sql.indexOf("FROM ( SELECT ");
				int tdEnd = sql.indexOf(") td LEFT JOIN");
				assertTrue(tdStart > 0 && tdEnd > tdStart, "Expected td subquery in: " + sql);
				String tdProjection = sql.substring(tdStart, tdEnd);
				assertTrue(tdProjection.contains("AS " + alias) || tdProjection.contains("." + alias),
					"Expected alias '" + alias + "' to exist in td subquery: " + tdProjection);
			}
		}

		// Injection payload bypassing controller must fall back safely and never appear in generated SQL.
		Map<String, Object> injected = new HashMap<>();
		injected.put("orderByField", "deposit; DROP TABLE blade_user--");
		injected.put("orderBy", OrderByUtil.OrderBy.DESC);
		String injectedSql = boundSql("findUserTradingByPage", Map.of("map", injected));
		assertFalse(injectedSql.contains("DROP TABLE"), injectedSql);
		assertTrue(injectedSql.contains("ORDER BY td.deposit DESC"), injectedSql);
	}

	@Test
	void findTradingMapsEveryStatSymbolOrderByAndIgnoresArbitrarySortPayload() {
		for (StatSymbolOrderBy orderBy : StatSymbolOrderBy.values()) {
			String sql = boundSql("findTrading", Map.of("sort", orderBy.getSql()));
			assertTrue(sql.toUpperCase().endsWith("ORDER BY " + orderBy.getSql().toUpperCase()),
				"Unexpected ORDER BY for " + orderBy + ": " + sql);
		}

		String injectedSql = boundSql("findTrading", Map.of("sort", "open_volume DESC; DROP TABLE trade_records"));
		assertFalse(injectedSql.contains("DROP TABLE"), injectedSql);
		assertTrue(injectedSql.endsWith("ORDER BY (close_volume + open_volume) DESC"), injectedSql);
	}

	@Test
	void findTotalLoginUserCountUsesBladeUserLastLoginTimeWithDateBounds() {
		Map<String, Object> filter = new HashMap<>();
		filter.put("startDate", "2026-01-01 00:00:00");
		filter.put("endDate", "2026-01-31 23:59:59");
		String sql = boundSql("findTotalLoginUserCount", Map.of("map", filter));

		assertTrue(sql.contains("DATE_FORMAT(t2.last_login_time, '%Y-%m-%d') AS show_date_str"), sql);
		assertTrue(sql.contains("COUNT(DISTINCT t1.id) AS row_count"), sql);
		assertTrue(sql.contains("FROM `crm_client` t1 INNER JOIN `blade_user` t2 ON t1.id = t2.id"), sql);
		assertTrue(sql.contains("t2.last_login_time IS NOT NULL"), sql);
		assertTrue(sql.contains("t2.is_deleted = 0"), sql);
		assertTrue(sql.contains("t2.last_login_time >= ?"), sql);
		assertTrue(sql.contains("t2.last_login_time <= ?"), sql);
		assertTrue(sql.contains("GROUP BY DATE_FORMAT(t2.last_login_time, '%Y-%m-%d')"), sql);
	}

	@Test
	void strictMySqlExecutesAllUserTradingSortFieldsAndLoginUserCount() throws Exception {
		String url = System.getenv("VTS_SQL_TEST_URL");
		assumeTrue(url != null, "Local MySQL integration connection was not supplied");
		try (Connection connection = DriverManager.getConnection(url, "root", System.getenv("VTS_SQL_TEST_PASSWORD"))) {
			String schema = "vts_trading_mapper_" + Long.toUnsignedString(System.nanoTime());
			try (var setup = connection.createStatement()) {
				setup.execute("CREATE DATABASE " + schema);
			}
			connection.setCatalog(schema);
			try {
				try (var setup = connection.createStatement()) {
					setup.execute("SET SESSION sql_mode = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ENGINE_SUBSTITUTION'");
					setup.execute("CREATE TABLE crm_client (id BIGINT PRIMARY KEY)");
					setup.execute("CREATE TABLE blade_user (id BIGINT PRIMARY KEY, account VARCHAR(45), create_time DATETIME, real_name VARCHAR(64), last_login_time DATETIME, is_deleted INT)");
					setup.execute("CREATE TABLE operation_channel_relayion (id BIGINT PRIMARY KEY, client_id BIGINT, channel_id BIGINT)");
					setup.execute("CREATE TABLE trade_account_group (id BIGINT PRIMARY KEY, is_simulate INT)");
					setup.execute("CREATE TABLE trade_account (id BIGINT PRIMARY KEY, client_id BIGINT, account_group_id BIGINT, money DECIMAL(20,4))");
					setup.execute("CREATE TABLE trade_money_records (id BIGINT PRIMARY KEY, account_id BIGINT, type INT, money DECIMAL(20,4), create_time DATETIME)");
					setup.execute("CREATE TABLE trade_records (id BIGINT PRIMARY KEY, trade_account_id BIGINT, user_id BIGINT, profit DECIMAL(20,4), trading_volume DECIMAL(20,4), create_time DATETIME)");

					setup.execute("INSERT INTO crm_client VALUES (1),(2),(3)");
					setup.execute("INSERT INTO blade_user VALUES "
						+ "(1,'U1','2026-01-01 00:00:00','Alice','2026-01-10 08:00:00',0),"
						+ "(2,'U2','2026-01-02 00:00:00','Bob','2026-01-10 09:00:00',0),"
						+ "(3,'U3','2026-01-03 00:00:00','Deleted','2026-01-10 10:00:00',1)");
					setup.execute("INSERT INTO trade_account_group VALUES (1,0)");
					setup.execute("INSERT INTO trade_account VALUES (10,1,1,500),(20,2,1,200)");
					setup.execute("INSERT INTO trade_money_records VALUES (1,10,10,1000,'2026-01-05 10:00:00'),(2,20,10,300,'2026-01-06 10:00:00')");
					setup.execute("INSERT INTO trade_records VALUES (1,10,1,50,10,'2026-01-07 10:00:00'),(2,20,2,-10,25,'2026-01-08 10:00:00')");
				}

				for (UserTradingOrderByField field : UserTradingOrderByField.values()) {
					Map<String, Object> inner = new HashMap<>();
					inner.put("orderByField", field.getColumnAlias());
					inner.put("orderBy", OrderByUtil.OrderBy.DESC);
					String sql = boundSql("findUserTradingByPage", Map.of("map", inner));
					try (PreparedStatement ps = connection.prepareStatement(sql); var rs = ps.executeQuery()) {
						assertTrue(rs.next(), "Expected first row for sort " + field);
					}
				}

				String loginSql = boundSql("findTotalLoginUserCount", Map.of("map", new HashMap<>()));
				try (PreparedStatement ps = connection.prepareStatement(loginSql); var rs = ps.executeQuery()) {
					assertTrue(rs.next());
					assertEquals("2026-01-10", rs.getString("show_date_str"));
					assertEquals(2, rs.getInt("row_count"));
					assertFalse(rs.next());
				}
			} finally {
				try (var cleanup = connection.createStatement()) {
					cleanup.execute("DROP DATABASE " + schema);
				}
			}
		}
	}
}
