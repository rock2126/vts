package org.trade.activity.mq;

import org.junit.jupiter.api.Test;
import org.springframework.amqp.ImmediateRequeueAmqpException;
import org.trade.activity.service.IFirstDepositOrderService;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class FirstDepositActivityQueueHandlerTest {
    @Test void acknowledgesOnlyAfterSuccessAndRequeuesLockTimeout() {
        var service = mock(IFirstDepositOrderService.class);
        when(service.activityOrderHandler(any())).thenReturn(null, true);
        var handler = new FirstDepositActivityQueueHandler(service);
        assertThrows(ImmediateRequeueAmqpException.class, () -> handler.accrue("{}"));
        assertDoesNotThrow(() -> handler.accrue("{}"));
    }

    @Test void tradeFailurePropagatesToTheContainerBeforeAcknowledgement() {
        var service = mock(IFirstDepositOrderService.class);
        when(service.tradeOrderHandler(any())).thenThrow(new IllegalStateException("credit pending"));
        var handler = new TradeOrderQueueHandler(service);
        assertThrows(IllegalStateException.class, () -> handler.settle("{}"));
    }
}
