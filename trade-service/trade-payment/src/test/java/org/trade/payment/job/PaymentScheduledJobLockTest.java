package org.trade.payment.job;

import com.xxl.job.core.biz.model.ReturnT;
import org.junit.jupiter.api.Test;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springblade.core.redis.lock.LockType;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.redis.lock.RedisLockAspect;
import org.springblade.core.redis.lock.RedisLockClientImpl;
import org.springframework.aop.aspectj.annotation.AspectJProxyFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.trade.payment.common.PaymentMessagePluginService;
import org.trade.payment.entity.CallbackLogEntity;
import org.trade.payment.mapper.CallbackLogMapper;
import org.trade.payment.service.CallbackInboxService;
import org.trade.payment.service.IDepositOrderService;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class PaymentScheduledJobLockTest {

    @Test
    void allPaymentJobsDeclareNonBlockingDistributedLocks() throws Exception {
        assertNonBlockingLock(PaymentCallbackRetryJob.class.getMethod("retry"), PaymentCallbackRetryJob.LOCK_KEY);
        assertNonBlockingLock(DepositOrderJobHandler.class.getMethod("updateOrdertatus", String.class),
            DepositOrderJobHandler.LOCK_UPDATE_ORDER_STATUS);
        assertNonBlockingLock(DepositOrderJobHandler.class.getMethod("updateOtcOrdertatus", String.class),
            DepositOrderJobHandler.LOCK_UPDATE_OTC_ORDER_STATUS);
        assertNonBlockingLock(DepositOrderJobHandler.class.getMethod("updateResourceStatus", String.class),
            DepositOrderJobHandler.LOCK_UPDATE_RESOURCE_STATUS);
    }

    @Test
    void paymentCallbackRetryJobSkipsWhenLockedAndHandlesNullOrFailedRecordWhenAcquired() throws Exception {
        RedissonClient redisson = mock(RedissonClient.class);
        RLock rLock = mock(RLock.class);
        when(redisson.getLock(PaymentCallbackRetryJob.LOCK_KEY)).thenReturn(rLock);
        when(rLock.tryLock(0L, -1L, TimeUnit.SECONDS)).thenReturn(false, true);
        when(rLock.isLocked()).thenReturn(true);
        when(rLock.isHeldByCurrentThread()).thenReturn(false, true);

        JdbcTemplate jdbc = mock(JdbcTemplate.class);
        CallbackLogMapper logs = mock(CallbackLogMapper.class);
        CallbackInboxService inbox = mock(CallbackInboxService.class);
        PaymentMessagePluginService plugin = mock(PaymentMessagePluginService.class);

        CallbackLogEntity valid = new CallbackLogEntity();
        valid.setId(20L);
        when(jdbc.queryForList(anyString(), eq(Long.class))).thenReturn(List.of(10L, 20L));
        when(logs.selectById(10L)).thenReturn(null);
        when(logs.selectById(20L)).thenReturn(valid);
        doThrow(new RuntimeException("transient failure")).when(plugin).handle(valid);

        PaymentCallbackRetryJob proxy = wrapWithRedisLock(new PaymentCallbackRetryJob(jdbc, logs, inbox, plugin), redisson);

        proxy.retry();
        verifyNoInteractions(jdbc, logs, inbox, plugin);
        verify(rLock, never()).unlock();

        proxy.retry();
        verify(plugin, times(1)).handle(valid);
        verify(inbox, times(1)).failed(20L);
        verify(inbox, never()).failed(10L);
        verify(rLock, times(1)).unlock();
    }

    @Test
    void depositOrderJobHandlerSkipsWhenLockedAndExecutesWhenAcquired() throws Exception {
        RedissonClient redisson = mock(RedissonClient.class);
        RLock orderLock = mock(RLock.class);
        RLock otcLock = mock(RLock.class);
        RLock resourceLock = mock(RLock.class);
        when(redisson.getLock(DepositOrderJobHandler.LOCK_UPDATE_ORDER_STATUS)).thenReturn(orderLock);
        when(redisson.getLock(DepositOrderJobHandler.LOCK_UPDATE_OTC_ORDER_STATUS)).thenReturn(otcLock);
        when(redisson.getLock(DepositOrderJobHandler.LOCK_UPDATE_RESOURCE_STATUS)).thenReturn(resourceLock);

        configureSkipThenAcquire(orderLock);
        configureSkipThenAcquire(otcLock);
        configureSkipThenAcquire(resourceLock);

        IDepositOrderService depositOrderService = mock(IDepositOrderService.class);
        DepositOrderJobHandler target = new DepositOrderJobHandler();
        setField(target, "depositOrderService", depositOrderService);
        DepositOrderJobHandler proxy = wrapWithRedisLock(target, redisson);

        assertNull(proxy.updateOrdertatus("p1"));
        assertNull(proxy.updateOtcOrdertatus("p2"));
        assertNull(proxy.updateResourceStatus("p3"));
        verifyNoInteractions(depositOrderService);

        assertEquals(ReturnT.SUCCESS, proxy.updateOrdertatus("p1"));
        assertEquals(ReturnT.SUCCESS, proxy.updateOtcOrdertatus("p2"));
        assertEquals(ReturnT.SUCCESS, proxy.updateResourceStatus("p3"));
        verify(depositOrderService, times(1)).updateOrdertatus("p1");
        verify(depositOrderService, times(1)).updateOtcOrdertatus("p2");
        verify(depositOrderService, times(1)).updateResourceStatus("p3");
        verify(orderLock, times(1)).unlock();
        verify(otcLock, times(1)).unlock();
        verify(resourceLock, times(1)).unlock();
    }

    private static void configureSkipThenAcquire(RLock rLock) throws InterruptedException {
        when(rLock.tryLock(0L, -1L, TimeUnit.SECONDS)).thenReturn(false, true);
        when(rLock.isLocked()).thenReturn(true);
        when(rLock.isHeldByCurrentThread()).thenReturn(false, true);
    }

    private static void assertNonBlockingLock(Method method, String expectedKey) {
        RedisLock annotation = method.getAnnotation(RedisLock.class);
        assertNotNull(annotation, "Missing @RedisLock on " + method.getDeclaringClass().getSimpleName() + "." + method.getName());
        assertEquals(expectedKey, annotation.value());
        assertEquals(0L, annotation.waitTime());
        assertEquals(-1L, annotation.leaseTime());
        assertEquals(LockType.REENTRANT, annotation.type());
    }

    private static <T> T wrapWithRedisLock(T target, RedissonClient redisson) {
        AspectJProxyFactory factory = new AspectJProxyFactory(target);
        factory.setProxyTargetClass(true);
        factory.addAspect(new RedisLockAspect(new RedisLockClientImpl(redisson)));
        return factory.getProxy();
    }

    private static void setField(Object target, String name, Object value) throws Exception {
        Field field = target.getClass().getDeclaredField(name);
        field.setAccessible(true);
        field.set(target, value);
    }
}
