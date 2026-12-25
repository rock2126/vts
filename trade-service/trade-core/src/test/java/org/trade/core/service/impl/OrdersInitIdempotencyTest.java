package org.trade.core.service.impl;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.trade.core.conf.StaticCache;
import org.trade.core.entity.AccountEntity;
import org.trade.core.entity.BagOrderEntity;
import org.trade.core.entity.OrdersEntity;
import org.trade.core.enums.BagOrderStatus;
import org.trade.core.enums.OrderStatus;
import org.trade.core.service.IAccountService;
import org.trade.core.serviceUtils.IRedisService;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class OrdersInitIdempotencyTest {

	@AfterEach
	void tearDown() {
		StaticCache.accountGroupIdMap.clear();
	}

	@Test
	void updateRedisOrderSkipsNonEntrustOrdersAndBackfillsAccountGroupCache() throws Exception {
		OrdersServiceImpl service = spy(new OrdersServiceImpl());
		IRedisService redisService = mock(IRedisService.class);
		IAccountService accountService = mock(IAccountService.class);
		inject(service, "redisService", redisService);
		inject(service, "accountService", accountService);

		OrdersEntity filled = new OrdersEntity();
		filled.setId(10L);
		filled.setTradeAccountId(100L);
		filled.setStatus(OrderStatus.FINISH);
		doReturn(filled).when(service).getById(10L);

		service.updateRedisOrder(10L, 100L);
		verify(redisService, never()).addLimitOrder(any(), any());

		OrdersEntity entrust = new OrdersEntity();
		entrust.setId(11L);
		entrust.setTradeAccountId(101L);
		entrust.setStatus(OrderStatus.ENTRUST);
		doReturn(entrust).when(service).getById(11L);

		AccountEntity acc = new AccountEntity();
		acc.setId(101L);
		acc.setAccountGroupId(7L);
		when(accountService.getAccount(101L)).thenReturn(acc);

		service.updateRedisOrder(11L, 101L);
		assertEquals(7L, StaticCache.accountGroupIdMap.get(101L));
		verify(redisService).addLimitOrder(entrust, 7L);
	}

	@Test
	void updateRedisBagOrderSkipsFinishedPositions() throws Exception {
		BagOrderServiceImpl service = spy(new BagOrderServiceImpl());
		IRedisService redisService = mock(IRedisService.class);
		inject(service, "redisService", redisService);

		BagOrderEntity closed = new BagOrderEntity();
		closed.setId(20L);
		closed.setStatus(BagOrderStatus.FINISH);
		doReturn(closed).when(service).getById(20L);

		service.updateRedisBagOrder(20L, 200L);
		verify(redisService, never()).updateBagOrder(any());

		BagOrderEntity open = new BagOrderEntity();
		open.setId(21L);
		open.setStatus(BagOrderStatus.BAG);
		doReturn(open).when(service).getById(21L);

		service.updateRedisBagOrder(21L, 200L);
		verify(redisService).updateBagOrder(open);
	}

	private static void inject(Object target, String name, Object value) throws Exception {
		Class<?> type = target.getClass();
		while (type != null) {
			try {
				Field field = type.getDeclaredField(name);
				field.setAccessible(true);
				field.set(target, value);
				return;
			} catch (NoSuchFieldException ignored) {
				type = type.getSuperclass();
			}
		}
		throw new NoSuchFieldException(name);
	}
}
