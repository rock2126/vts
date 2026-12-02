package org.trade.payment.service;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.extension.plugins.handler.TenantLineHandler;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.TenantLineInnerInterceptor;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import net.sf.jsqlparser.expression.Expression;
import net.sf.jsqlparser.expression.LongValue;
import org.apache.ibatis.builder.xml.XMLMapperBuilder;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.session.RowBounds;
import org.junit.jupiter.api.Test;
import org.trade.payment.dto.PlatformDwReportDTO;
import org.trade.payment.enums.TimeTypeEnum;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class PlatformDwReportPaginationTest {
    @Test
    void sqlRewritingPreservesPaginationAndAllParameterBindings() throws Exception {
        for (TimeTypeEnum timeType : TimeTypeEnum.values()) {
            for (boolean filtered : new boolean[]{false, true}) {
                for (long current : new long[]{1, 2}) {
                    var dto = new PlatformDwReportDTO();
                    dto.setTimeType(timeType);
                    if (filtered) {
                        dto.setStartTime("2026-12-01 00:00:00");
                        dto.setEndTime("2026-12-02 23:59:59");
                    }
                    var configuration = new MybatisConfiguration();
                    String resource = "org/trade/payment/mapper/WithdrawalOrderMapper.xml";
                    try (var stream = getClass().getClassLoader().getResourceAsStream(resource)) {
                        assertNotNull(stream);
                        new XMLMapperBuilder(stream, configuration, resource, configuration.getSqlFragments()).parse();
                    }
                    var statement = configuration.getMappedStatement(
                        "org.trade.payment.mapper.WithdrawalOrderMapper.selectPlatformDwReportPage");
                    var params = Map.of("dto", dto, "page", new Page<>(current, 10, false));
                    BoundSql sql = statement.getBoundSql(params);
                    new PaginationInnerInterceptor(DbType.MYSQL)
                        .beforeQuery(null, statement, params, RowBounds.DEFAULT, null, sql);
                    // Matches Blade's current interceptor order and ignore-all-table handler.
                    var tenant = new TenantLineInnerInterceptor(new TenantLineHandler() {
                        @Override public Expression getTenantId() { return new LongValue(0); }
                        @Override public boolean ignoreTable(String table) { return true; }
                    });
                    tenant.beforeQuery(null, statement, params, RowBounds.DEFAULT, null, sql);
                    assertTrue(sql.getSql().toUpperCase().contains("LIMIT"), sql.getSql());
                    assertEquals(sql.getParameterMappings().size(), sql.getSql().chars().filter(c -> c == '?').count(), sql.getSql());
                    assertEquals((filtered ? 4 : 0) + (current == 1 ? 1 : 2), sql.getParameterMappings().size());
                }
            }
        }
    }
}
