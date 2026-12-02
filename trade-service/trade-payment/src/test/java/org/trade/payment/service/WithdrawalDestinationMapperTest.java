package org.trade.payment.service;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import org.apache.ibatis.builder.xml.XMLMapperBuilder;
import org.apache.ibatis.mapping.Environment;
import org.apache.ibatis.session.SqlSessionFactoryBuilder;
import org.apache.ibatis.transaction.jdbc.JdbcTransactionFactory;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

class WithdrawalDestinationMapperTest {
    @Test void changesOnlyAnActiveDestinationOwnedByTheCaller() throws Exception {
        String url = System.getenv("VTS_SQL_TEST_URL");
        assumeTrue(url != null, "Requires disposable MySQL");
        var source = new DriverManagerDataSource(url, "root", System.getenv("VTS_SQL_TEST_PASSWORD"));
        var config = new MybatisConfiguration();
        config.setEnvironment(new Environment("test", new JdbcTransactionFactory(), source));
        for (String kind : new String[]{"Address", "Bank"}) {
            String file = "org/trade/payment/mapper/Withdrawal" + kind + "Mapper.xml";
            try (var input = getClass().getClassLoader().getResourceAsStream(file)) {
                assertNotNull(input);
                new XMLMapperBuilder(input, config, file, config.getSqlFragments()).parse();
            }
        }

        try (var session = new SqlSessionFactoryBuilder().build(config).openSession();
             var statement = session.getConnection().createStatement()) {
            for (String kind : new String[]{"Address", "Bank"}) {
                String table = "payment_withdrawal_" + kind.toLowerCase(java.util.Locale.ROOT);
                String mapper = "org.trade.payment.mapper.Withdrawal" + kind + "Mapper.";
                statement.execute("CREATE TEMPORARY TABLE " + table + " (id BIGINT PRIMARY KEY, user_id BIGINT, remark VARCHAR(50), is_deleted BOOLEAN)");
                statement.execute("INSERT INTO " + table + " VALUES (1, 10, 'original', 0)");
                var other = Map.of("id", 1L, "userId", 20L, "remark", "another");
                var owner = Map.of("id", 1L, "userId", 10L, "remark", "updated");
                assertEquals(0, session.update(mapper + "updateOwnedRemark", other));
                assertEquals(0, session.update(mapper + "deleteOwned", other));
                assertEquals(1, session.update(mapper + "updateOwnedRemark", owner));
                assertEquals(1, session.update(mapper + "deleteOwned", owner));
                assertEquals(0, session.update(mapper + "updateOwnedRemark", owner));
                assertEquals(0, session.update(mapper + "deleteOwned", owner));
            }
        }
    }
}
