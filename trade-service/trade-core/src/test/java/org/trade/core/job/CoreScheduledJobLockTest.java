package org.trade.core.job;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.xxl.job.core.biz.model.ReturnT;
import org.junit.jupiter.api.Test;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springblade.core.redis.lock.LockType;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.redis.lock.RedisLockAspect;
import org.springblade.core.redis.lock.RedisLockClientImpl;
import org.springframework.aop.aspectj.annotation.AspectJProxyFactory;
import org.trade.core.entity.BagOrderEntity;
import org.trade.core.entity.OrdersEntity;
import org.trade.core.service.IAccountGroupService;
import org.trade.core.service.IAccountService;
import org.trade.core.service.IBagOrderService;
import org.trade.core.service.IHolidayService;
import org.trade.core.service.IOrdersService;
import org.trade.core.service.cache.SymbolConfigCache;
import org.trade.core.service.cache.SymbolConfigRefreshService;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class CoreScheduledJobLockTest {

    @Test
    void allCoreJobsDeclareNonBlockingDistributedLocks() throws Exception {
        assertNonBlockingLock(InventoryFeesJobHandler.class.getMethod("computeInventoryFees", String.class),
            InventoryFeesJobHandler.LOCK_KEY);
        assertNonBlockingLock(LimitOrderExpireJobHandler.class.getMethod("limitOrderExpire", String.class),
            LimitOrderExpireJobHandler.LOCK_KEY);
        assertNonBlockingLock(HolidayJobHandler.class.getMethod("holidayUpdate", String.class),
            HolidayJobHandler.LOCK_KEY);
        assertNonBlockingLock(SymbolConfigRepairJob.class.getMethod("reconcile"),
            SymbolConfigRepairJob.LOCK_KEY);
    }

    @Test
    void inventoryFeesJobSkipsWhenLockIsHeldByAnotherInstance() throws Exception {
        RedissonClient redisson = mock(RedissonClient.class);
        RLock rLock = mock(RLock.class);
        when(redisson.getLock(InventoryFeesJobHandler.LOCK_KEY)).thenReturn(rLock);
        when(rLock.tryLock(0L, -1L, TimeUnit.SECONDS)).thenReturn(false);
        when(rLock.isLocked()).thenReturn(true);
        when(rLock.isHeldByCurrentThread()).thenReturn(false);

        IBagOrderService bagOrderService = mock(IBagOrderService.class);
        InventoryFeesJobHandler target = new InventoryFeesJobHandler();
        setField(target, "bagOrderService", bagOrderService);
        InventoryFeesJobHandler proxy = wrapWithRedisLock(target, redisson);

        assertNull(proxy.computeInventoryFees(""));
        verifyNoInteractions(bagOrderService);
        verify(rLock, never()).unlock();
    }

    @Test
    void inventoryFeesJobExecutesAndReleasesLockEvenOnFailure() throws Exception {
        RedissonClient redisson = mock(RedissonClient.class);
        RLock rLock = mock(RLock.class);
        when(redisson.getLock(InventoryFeesJobHandler.LOCK_KEY)).thenReturn(rLock);
        when(rLock.tryLock(0L, -1L, TimeUnit.SECONDS)).thenReturn(true);
        when(rLock.isLocked()).thenReturn(true);
        when(rLock.isHeldByCurrentThread()).thenReturn(true);

        IBagOrderService bagOrderService = mock(IBagOrderService.class);
        BagOrderEntity position = new BagOrderEntity();
        position.setId(101L);
        position.setTradeAccountId(202L);
        when(bagOrderService.list(any(Wrapper.class))).thenReturn(List.of(position));
        doThrow(new RuntimeException("settlement failure"))
            .when(bagOrderService).recordInventoryFeesLock(101L, 202L);

        InventoryFeesJobHandler target = new InventoryFeesJobHandler();
        setField(target, "bagOrderService", bagOrderService);
        InventoryFeesJobHandler proxy = wrapWithRedisLock(target, redisson);

        assertThrows(IllegalStateException.class, () -> proxy.computeInventoryFees(""));
        verify(bagOrderService).recordInventoryFeesLock(101L, 202L);
        verify(rLock).unlock();
    }

    @Test
    void limitOrderExpireJobSkipsWhenLockHeldAndHandlesMissingAccountWhenAcquired() throws Exception {
        RedissonClient redisson = mock(RedissonClient.class);
        RLock rLock = mock(RLock.class);
        when(redisson.getLock(LimitOrderExpireJobHandler.LOCK_KEY)).thenReturn(rLock);
        when(rLock.tryLock(0L, -1L, TimeUnit.SECONDS)).thenReturn(false, true);
        when(rLock.isLocked()).thenReturn(true);
        when(rLock.isHeldByCurrentThread()).thenReturn(false, true);

        IOrdersService ordersService = mock(IOrdersService.class);
        IAccountService accountService = mock(IAccountService.class);
        IAccountGroupService accountGroupService = mock(IAccountGroupService.class);
        OrdersEntity order = new OrdersEntity();
        order.setId(1L);
        order.setTradeAccountId(99L);
        order.setSymbol("EURUSD");
        when(ordersService.list(any(Wrapper.class))).thenReturn(List.of(order));
        when(accountService.getAccount(99L)).thenReturn(null);

        LimitOrderExpireJobHandler target = new LimitOrderExpireJobHandler();
        setField(target, "ordersService", ordersService);
        setField(target, "accountService", accountService);
        setField(target, "accountGroupService", accountGroupService);
        LimitOrderExpireJobHandler proxy = wrapWithRedisLock(target, redisson);

        assertNull(proxy.limitOrderExpire(""));
        verifyNoInteractions(ordersService);

        assertEquals(ReturnT.SUCCESS, proxy.limitOrderExpire(""));
        verify(accountService).getAccount(99L);
        verifyNoInteractions(accountGroupService);
        verify(rLock, times(1)).unlock();
    }

    @Test
    void holidayAndSymbolRepairJobsSkipWhenLockedAndExecuteWhenAcquired() throws Exception {
        RedissonClient redisson = mock(RedissonClient.class);
        RLock holidayLock = mock(RLock.class);
        RLock repairLock = mock(RLock.class);
        when(redisson.getLock(HolidayJobHandler.LOCK_KEY)).thenReturn(holidayLock);
        when(redisson.getLock(SymbolConfigRepairJob.LOCK_KEY)).thenReturn(repairLock);

        when(holidayLock.tryLock(0L, -1L, TimeUnit.SECONDS)).thenReturn(false, true);
        when(holidayLock.isLocked()).thenReturn(true);
        when(holidayLock.isHeldByCurrentThread()).thenReturn(false, true);

        when(repairLock.tryLock(0L, -1L, TimeUnit.SECONDS)).thenReturn(false, true);
        when(repairLock.isLocked()).thenReturn(true);
        when(repairLock.isHeldByCurrentThread()).thenReturn(false, true);

        IHolidayService holidayService = mock(IHolidayService.class);
        HolidayJobHandler holidayTarget = new HolidayJobHandler();
        setField(holidayTarget, "holidayService", holidayService);
        HolidayJobHandler holidayProxy = wrapWithRedisLock(holidayTarget, redisson);

        assertNull(holidayProxy.holidayUpdate(""));
        verifyNoInteractions(holidayService);
        assertEquals(ReturnT.SUCCESS, holidayProxy.holidayUpdate(""));
        verify(holidayService, times(1)).clearOrUpdateRedisSymbolHoliday();
        verify(holidayLock, times(1)).unlock();

        SymbolConfigCache cache = mock(SymbolConfigCache.class);
        SymbolConfigRefreshService refresh = mock(SymbolConfigRefreshService.class);
        when(cache.complete()).thenReturn(false);
        SymbolConfigRepairJob repairProxy = wrapWithRedisLock(new SymbolConfigRepairJob(cache, refresh), redisson);

        repairProxy.reconcile();
        verifyNoInteractions(cache, refresh);
        repairProxy.reconcile();
        verify(refresh, times(1)).refresh();
        verify(repairLock, times(1)).unlock();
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
