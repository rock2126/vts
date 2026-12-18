package org.trade.core.api;

import org.junit.jupiter.api.Test;
import org.springblade.common.utils.I18nUtil;
import org.trade.core.entity.OrdersEntity;
import org.trade.core.enums.OrderStatus;
import org.trade.core.service.IOrdersService;
import org.trade.core.serviceUtils.ICommonService;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

class OrderCancellationTest {
    private final IOrdersService orders = mock(IOrdersService.class);
    private final ICommonService permissions = mock(ICommonService.class);
    private final OrdersApiController api =
        new OrdersApiController(null, orders, null, permissions, null, null, null);

    private void pendingOrder() {
        OrdersEntity order = new OrdersEntity();
        order.setTradeAccountId(42L);
        when(orders.getById(73L)).thenReturn(order);
    }

    @Test
    void deniesForeignOrderBeforeCallingCancellation() {
        pendingOrder();
        when(permissions.operateAccountAuth(42L)).thenReturn(false);
        try (var messages = mockStatic(I18nUtil.class)) {
            assertThrows(IllegalArgumentException.class, () -> api.orderCancel(73L));
        }
        verify(permissions).operateAccountAuth(42L);
        verify(orders).getById(73L);
        verifyNoMoreInteractions(orders);
    }

    @Test
    void cancelsOnceUnderTheAuthorizedOrdersAccountLock() {
        pendingOrder();
        when(permissions.operateAccountAuth(42L)).thenReturn(true);
        when(orders.orderCancelLock(73L, 42L, OrderStatus.CANCEL, null, "手动取消")).thenReturn(true);
        try (var messages = mockStatic(I18nUtil.class)) {
            assertTrue(api.orderCancel(73L).isSuccess());
        }
        var sequence = inOrder(permissions, orders);
        sequence.verify(permissions).operateAccountAuth(42L);
        sequence.verify(orders).orderCancelLock(73L, 42L, OrderStatus.CANCEL, null, "手动取消");
        sequence.verifyNoMoreInteractions();
    }
}
