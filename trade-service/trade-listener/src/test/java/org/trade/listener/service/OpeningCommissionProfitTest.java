package org.trade.listener.service;

import org.junit.jupiter.api.Test;
import org.springblade.common.constant.RedisKey;
import org.trade.core.entity.BagOrderEntity;
import org.trade.listener.conf.StaticCache;
import org.trade.listener.service.impl.OrderMarginListenerImpl;
import java.math.BigDecimal;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class OpeningCommissionProfitTest {
    @Test void alreadyPaidCommissionIsExcludedFromFloatingEquity() throws Exception {
        OrderMarginListenerImpl listener=new OrderMarginListenerImpl();
        IOrderService orders=mock(IOrderService.class);
        var field=OrderMarginListenerImpl.class.getDeclaredField("orderService"); field.setAccessible(true); field.set(listener,orders);
        CountDownLatch invoked=new CountDownLatch(1);
        doAnswer(call->{ assertEquals(0,((BigDecimal)call.getArgument(8)).signum()); invoked.countDown(); return null; }).when(orders)
            .profitOrLoss(any(),any(),any(),any(),any(),any(),any(),any(),any(),any(),any(),any(),any(),any());
        String key=RedisKey.BAG_ORDER_ORDERS+":FEE_TEST:6";
        BagOrderEntity bag=new BagOrderEntity(); bag.setHandlingFees(new BigDecimal("-0.3")); bag.setPaidHandlingFees(new BigDecimal("-0.3"));
        bag.setConf("{\"contractSize\":100000,\"profitCurrency\":\"USD\"}");
        ConcurrentHashMap<Object,Object> positions=new ConcurrentHashMap<>(); positions.put("test",bag);
        StaticCache.bagOrderMap.put(key,positions);
        try { assertEquals(1,listener.orderProfitThread(BigDecimal.ONE,BigDecimal.ONE,"FEE_TEST","6")); assertTrue(invoked.await(5,TimeUnit.SECONDS)); }
        finally { StaticCache.bagOrderMap.remove(key); }
    }
}
