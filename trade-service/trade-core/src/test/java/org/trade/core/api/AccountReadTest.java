package org.trade.core.api;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import org.apache.ibatis.builder.xml.XMLMapperBuilder;
import org.junit.jupiter.api.Test;
import org.springblade.common.utils.I18nUtil;
import org.trade.core.entity.AccountGroupEntity;
import org.trade.core.service.IAccountGroupService;
import org.trade.core.service.IAccountService;
import org.trade.core.serviceUtils.ICommonService;
import org.trade.core.vo.page.AccountPageVO;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AccountReadTest {
    private final IAccountService accounts = mock(IAccountService.class);
    private final IAccountGroupService groups = mock(IAccountGroupService.class);
    private final ICommonService scope = mock(ICommonService.class);
    private final AccountApiController api = new AccountApiController(null, null, accounts, groups, null, scope, null, null);

    @Test void missingAccountStopsBeforeGroupLookup() {
        try (var ignored = mockStatic(I18nUtil.class)) {
            assertThrows(IllegalArgumentException.class, () -> api.detail(99L));
            verifyNoInteractions(groups, scope);
        }
    }

    @Test void missingAccountCannotBeRemovedOrReachScopeChecks() {
        try (var ignored = mockStatic(I18nUtil.class)) {
            assertThrows(IllegalArgumentException.class, () -> api.remove("99"));
            verify(accounts).getById("99");
            verifyNoMoreInteractions(accounts);
            verifyNoInteractions(groups, scope);
        }
    }

    @Test void onlyAuthorizedDetailsReadTheGroup() {
        var row = new AccountPageVO();
        row.setClientId(5L);
        row.setAccountGroupId(8L);
        when(accounts.getAccountDetail(1L)).thenReturn(row);
        try (var ignored = mockStatic(I18nUtil.class)) {
            assertThrows(IllegalArgumentException.class, () -> api.detail(1L));
            verifyNoInteractions(groups);
            when(scope.operateClientAuth(5L)).thenReturn(true);
            when(groups.getAccountGroup(8L)).thenReturn(new AccountGroupEntity());
            assertSame(row, api.detail(1L).getData());
        }
    }

    @Test void pagingBreaksTiesByPrimaryKeyIncludingCustomSort() throws Exception {
        for (var entry : Map.of("Account", "a", "Orders", "o", "BagOrder", "b", "TradeRecords", "r").entrySet()) {
            String model = entry.getKey();
            String alias = entry.getValue();
            String resource = "org/trade/core/mapper/" + model + "Mapper.xml";
            var config = new MybatisConfiguration();
            try (var stream = getClass().getClassLoader().getResourceAsStream(resource)) {
                assertNotNull(stream);
                new XMLMapperBuilder(stream, config, resource, config.getSqlFragments()).parse();
            }
            var statement = config.getMappedStatement("org.trade.core.mapper." + model + "Mapper.select" + model + "Page");
            String search = Character.toLowerCase(model.charAt(0)) + model.substring(1) + "Search";
            for (String direction : new String[]{"desc", "asc"}) {
                boolean custom = direction.equals("asc");
                if (custom && model.equals("Account")) continue;
                var fields = custom ? Map.of("orderByField", "create_time", "orderBy", direction) : Map.of();
                String sql = statement.getBoundSql(Map.of(search, fields)).getSql().trim().replaceAll("\\s+", " ");
                assertTrue(sql.endsWith(alias + ".create_time " + direction + ", " + alias + ".id desc"), sql);
            }
        }
    }
}
