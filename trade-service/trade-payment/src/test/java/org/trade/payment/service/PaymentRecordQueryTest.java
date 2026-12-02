package org.trade.payment.service;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import org.apache.ibatis.builder.xml.XMLMapperBuilder;
import org.junit.jupiter.api.Test;
import org.trade.payment.dto.DepositOrderQueryDTO;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class PaymentRecordQueryTest {
    @Test void allAccountsOmitsBlankAccountFilterAndPreservesUserScope() throws Exception {
        for (String account : new String[]{null, "", "   "}) {
            String sql = depositSql(account);
            assertFalse(sql.contains("d.trade_account_id ="), sql);
            assertTrue(sql.contains("d.user_id = ?"), sql);
            assertTrue(sql.contains("d.is_deleted = 0"), sql);
        }
    }

    @Test void selectedAccountStillFiltersWithinTheCurrentUser() throws Exception {
        String sql = depositSql("123456");
        assertTrue(sql.contains("d.trade_account_id = ?"), sql);
        assertTrue(sql.contains("d.user_id = ?"), sql);
    }

    private String depositSql(String account) throws Exception {
        var configuration = configurationFor("DepositOrderMapper");
        var dto = new DepositOrderQueryDTO();
        dto.setTradeAccountId(account);
        dto.setUserId(99L);
        return configuration.getMappedStatement("org.trade.payment.mapper.DepositOrderMapper.selectClientDepositOrderPage")
            .getBoundSql(Map.of("dto", dto)).getSql().replaceAll("\\s+", " ");
    }

    @Test void fillOrderSearchBindsThePrefix() throws Exception {
        var configuration = configurationFor("DepositFillOrderMapper");
        var dto = new org.trade.payment.dto.DepositFillOrderSearchDTO();
        dto.setFillOrderNo("O'Brien");
        var bound = configuration.getMappedStatement("org.trade.payment.mapper.DepositFillOrderMapper.selectDepositFillOrderPage")
            .getBoundSql(Map.of("dto", dto));
        assertTrue(bound.getSql().contains("fill_order_no LIKE CONCAT(?, '%')"));
        assertEquals("dto.fillOrderNo", bound.getParameterMappings().get(0).getProperty());
    }

    private MybatisConfiguration configurationFor(String mapper) throws Exception {
        String resource = "org/trade/payment/mapper/" + mapper + ".xml";
        var configuration = new MybatisConfiguration();
        try (var stream = getClass().getClassLoader().getResourceAsStream(resource)) {
            assertNotNull(stream);
            new XMLMapperBuilder(stream, configuration, resource, configuration.getSqlFragments()).parse();
        }
        return configuration;
    }
}
