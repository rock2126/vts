package org.trade.core.feign;

import org.junit.jupiter.api.Test;
import org.springblade.core.tool.api.R;
import org.trade.core.entity.AccountEntity;
import org.trade.core.enums.MoneyRecordsType;
import org.trade.core.service.IAccountService;
import org.trade.core.service.IMoneyRecordsService;
import org.trade.core.vo.HandRechargeVO;

import java.lang.reflect.Field;
import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class AccountClientIdempotencyTest {

	private static void setField(Object target, String name, Object val) throws Exception {
		Field f = target.getClass().getDeclaredField(name);
		f.setAccessible(true);
		f.set(target, val);
	}

	@Test
	void rechargeIsIdempotentByOrderNoAndPassesAgentCommissionType() throws Exception {
		IAccountService accountService = mock(IAccountService.class);
		IMoneyRecordsService moneyRecordsService = mock(IMoneyRecordsService.class);
		AccountClientImpl client = new AccountClientImpl(null, accountService, moneyRecordsService, null, null, null, null);
		setField(client, "accountService", accountService);
		setField(client, "moneyRecordsService", moneyRecordsService);

		HandRechargeVO vo = new HandRechargeVO();
		vo.setAccountId(7001L);
		vo.setType(MoneyRecordsType.AGENT_COMMISSION);
		vo.setMoney(new BigDecimal("100.00"));
		vo.setRemark("代理佣金转入");
		vo.setOrderNo("AGENT_WD_555");

		// 首次入账：orderNo 不存在 -> 正常入账并传递 orderNo
		when(moneyRecordsService.count(any())).thenReturn(0L, 1L);
		when(accountService.accountChangeLock(eq(7001L), eq(MoneyRecordsType.AGENT_COMMISSION),
			eq(new BigDecimal("100.00")), eq("代理佣金转入"), any(), eq("AGENT_WD_555")))
			.thenReturn(new AccountEntity());

		R first = client.recharge(vo);
		assertTrue(first.isSuccess());

		// 网络超时重试：orderNo 已存在 -> 幂等返回成功，不重复加款
		R retry = client.recharge(vo);
		assertTrue(retry.isSuccess());

		verify(accountService, times(1)).accountChangeLock(
			eq(7001L), eq(MoneyRecordsType.AGENT_COMMISSION),
			eq(new BigDecimal("100.00")), eq("代理佣金转入"), any(), eq("AGENT_WD_555"));
	}
}
