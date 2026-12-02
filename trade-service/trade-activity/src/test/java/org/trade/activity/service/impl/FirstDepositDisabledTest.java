package org.trade.activity.service.impl;

import org.junit.jupiter.api.Test;
import org.trade.activity.service.IFirstDepositConfigService;
import org.trade.activity.vo.FirstDepositConfigVO;
import org.trade.activity.vo.TradeRecordsMsgDTO;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class FirstDepositDisabledTest {
    @Test void absentAndDisabledConfigurationsSkipSettlement() throws Exception {
        for (FirstDepositConfigVO config : new FirstDepositConfigVO[]{null,new FirstDepositConfigVO()}) {
            FirstDepositOrderServiceImpl service=new FirstDepositOrderServiceImpl();
            IFirstDepositConfigService configs=mock(IFirstDepositConfigService.class);
            when(configs.firstDepositConfigQuery()).thenReturn(config);
            var f=service.getClass().getDeclaredField("firstDepositConfigService");f.setAccessible(true);f.set(service,configs);
            // 未注入结算DAO和资金客户端：未启用活动时不得访问它们。
            assertTrue(service.activityOrderHandler(new org.trade.activity.vo.DepositParamVO()));
            assertTrue(service.tradeOrderHandler(new TradeRecordsMsgDTO()));
        }
    }
}
