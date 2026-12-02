package org.trade.operation.mapper;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.builder.xml.XMLMapperBuilder;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

class OperationUserDaymoneyQueryTest {
    private String reportSql() throws Exception {
        var config = new MybatisConfiguration();
        String resource = "org/trade/operation/mapper/OperationUserDaymoneyMapper.xml";
        try (var stream = getClass().getClassLoader().getResourceAsStream(resource)) {
            assertNotNull(stream);
            new XMLMapperBuilder(stream, config, resource, config.getSqlFragments()).parse();
        }
        return config.getMappedStatement("org.trade.operation.mapper.OperationUserDaymoneyMapper.accountDayMoney")
            .getBoundSql(Map.of("map", Map.of("clientId", 90000001L))).getSql();
    }

    @Test void wholeResultUsesTheReportedDayForOrdering() throws Exception {
        String sql = reportSql().replaceAll("\\s+", " ").trim();
        assertTrue(sql.endsWith("ORDER BY date_str DESC"), sql);
        assertFalse(sql.contains("ORDER BY t1.create_time"));
    }

    @Test void strictMySqlSupportsCountAndDateOrderedPaging() throws Exception {
        String url = System.getenv("VTS_SQL_TEST_URL");
        assumeTrue(url != null, "Local MySQL integration connection was not supplied");
        try (Connection connection = DriverManager.getConnection(url, "root", System.getenv("VTS_SQL_TEST_PASSWORD"))) {
            String schema = "vts_daymoney_regression_" + Long.toUnsignedString(System.nanoTime());
            try (var setup = connection.createStatement()) { setup.execute("CREATE DATABASE " + schema); }
            connection.setCatalog(schema);
            try {
            try (var setup = connection.createStatement()) {
                setup.execute("SET SESSION sql_mode = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ENGINE_SUBSTITUTION'");
                // A dedicated disposable schema keeps fixtures separate from application data.
                setup.execute("CREATE TABLE trade_account_group (id BIGINT, is_simulate INT)");
                setup.execute("CREATE TABLE trade_account (id BIGINT, account_group_id BIGINT, client_id BIGINT, money DECIMAL(20,2))");
                setup.execute("CREATE TABLE operation_user_daymoney (trade_account_id BIGINT, client_id BIGINT, day_str DATE, money DECIMAL(20,2), create_time DATETIME)");
                setup.execute("INSERT INTO trade_account_group VALUES (1,0),(2,1)");
                setup.execute("INSERT INTO trade_account VALUES (1,1,90000001,10),(2,1,90000001,20),(3,2,90000001,999),(4,1,90000002,888)");
                setup.execute("INSERT INTO operation_user_daymoney VALUES (1,90000001,CURDATE()-INTERVAL 1 DAY,100,NOW()),(2,90000001,CURDATE()-INTERVAL 1 DAY,50,NOW()),(1,90000001,CURDATE()-INTERVAL 2 DAY,70,NOW()),(3,90000001,CURDATE()-INTERVAL 1 DAY,999,NOW()),(4,90000002,CURDATE()-INTERVAL 1 DAY,888,NOW())");
            }
            String sql = reportSql();
            String countSql = new PaginationInnerInterceptor(DbType.MYSQL).autoCountSql(new Page<>(1, 2), sql);
            try (var count = prepare(connection, countSql); var rows = count.executeQuery()) {
                assertTrue(rows.next());
                assertEquals(3, rows.getInt(1));
            }
            try (var page = prepare(connection, sql + " LIMIT 2 OFFSET 0"); var rows = page.executeQuery()) {
                assertTrue(rows.next()); assertEquals(0, new BigDecimal("30").compareTo(rows.getBigDecimal("money")));
                var today = rows.getDate("date_str");
                assertTrue(rows.next()); assertEquals(0, new BigDecimal("150").compareTo(rows.getBigDecimal("money")));
                assertTrue(today.after(rows.getDate("date_str")));
                assertFalse(rows.next());
            }
            try (var page = prepare(connection, sql + " LIMIT 2 OFFSET 2"); var rows = page.executeQuery()) {
                assertTrue(rows.next()); assertEquals(0, new BigDecimal("70").compareTo(rows.getBigDecimal("money")));
                assertFalse(rows.next());
            }
            } finally {
                try (var cleanup = connection.createStatement()) { cleanup.execute("DROP DATABASE " + schema); }
            }
        }
    }

    private PreparedStatement prepare(Connection connection, String sql) throws Exception {
        var statement = connection.prepareStatement(sql);
        statement.setQueryTimeout(10);
        statement.setLong(1, 90000001L);
        statement.setLong(2, 90000001L);
        return statement;
    }
}
