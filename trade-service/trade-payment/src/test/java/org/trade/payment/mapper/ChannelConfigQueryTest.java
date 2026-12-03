package org.trade.payment.mapper;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.handlers.MybatisEnumTypeHandler;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.apache.ibatis.builder.StaticSqlSource;
import org.apache.ibatis.builder.xml.XMLMapperBuilder;
import org.apache.ibatis.mapping.*;
import org.apache.ibatis.scripting.defaults.DefaultParameterHandler;
import org.apache.ibatis.scripting.xmltags.XMLLanguageDriver;
import org.apache.ibatis.session.RowBounds;
import org.apache.ibatis.session.SqlSessionFactoryBuilder;
import org.apache.ibatis.transaction.jdbc.JdbcTransactionFactory;
import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.trade.payment.dto.ChannelConfigSearchDTO;
import org.trade.payment.dto.PaymentMethodDTO;
import org.trade.payment.entity.ChannelConfigEntity;
import org.trade.payment.enums.FundsTypeTypeEnum;
import org.trade.payment.service.IChannelConfigService;
import org.trade.payment.service.impl.ChannelConfigServiceImpl;
import org.trade.payment.service.impl.ReceiveResourceServiceImpl;

import java.sql.Connection;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ChannelConfigQueryTest {
    private static final String NAMESPACE = "org.trade.payment.mapper.ChannelConfigMapper.";
    private MybatisConfiguration configuration;
    private JdbcDataSource dataSource;

    @BeforeEach void setup() throws Exception {
        dataSource = new JdbcDataSource();
        dataSource.setURL("jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=MySQL;DB_CLOSE_DELAY=-1");
        try (var connection = dataSource.getConnection(); var sql = connection.createStatement()) {
            sql.execute("CREATE TABLE payment_channel_config (id BIGINT PRIMARY KEY, funds_type INT, exchange_rate_id BIGINT, "
                + "status INT, is_deleted INT, channel_sort INT, create_time TIMESTAMP, symbol VARCHAR(10), "
                + "channel_name VARCHAR(40), payment_type INT)");
            sql.execute("CREATE TABLE payment_exchange_rate (id BIGINT PRIMARY KEY, exchange_ratio DECIMAL(12,6), base_currency VARCHAR(10))");
            sql.execute("INSERT INTO payment_exchange_rate VALUES (1,7.25,'USD')");
            // Enabled deposits, an enabled withdrawal, disabled/deleted records and a chain deposit.
            int[][] rows = {{1,1,1,0,30,1},{2,1,1,0,10,1},{3,2,1,0,20,1},
                            {4,1,0,0,40,1},{5,1,1,1,50,1},{6,2,1,1,60,1},{7,1,1,0,5,2}};
            for (var row : rows) {
                sql.execute("INSERT INTO payment_channel_config VALUES (" + row[0] + "," + row[1] + ",1," + row[2]
                    + "," + row[3] + "," + row[4] + ",'2026-12-0" + row[0] + " 00:00:00','USD','fixture'," + row[5] + ")");
            }
        }
        configuration = new MybatisConfiguration();
        configuration.setMapUnderscoreToCamelCase(true);
        configuration.setDefaultEnumTypeHandler(MybatisEnumTypeHandler.class);
        configuration.setEnvironment(new Environment("fixture", new JdbcTransactionFactory(), dataSource));
        String resource = "org/trade/payment/mapper/ChannelConfigMapper.xml";
        try (var input = getClass().getClassLoader().getResourceAsStream(resource)) {
            assertNotNull(input);
            new XMLMapperBuilder(input, configuration, resource, configuration.getSqlFragments()).parse();
        }
        var assistant = new MapperBuilderAssistant(configuration, "fixture");
        assistant.setCurrentNamespace(ChannelConfigMapper.class.getName());
        TableInfoHelper.initTableInfo(assistant, ChannelConfigEntity.class);
    }

    @Test void clientDirectionsReturnOnlyEnabledUndeletedChannelsAndBindCountAndPagination() throws Exception {
        for (var direction : FundsTypeTypeEnum.values()) {
            List<Long> expected = direction == FundsTypeTypeEnum.DEPOSIT ? List.of(1L,2L,7L) : List.of(3L);
            for (int current = 1; current <= expected.size() + 1; current++) {
                var dto = new PaymentMethodDTO(); dto.setFundsType(direction);
                var page = new Page<>(current, 1);
                var params = Map.of("dto", dto, "page", page);
                var statement = configuration.getMappedStatement(NAMESPACE + "fundsMethodPageList");
                var bound = statement.getBoundSql(params);
                var pagination = new PaginationInnerInterceptor(DbType.MYSQL);
                String countSql = pagination.autoCountSql(page, bound.getSql());
                var countBound = new BoundSql(configuration, countSql, bound.getParameterMappings(), params);
                try (var connection = dataSource.getConnection(); var count = connection.prepareStatement(countSql)) {
                    new DefaultParameterHandler(statement, params, countBound).setParameters(count);
                    try (var rows = count.executeQuery()) {
                        assertTrue(rows.next()); assertEquals(expected.size(), rows.getLong(1)); assertFalse(rows.next());
                    }
                }
                pagination.beforeQuery(null, statement, params, RowBounds.DEFAULT, null, bound);
                List<Long> ids = executeIds(statement, params, bound);
                assertEquals(current <= expected.size() ? List.of(expected.get(current - 1)) : List.of(), ids);
            }
        }
        var dto = new PaymentMethodDTO();
        var statement = configuration.getMappedStatement(NAMESPACE + "fundsMethodPageList");
        var params = Map.of("dto", dto);
        assertEquals(List.of(1L,3L,2L,7L), executeIds(statement, params, statement.getBoundSql(params)));
    }

    @Test void adminSearchAndExplicitResultMapUseTheRealFundsTypeColumn() throws Exception {
        var dto = new ChannelConfigSearchDTO(); dto.setFundsType(FundsTypeTypeEnum.DEPOSIT);
        var statement = configuration.getMappedStatement(NAMESPACE + "selectChannelConfigPage");
        var params = Map.of("dto", dto);
        assertEquals(List.of(7L,4L,2L,1L), executeIds(statement, params, statement.getBoundSql(params)));
        var mapping = configuration.getResultMap(NAMESPACE + "channelConfigResultMap");
        var parameter = new ParameterMapping.Builder(configuration, "id", Long.class).build();
        var mapped = new MappedStatement.Builder(configuration, "fixture.channel",
            new StaticSqlSource(configuration, "SELECT * FROM payment_channel_config WHERE id = ?", List.of(parameter)), SqlCommandType.SELECT)
            .resultMaps(List.of(mapping)).build();
        configuration.addMappedStatement(mapped);
        try (var session = new SqlSessionFactoryBuilder().build(configuration).openSession()) {
            ChannelConfigEntity deposit = session.selectOne("fixture.channel", Map.of("id",1L));
            ChannelConfigEntity withdrawal = session.selectOne("fixture.channel", Map.of("id",3L));
            assertEquals(FundsTypeTypeEnum.DEPOSIT, deposit.getFundsType());
            assertEquals(FundsTypeTypeEnum.WITHDRAWAL, withdrawal.getFundsType());
        }
    }

    @Test void serviceQueriesRespectDirectionStatusDeletionAndOtcSelection() throws Exception {
        var mapper = mock(ChannelConfigMapper.class);
        var service = new ChannelConfigServiceImpl() {{ this.baseMapper = mapper; }};
        doAnswer(invocation -> {
            assertEquals(List.of(1L,2L,7L), wrapperIds(invocation.getArgument(0))); return List.of();
        }).when(mapper).selectList(any(Wrapper.class));
        service.paymentTypeList(1);
        doAnswer(invocation -> {
            assertEquals(List.of(3L), wrapperIds(invocation.getArgument(0))); return List.of();
        }).when(mapper).selectList(any(Wrapper.class));
        service.paymentTypeList(2);
        service.withdrawalTypeList();
        verify(mapper, times(3)).selectList(any(Wrapper.class));

        var channels = mock(IChannelConfigService.class);
        when(channels.list(any(Wrapper.class))).thenAnswer(invocation -> {
            assertEquals(List.of(1L,2L), wrapperIds(invocation.getArgument(0))); return List.of();
        });
        var resources = new ReceiveResourceServiceImpl();
        var field = ReceiveResourceServiceImpl.class.getDeclaredField("channelConfigService");
        field.setAccessible(true); field.set(resources, channels);
        resources.paymentTypeList();
        verify(channels).list(any(Wrapper.class));
    }

    @Test void configuredMysqlAcceptsBothDirectionCountsAndPages() throws Exception {
        String url = System.getenv("VTS_SQL_TEST_URL");
        org.junit.jupiter.api.Assumptions.assumeTrue(url != null, "Optional read-only MySQL integration");
        for (var direction : FundsTypeTypeEnum.values()) {
            var dto = new PaymentMethodDTO(); dto.setFundsType(direction);
            for (long current : new long[]{1,2}) {
                var page = new Page<>(current, 1);
                var params = Map.of("dto", dto, "page", page);
                var statement = configuration.getMappedStatement(NAMESPACE + "fundsMethodPageList");
                var bound = statement.getBoundSql(params);
                var pagination = new PaginationInnerInterceptor(DbType.MYSQL);
                String countSql = pagination.autoCountSql(page, bound.getSql());
                try (var connection = java.sql.DriverManager.getConnection(url, "root", System.getenv("VTS_SQL_TEST_PASSWORD"))) {
                    connection.setReadOnly(true);
                    try (var count = connection.prepareStatement(countSql)) {
                        count.setQueryTimeout(10);
                        var countBound = new BoundSql(configuration, countSql, bound.getParameterMappings(), params);
                        new DefaultParameterHandler(statement, params, countBound).setParameters(count);
                        try (var rows = count.executeQuery()) { assertTrue(rows.next()); assertTrue(rows.getLong(1) >= 0); }
                    }
                    pagination.beforeQuery(null, statement, params, RowBounds.DEFAULT, null, bound);
                    try (var query = connection.prepareStatement(bound.getSql())) {
                        query.setQueryTimeout(10);
                        new DefaultParameterHandler(statement, params, bound).setParameters(query);
                        int total = 0;
                        try (var rows = query.executeQuery()) { while (rows.next()) total++; }
                        assertTrue(total <= 1);
                    }
                }
            }
        }
    }

    private List<Long> wrapperIds(Wrapper<ChannelConfigEntity> wrapper) throws Exception {
        var params = Map.of("ew", wrapper);
        var source = new XMLLanguageDriver().createSqlSource(configuration,
            "<script>SELECT id FROM payment_channel_config ${ew.customSqlSegment} ORDER BY id</script>", Map.class);
        var statement = new MappedStatement.Builder(configuration, "fixture.wrapper", source, SqlCommandType.SELECT).build();
        return executeIds(statement, params, source.getBoundSql(params));
    }

    private List<Long> executeIds(MappedStatement statement, Object params, BoundSql bound) throws Exception {
        try (Connection connection = dataSource.getConnection(); var query = connection.prepareStatement(bound.getSql())) {
            new DefaultParameterHandler(statement, params, bound).setParameters(query);
            var ids = new ArrayList<Long>();
            try (var rows = query.executeQuery()) { while (rows.next()) ids.add(rows.getLong("id")); }
            return ids;
        }
    }
}
