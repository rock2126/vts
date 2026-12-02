package org.trade.websocket.server.annotation;

import org.aspectj.lang.ProceedingJoinPoint;
import org.junit.jupiter.api.Test;
import org.springblade.core.plugin.mqtt.service.IMqttProducerService;
import org.springblade.core.redis.cache.BladeRedis;
import org.trade.websocket.bo.SocketData;
import org.trade.websocket.bo.SocketHeader;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class MonitorAspectTest {
    @Test void unavailableMonitoringDoesNotInterruptMessageDelivery() throws Throwable {
        var redis = mock(BladeRedis.class);
        var producer = mock(IMqttProducerService.class);
        var monitor = mock(Monitor.class);
        var invocation = mock(ProceedingJoinPoint.class);
        var data = new SocketData(new SocketHeader("flow", "heartbeat", "tenant", "user"), null);
        when(invocation.getArgs()).thenReturn(new Object[]{"1", data});
        when(invocation.proceed()).thenReturn(true);
        when(monitor.source()).thenReturn("websocket");
        when(redis.get(anyString())).thenThrow(new IllegalStateException());
        assertEquals(true, new MonitorAspect(producer, redis).logAroundService(invocation, monitor));
        verify(invocation).proceed();
        verifyNoInteractions(producer);
    }
}
