package org.trade.agent;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Component;
import org.trade.agent.context.BaseRecord;
import org.trade.agent.entity.*;
import org.trade.agent.enums.*;
import org.trade.agent.mapper.CommissionRecordsMapper;
import org.trade.agent.mapper.MultiLevelConfigMapper;
import org.trade.agent.mapper.TradeRecordsMapper;
import org.trade.agent.mapper.UsersClosureMapper;
import org.trade.agent.mapper.UsersMapper;
import org.trade.agent.service.IAccountGroupService;
import org.trade.agent.service.IRebateConfigService;
import org.trade.agent.service.ITradeAccountService;
import org.trade.agent.service.ITradeRecordsService;
import org.trade.agent.service.IUsersService;
import org.trade.agent.service.factory.RebateStrategyFactory;
import org.trade.agent.service.strategy.*;
import org.trade.agent.service.template.AbstractRebateTemplate;
import org.trade.agent.service.template.LevelRebateTemplate;
import org.trade.agent.service.template.MultiLevelRebateTemplate;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class RebateStrategyAndTemplateTest {

	private static void setField(Object target, String name, Object val) throws Exception {
		Class<?> c = target.getClass();
		while (c != null) {
			try {
				Field f = c.getDeclaredField(name);
				f.setAccessible(true);
				f.set(target, val);
				return;
			} catch (NoSuchFieldException e) {
				c = c.getSuperclass();
			}
		}
		throw new NoSuchFieldException(name);
	}

	private static RebateConfigEntity cfg(String val, RebateTypeEnum type) {
		RebateConfigEntity e = new RebateConfigEntity();
		e.setRebateValue(new BigDecimal(val));
		e.setRebateType(type);
		e.setStatisticPeriod(StatisticPeriodEnum.DAY);
		return e;
	}

	@Test
	void feePercentStrategyHandlesIntegerSubPercentAndThreeDecimalRates() {
		FeePercentStrategy strategy = new FeePercentStrategy();
		AgentTradeRecordsEntity r = new AgentTradeRecordsEntity();
		r.setHandlingFees(new BigDecimal("-100.00"));
		assertEquals(0, new BigDecimal("40.00").compareTo(
			strategy.calculate(cfg("40", RebateTypeEnum.FEE_PERCENTAGE), cfg("0", RebateTypeEnum.FEE_PERCENTAGE), r)));

		r.setHandlingFees(new BigDecimal("1000.00"));
		assertEquals(0, new BigDecimal("5.00").compareTo(
			strategy.calculate(cfg("0.50", RebateTypeEnum.FEE_PERCENTAGE), cfg("0.00", RebateTypeEnum.FEE_PERCENTAGE), r)));
		assertEquals(0, new BigDecimal("123.45").compareTo(
			strategy.calculate(cfg("12.345", RebateTypeEnum.FEE_PERCENTAGE), cfg("0.000", RebateTypeEnum.FEE_PERCENTAGE), r)));

		r.setHandlingFees(new BigDecimal("-50.00"));
		assertEquals(0, new BigDecimal("7.50").compareTo(
			strategy.calculate(cfg("40.00", RebateTypeEnum.FEE_PERCENTAGE), cfg("25.00", RebateTypeEnum.FEE_PERCENTAGE), r)));
	}

	@Test
	void fixedAmountStrategyComputesDifferentialSelfTradeAndPreservesMicroAmount() {
		FixedAmountStrategy strategy = new FixedAmountStrategy();
		AgentTradeRecordsEntity r = new AgentTradeRecordsEntity();
		r.setTradeVolume(new BigDecimal("3.00"));
		assertEquals(0, new BigDecimal("12").compareTo(
			strategy.calculate(cfg("6", RebateTypeEnum.FIXED_AMOUNT), cfg("2", RebateTypeEnum.FIXED_AMOUNT), r)));
		assertEquals(0, new BigDecimal("12").compareTo(
			strategy.calculate(cfg("10", RebateTypeEnum.FIXED_AMOUNT), cfg("6", RebateTypeEnum.FIXED_AMOUNT), r)));
		assertEquals(0, new BigDecimal("18").compareTo(
			strategy.calculate(cfg("6", RebateTypeEnum.FIXED_AMOUNT), null, r)));

		// 高精度微额 0.0004 * 10 = 0.0040 必须完整保留，不得丢弃
		AgentTradeRecordsEntity micro = new AgentTradeRecordsEntity();
		micro.setTradeVolume(new BigDecimal("0.0004"));
		BigDecimal microResult = strategy.calculate(cfg("10", RebateTypeEnum.FIXED_AMOUNT), null, micro);
		assertEquals(0, new BigDecimal("0.0040").compareTo(microResult));
	}

	@Test
	void netDepositAndProfitLossStrategiesRegisteredAndAccurate() {
		assertTrue(NetDepositPercentageStrategy.class.isAnnotationPresent(Component.class));
		assertTrue(ProfitLossPercentageStrategy.class.isAnnotationPresent(Component.class));
		assertEquals("netDepositPercentageStrategy", StrategyEnum.NETDEPOSIT.getBeanName());
		assertEquals("profitLossPercentageStrategy", StrategyEnum.PROFITLOSS.getBeanName());
		assertEquals("手续费百分比", StrategyEnum.FEEPERCENT.getDesc());
		assertEquals("固定金额", StrategyEnum.FIXEDAMOUNT.getDesc());

		NetDepositPercentageStrategy netStrategy = new NetDepositPercentageStrategy();
		AgentTradeRecordsEntity posNet = new AgentTradeRecordsEntity();
		posNet.setNetDeposit(new BigDecimal("1000"));
		assertEquals(0, new BigDecimal("100").compareTo(
			netStrategy.calculate(cfg("10", RebateTypeEnum.NET_DEPOSIT_PERCENTAGE), cfg("0", RebateTypeEnum.NET_DEPOSIT_PERCENTAGE), posNet)));

		AgentTradeRecordsEntity negNet = new AgentTradeRecordsEntity();
		negNet.setNetDeposit(new BigDecimal("-500"));
		assertEquals(0, BigDecimal.ZERO.compareTo(
			netStrategy.calculate(cfg("10", RebateTypeEnum.NET_DEPOSIT_PERCENTAGE), cfg("0", RebateTypeEnum.NET_DEPOSIT_PERCENTAGE), negNet)));

		ProfitLossPercentageStrategy pnlStrategy = new ProfitLossPercentageStrategy();
		AgentTradeRecordsEntity loss = new AgentTradeRecordsEntity();
		loss.setRealizedProfitLoss(new BigDecimal("-500"));
		assertEquals(0, new BigDecimal("100").compareTo(
			pnlStrategy.calculate(cfg("20", RebateTypeEnum.PROFIT_LOSS_PERCENTAGE), cfg("0", RebateTypeEnum.PROFIT_LOSS_PERCENTAGE), loss)));

		AgentTradeRecordsEntity profit = new AgentTradeRecordsEntity();
		profit.setRealizedProfitLoss(new BigDecimal("500"));
		assertEquals(0, BigDecimal.ZERO.compareTo(
			pnlStrategy.calculate(cfg("20", RebateTypeEnum.PROFIT_LOSS_PERCENTAGE), cfg("0", RebateTypeEnum.PROFIT_LOSS_PERCENTAGE), profit)));
	}

	@Test
	void abstractTemplatePreservesTradeDirectionMicroAmountAndEnforcesIdempotency() throws Exception {
		CommissionRecordsMapper commMapper = mock(CommissionRecordsMapper.class);
		IUsersService usersService = mock(IUsersService.class);
		UsersEntity agent = new UsersEntity();
		agent.setId(1L); agent.setUserName("AgentA");
		UsersEntity customer = new UsersEntity();
		customer.setId(2L); customer.setUserName("CustD"); customer.setUserUid("UID2");
		when(usersService.getById(1L)).thenReturn(agent);
		when(usersService.getById(2L)).thenReturn(customer);
		when(commMapper.selectCount(any())).thenReturn(0L, 0L, 1L);

		AbstractRebateTemplate tpl = new AbstractRebateTemplate() {
			@Override protected RebateConfigEntity getRebateConfig(BaseRecord r) { return null; }
			@Override protected List<RebateConfigEntity> getSubordinateConfig(BaseRecord r, RebateConfigEntity c) { return Collections.emptyList(); }
			@Override protected String getLevelMode() { return LevelTypeEnum.MULTIPLE.getType(); }
			@Override protected void updateOriginalRecordStatus(BaseRecord r) {}
			void invokeGenerate(BaseRecord r, RebateConfigEntity c, BigDecimal amount) {
				generateCommissionRecord(r, c, amount);
			}
		};
		setField(tpl, "commissionMapper", commMapper);
		setField(tpl, "usersService", usersService);

		AgentTradeRecordsEntity buy = new AgentTradeRecordsEntity();
		buy.setUserId(2L); buy.setCurrentAgentId(1L); buy.setOrderNo("ORD-1");
		buy.setTradeDirection(TradeDirectionEnum.BUY);
		buy.setTradeVolume(new BigDecimal("2.50"));
		buy.setCreateTime(new Date());

		AgentTradeRecordsEntity sell = new AgentTradeRecordsEntity();
		sell.setUserId(2L); sell.setCurrentAgentId(1L); sell.setOrderNo("ORD-2");
		sell.setTradeDirection(TradeDirectionEnum.SELL);
		sell.setTradeVolume(new BigDecimal("1.50"));
		sell.setCreateTime(new Date());

		RebateConfigEntity fixedCfg = cfg("10", RebateTypeEnum.FIXED_AMOUNT);
		Method invokeGen = tpl.getClass().getDeclaredMethod("invokeGenerate", BaseRecord.class, RebateConfigEntity.class, BigDecimal.class);
		invokeGen.setAccessible(true);
		invokeGen.invoke(tpl, buy, fixedCfg, new BigDecimal("0.0040"));
		invokeGen.invoke(tpl, sell, fixedCfg, new BigDecimal("15.00"));
		// 重复提交 ORD-1（selectCount 返回 1）应被幂等拦截
		invokeGen.invoke(tpl, buy, fixedCfg, new BigDecimal("0.0040"));

		ArgumentCaptor<CommissionRecordsEntity> cap = ArgumentCaptor.forClass(CommissionRecordsEntity.class);
		verify(commMapper, times(2)).insert(cap.capture());
		List<CommissionRecordsEntity> inserted = cap.getAllValues();
		assertEquals(TradeDirectionEnum.BUY, inserted.get(0).getTradeDirection());
		assertEquals(0, new BigDecimal("0.0040").compareTo(inserted.get(0).getRebateCommission()));
		assertEquals(TradeDirectionEnum.SELL, inserted.get(1).getTradeDirection());
	}

	@Test
	void levelRebateTemplateProcessesCleanlyAndRespectsBindTimeAnchor() throws Exception {
		LevelRebateTemplate tpl = new LevelRebateTemplate();
		UsersMapper usersMapper = mock(UsersMapper.class);
		TradeRecordsMapper tradeMapper = mock(TradeRecordsMapper.class);
		ITradeAccountService accSvc = mock(ITradeAccountService.class);
		IAccountGroupService grpSvc = mock(IAccountGroupService.class);
		IRebateConfigService rebSvc = mock(IRebateConfigService.class);
		RebateStrategyFactory factory = mock(RebateStrategyFactory.class);
		CommissionRecordsMapper commMapper = mock(CommissionRecordsMapper.class);
		IUsersService usersSvc = mock(IUsersService.class);

		Date bindTime = new Date(1_700_000_000_000L);
		UsersEntity customer = new UsersEntity();
		customer.setId(2L); customer.setAgentId(1L); customer.setBindTime(bindTime);
		UsersEntity agent = new UsersEntity();
		agent.setId(1L); agent.setLevelId(10L); agent.setUserName("Agent1");
		when(usersMapper.selectById(2L)).thenReturn(customer);
		when(usersMapper.selectById(1L)).thenReturn(agent);
		when(usersSvc.getById(1L)).thenReturn(agent);
		when(usersSvc.getById(2L)).thenReturn(customer);

		AgentTradeAccountEntity acc = new AgentTradeAccountEntity();
		acc.setId(100L); acc.setAccountGroupId(200L); acc.setName("AccNameNotGroup");
		when(accSvc.getById(100L)).thenReturn(acc);
		AgentAccountGroupEntity grp = new AgentAccountGroupEntity();
		grp.setId(200L); grp.setGroupName("Standard");
		when(grpSvc.getById(200L)).thenReturn(grp);
		when(rebSvc.findBestMatch(10L, "Standard", "XAUUSD")).thenReturn(cfg("5", RebateTypeEnum.FIXED_AMOUNT));
		when(factory.getStrategy(RebateTypeEnum.FIXED_AMOUNT)).thenReturn(new FixedAmountStrategy());
		when(commMapper.selectCount(any())).thenReturn(0L);

		setField(tpl, "agentUserMapper", usersMapper);
		setField(tpl, "tradeRecordsMapper", tradeMapper);
		setField(tpl, "tradeAccountService", accSvc);
		setField(tpl, "accountGroupService", grpSvc);
		setField(tpl, "rebateConfigService", rebSvc);
		setField(tpl, "strategyFactory", factory);
		setField(tpl, "commissionMapper", commMapper);
		setField(tpl, "usersService", usersSvc);

		// 绑代前的历史订单不追算（E-01）
		AgentTradeRecordsEntity beforeBind = new AgentTradeRecordsEntity();
		beforeBind.setUserId(2L); beforeBind.setTradeAccountId(100L); beforeBind.setSymbol("XAUUSD");
		beforeBind.setTradeVolume(new BigDecimal("2")); beforeBind.setOrderNo("PRE-1");
		beforeBind.setCreateTime(new Date(bindTime.getTime() - 10_000L));
		tpl.process(beforeBind);
		verify(commMapper, never()).insert(any(CommissionRecordsEntity.class));

		// 绑代后的订单正常计佣，不抛 NPE
		AgentTradeRecordsEntity afterBind = new AgentTradeRecordsEntity();
		afterBind.setUserId(2L); afterBind.setTradeAccountId(100L); afterBind.setSymbol("XAUUSD");
		afterBind.setTradeVolume(new BigDecimal("2")); afterBind.setOrderNo("POST-1");
		afterBind.setTradeDirection(TradeDirectionEnum.BUY);
		afterBind.setCreateTime(new Date(bindTime.getTime() + 10_000L));
		tpl.process(afterBind);
		verify(commMapper, times(1)).insert(any(CommissionRecordsEntity.class));
	}

	@Test
	@SuppressWarnings("unchecked")
	void multiLevelTemplateSetsExpireOnExactKeyAndReleasesLockOnFailure() throws Exception {
		MultiLevelRebateTemplate tpl = new MultiLevelRebateTemplate();
		RedisTemplate<Object, Object> redis = mock(RedisTemplate.class);
		ValueOperations<Object, Object> valOps = mock(ValueOperations.class);
		when(redis.opsForValue()).thenReturn(valOps);
		when(valOps.increment(any(), eq(1L))).thenReturn(1L);
		when(valOps.decrement(any())).thenReturn(0L);

		IUsersService usersSvc = mock(IUsersService.class);
		UsersClosureMapper closureMapper = mock(UsersClosureMapper.class);
		ITradeAccountService tradeAccSvc = mock(ITradeAccountService.class);
		ITradeRecordsService tradeRecSvc = mock(ITradeRecordsService.class);

		when(usersSvc.getById(2L)).thenReturn(new UsersEntity());
		when(closureMapper.findAncestors(2L)).thenReturn(Arrays.asList(101L, 202L));
		when(tradeAccSvc.getById(any())).thenThrow(new RuntimeException("simulated db error"));

		setField(tpl, "redisTemplate", redis);
		setField(tpl, "usersService", usersSvc);
		setField(tpl, "closureMapper", closureMapper);
		setField(tpl, "tradeAccountService", tradeAccSvc);
		setField(tpl, "tradeRecordsService", tradeRecSvc);

		AgentTradeRecordsEntity rec = new AgentTradeRecordsEntity();
		rec.setUserId(2L); rec.setTradeAccountId(100L);
		assertThrows(RuntimeException.class, () -> tpl.process(rec));

		// 验证 TTL 绑定到带 ancestorId 的精确 Key，且异常时 finally 仍释放锁（E-05）
		verify(redis).expire("agent:process:commission:count101", 300L, TimeUnit.SECONDS);
		verify(redis).expire("agent:process:commission:count202", 300L, TimeUnit.SECONDS);
		verify(redis).delete("agent:process:commission:count101");
		verify(redis).delete("agent:process:commission:count202");
	}
}
