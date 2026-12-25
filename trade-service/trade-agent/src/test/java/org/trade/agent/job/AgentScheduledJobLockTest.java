package org.trade.agent.job;

import org.junit.jupiter.api.Test;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springblade.core.redis.lock.LockType;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.redis.lock.RedisLockAspect;
import org.springblade.core.redis.lock.RedisLockClientImpl;
import org.springframework.aop.aspectj.annotation.AspectJProxyFactory;
import org.trade.agent.service.ICommissionRecordsService;
import org.trade.agent.service.ILevelConfigService;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AgentScheduledJobLockTest {

    @Test
    void allAgentJobsDeclareNonBlockingLocksWithDistinctJobKeys() throws Exception {
        assertNonBlockingLock(RebateJob.class.getMethod("processOrderJob"), RebateJobService.LOCK_PROCESS_ORDER);
        assertNonBlockingLock(RebateJob.class.getMethod("processRebateJob"), RebateJobService.LOCK_PROCESS_REBATE);
        assertNonBlockingLock(RebateJob.class.getMethod("instantSettlementJob"), RebateJobService.LOCK_INSTANT_SETTLEMENT);

        assertNonBlockingLock(RebateJobService.class.getMethod("processOrderJob"), RebateJobService.LOCK_PROCESS_ORDER);
        assertNonBlockingLock(RebateJobService.class.getMethod("processRebateJob", String.class), RebateJobService.LOCK_PROCESS_REBATE);
        assertNonBlockingLock(RebateJobService.class.getMethod("instantSettlementJob"), RebateJobService.LOCK_INSTANT_SETTLEMENT);
        assertNonBlockingLock(RebateJobService.class.getMethod("levelPromotionDemotionJob"), RebateJobService.LOCK_LEVEL_PROMOTION_DEMOTION);

        Set<String> keys = new HashSet<>(Set.of(
            RebateJobService.LOCK_PROCESS_ORDER,
            RebateJobService.LOCK_PROCESS_REBATE,
            RebateJobService.LOCK_INSTANT_SETTLEMENT,
            RebateJobService.LOCK_LEVEL_PROMOTION_DEMOTION
        ));
        assertEquals(4, keys.size(), "Each agent scheduled job must have a distinct job-level lock key");
    }

    @Test
    void scheduledRebateJobSkipsWhenLockIsHeldByAnotherInstance() throws Exception {
        RedissonClient redisson = mock(RedissonClient.class);
        RLock orderLock = mockLockedByOther(redisson, RebateJobService.LOCK_PROCESS_ORDER);
        RLock rebateLock = mockLockedByOther(redisson, RebateJobService.LOCK_PROCESS_REBATE);
        RLock instantLock = mockLockedByOther(redisson, RebateJobService.LOCK_INSTANT_SETTLEMENT);

        RebateJobService delegate = mock(RebateJobService.class);
        RebateJob target = new RebateJob();
        setField(target, "rebateJobService", delegate);
        RebateJob proxy = wrapWithRedisLock(target, redisson);

        proxy.processOrderJob();
        proxy.processRebateJob();
        proxy.instantSettlementJob();

        verifyNoInteractions(delegate);
        verify(orderLock, never()).unlock();
        verify(rebateLock, never()).unlock();
        verify(instantLock, never()).unlock();
    }

    @Test
    void xxlJobServiceSkipsWhenLockedAndExecutesWhenLockAcquired() throws Exception {
        RedissonClient redisson = mock(RedissonClient.class);
        RLock orderLock = mock(RLock.class);
        RLock rebateLock = mock(RLock.class);
        RLock instantLock = mock(RLock.class);
        RLock levelLock = mock(RLock.class);
        when(redisson.getLock(RebateJobService.LOCK_PROCESS_ORDER)).thenReturn(orderLock);
        when(redisson.getLock(RebateJobService.LOCK_PROCESS_REBATE)).thenReturn(rebateLock);
        when(redisson.getLock(RebateJobService.LOCK_INSTANT_SETTLEMENT)).thenReturn(instantLock);
        when(redisson.getLock(RebateJobService.LOCK_LEVEL_PROMOTION_DEMOTION)).thenReturn(levelLock);

        configureAcquireThenSkip(orderLock);
        configureAcquireThenSkip(rebateLock);
        configureAcquireThenSkip(instantLock);
        configureAcquireThenSkip(levelLock);

        ICommissionRecordsService commissionService = mock(ICommissionRecordsService.class);
        ILevelConfigService levelService = mock(ILevelConfigService.class);
        RebateJobService target = new RebateJobService();
        setField(target, "commissionRecordsService", commissionService);
        setField(target, "levelConfigService", levelService);
        RebateJobService proxy = wrapWithRedisLock(target, redisson);

        proxy.processOrderJob();
        proxy.processOrderJob();
        proxy.processRebateJob("false");
        proxy.processRebateJob("false");
        proxy.instantSettlementJob();
        proxy.instantSettlementJob();
        proxy.levelPromotionDemotionJob();
        proxy.levelPromotionDemotionJob();

        verify(commissionService, times(1)).processOrderJob();
        verify(commissionService, times(1)).processRebate();
        verify(commissionService, times(1)).instantSettlement();
        verify(levelService, times(1)).levelPromotionDemotion();
        verify(orderLock, times(1)).unlock();
        verify(rebateLock, times(1)).unlock();
        verify(instantLock, times(1)).unlock();
        verify(levelLock, times(1)).unlock();
    }

    @Test
    void scheduledRebateJobReleasesLockWhenServiceThrows() throws Exception {
        RedissonClient redisson = mock(RedissonClient.class);
        RLock rebateLock = mock(RLock.class);
        when(redisson.getLock(RebateJobService.LOCK_PROCESS_REBATE)).thenReturn(rebateLock);
        when(rebateLock.tryLock(0L, -1L, TimeUnit.SECONDS)).thenReturn(true);
        when(rebateLock.isLocked()).thenReturn(true);
        when(rebateLock.isHeldByCurrentThread()).thenReturn(true);

        RebateJobService delegate = mock(RebateJobService.class);
        doThrow(new IllegalStateException("db down")).when(delegate).processRebateJob("false");
        RebateJob target = new RebateJob();
        setField(target, "rebateJobService", delegate);
        RebateJob proxy = wrapWithRedisLock(target, redisson);

        assertThrows(IllegalStateException.class, proxy::processRebateJob);
        verify(rebateLock, times(1)).unlock();
    }

    private static RLock mockLockedByOther(RedissonClient redisson, String lockKey) throws InterruptedException {
        RLock rLock = mock(RLock.class);
        when(redisson.getLock(lockKey)).thenReturn(rLock);
        when(rLock.tryLock(0L, -1L, TimeUnit.SECONDS)).thenReturn(false);
        when(rLock.isLocked()).thenReturn(true);
        when(rLock.isHeldByCurrentThread()).thenReturn(false);
        return rLock;
    }

    private static void configureAcquireThenSkip(RLock rLock) throws InterruptedException {
        when(rLock.tryLock(0L, -1L, TimeUnit.SECONDS)).thenReturn(true, false);
        when(rLock.isLocked()).thenReturn(true);
        when(rLock.isHeldByCurrentThread()).thenReturn(true, false);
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
