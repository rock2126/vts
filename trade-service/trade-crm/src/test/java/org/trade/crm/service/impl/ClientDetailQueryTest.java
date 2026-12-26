package org.trade.crm.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import org.junit.jupiter.api.Test;
import org.springblade.common.utils.I18nUtil;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.api.R;
import org.springframework.test.util.ReflectionTestUtils;
import org.trade.core.feign.IAccountClient;
import org.trade.crm.entity.ClientGroupEntity;
import org.trade.crm.mapper.ClientMapper;
import org.trade.crm.service.IClientGroupService;
import org.trade.crm.vo.page.ClientPageVO;
import org.trade.crm.vo.search.ClientSearchVO;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class ClientDetailQueryTest {
    private final ClientServiceImpl service = new ClientServiceImpl();
    private final ClientMapper mapper = mock(ClientMapper.class);
    private final IAccountClient accounts = mock(IAccountClient.class);
    private final IClientGroupService groups = mock(IClientGroupService.class);

    ClientDetailQueryTest() {
        ReflectionTestUtils.setField(service, "baseMapper", mapper);
        ReflectionTestUtils.setField(service, "accountClient", accounts);
        ReflectionTestUtils.setField(service, "clientGroupService", groups);
    }

    @Test
    void scopedDetailDoesNotCountAndUsesTheReturnedRow() {
        try (var auth = mockStatic(AuthUtil.class); var messages = mockStatic(I18nUtil.class)) {
            auth.when(AuthUtil::getUserRole).thenReturn("client");
            auth.when(AuthUtil::getUserId).thenReturn(101L);
            when(mapper.selectClientPage(any(), any(), eq(101L))).thenAnswer(invocation -> {
                IPage<?> page = invocation.getArgument(0);
                ClientSearchVO search = invocation.getArgument(1);
                assertEquals(101L, search.getClientId());
                assertEquals(1, page.getSize());
                assertFalse(page.searchCount());
                ClientPageVO row = new ClientPageVO();
                row.setId(101L);
                row.setClientGroupId(5L);
                return List.of(row);
            });
            when(accounts.accountCount(101L)).thenReturn(R.data(List.of()));
            when(groups.getById(5L)).thenReturn(new ClientGroupEntity());
            assertEquals(101L, service.detail(101L).getId());
            verify(accounts).accountCount(101L);
        }
    }

    @Test
    void missingIdOrInvisibleRecordStopsBeforeAccountLookup() {
        try (var auth = mockStatic(AuthUtil.class); var messages = mockStatic(I18nUtil.class)) {
            auth.when(AuthUtil::getUserRole).thenReturn("ordinary");
            auth.when(AuthUtil::getUserId).thenReturn(101L);
            assertThrows(IllegalArgumentException.class, () -> service.detail(null));
            verifyNoInteractions(mapper);
            when(mapper.selectClientPage(any(), any(), eq(101L))).thenReturn(List.of());
            assertThrows(IllegalArgumentException.class, () -> service.detail(202L));
            verify(mapper).selectClientPage(any(), argThat(q -> q.getClientId().equals(202L)), eq(101L));
            verifyNoInteractions(accounts, groups);
        }
    }
}
