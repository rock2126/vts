package org.trade.agent;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.secure.BladeUser;
import org.springblade.core.secure.annotation.PreAuth;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.constant.RoleConstant;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.trade.agent.api.*;
import org.trade.agent.conf.GlobalControllerAdvice;
import org.trade.agent.count.AgentClosureRelation;
import org.trade.agent.count.AgentFundStats;
import org.trade.agent.count.AgentTradeStats;
import org.trade.agent.dto.*;
import org.trade.agent.entity.*;
import org.trade.agent.enums.*;
import org.trade.agent.mapper.*;
import org.trade.agent.service.ISettingsService;
import org.trade.agent.service.ITradeAccountService;
import org.trade.agent.service.IUsersService;
import org.trade.agent.service.IWithdrawalRecordService;
import org.trade.agent.service.impl.*;
import org.trade.agent.service.template.MultiLevelRebateTemplate;
import org.trade.agent.vo.AgentCommissionRecordsVO;
import org.trade.agent.vo.AgentCountDataVO;
import org.trade.core.enums.MoneyRecordsType;
import org.trade.core.feign.IAccountClient;
import org.trade.core.vo.HandRechargeVO;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.math.BigDecimal;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class LedgerWithdrawalAndSecurityTest {

	@BeforeAll
	static void initMybatisTables() {
		MybatisConfiguration cfg = new MybatisConfiguration();
		MapperBuilderAssistant assistant = new MapperBuilderAssistant(cfg, "");
		TableInfoHelper.initTableInfo(assistant, UsersEntity.class);
		TableInfoHelper.initTableInfo(assistant, WithdrawalRecordEntity.class);
		TableInfoHelper.initTableInfo(assistant, CommissionRecordsEntity.class);
	}

	@AfterEach
	void clearAuth() {
		RequestContextHolder.resetRequestAttributes();
	}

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

	private static void mockAuthUser(Long userId) {
		BladeUser user = new BladeUser();
		user.setUserId(userId);
		user.setUserName("agent_" + userId);
		user.setAccount("agent_" + userId);
		HttpServletRequest req = mock(HttpServletRequest.class);
		when(req.getAttribute("_BLADE_USER_REQUEST_ATTR_")).thenReturn(user);
		RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(req));
	}

	@Test
	void moneyChangeCreditsFirstDepositWhenInitialBalanceIsNull() throws Exception {
		UsersEntity stored = new UsersEntity();
		stored.setId(1001L);
		stored.setMoney(null);

		UsersMapper mapper = mock(UsersMapper.class);
		when(mapper.selectById(1001L)).thenReturn(stored);
		when(mapper.insertOrUpdate(any(UsersEntity.class))).thenReturn(true);
		when(mapper.updateById(any(UsersEntity.class))).thenReturn(1);

		UsersServiceImpl svc = new UsersServiceImpl();
		setField(svc, "baseMapper", mapper);

		MoneyChangeDTO dto = new MoneyChangeDTO();
		dto.setId(1001L);
		dto.setMoney(new BigDecimal("100.00"));
		svc.moneyChange(dto);
		assertEquals(0, new BigDecimal("100.00").compareTo(stored.getMoney()));
	}

	@Test
	void agentDataCountSubtractsWithdrawalAndPreservesScopeWithEndTime() throws Exception {
		mockAuthUser(10L);
		UsersServiceImpl svc = new UsersServiceImpl();
		UsersClosureMapper closureMapper = mock(UsersClosureMapper.class);
		FundRecordsMapper fundMapper = mock(FundRecordsMapper.class);
		TradeRecordsMapper tradeMapper = mock(TradeRecordsMapper.class);
		CommissionRecordsMapper commMapper = mock(CommissionRecordsMapper.class);
		UsersMapper usersMapper = mock(UsersMapper.class);

		AgentClosureRelation rel = new AgentClosureRelation();
		rel.setAncestor(10L); rel.setDescendant(20L);
		when(closureMapper.getDescendantsByAncestors(Collections.singletonList(10L))).thenReturn(Collections.singletonList(rel));
		AgentFundStats fs = new AgentFundStats();
		fs.setTotalDeposit(new BigDecimal("1000.00"));
		fs.setTotalWithdrawal(new BigDecimal("300.00"));
		when(fundMapper.selectOneFundStatsByUserIdsAndTime(any(), any())).thenReturn(fs);
		when(tradeMapper.selectOneTradeStatsByUserIdsAndTime(any(), any())).thenReturn(new AgentTradeStats());
		when(commMapper.getTotalCommissionByTime(any())).thenReturn(new AgentCommissionRecordsVO());
		when(usersMapper.getNextAgentCount(any())).thenAnswer(inv -> {
			UsersDTO passed = inv.getArgument(0);
			assertEquals(10L, passed.getUserId());
			return 1;
		});
		when(closureMapper.selectNextCount(any())).thenReturn(2);

		setField(svc, "usersClosureMapper", closureMapper);
		setField(svc, "agentFundRecordMapper", fundMapper);
		setField(svc, "tradeRecordsMapper", tradeMapper);
		setField(svc, "agentCommissionMapper", commMapper);
		setField(svc, "baseMapper", usersMapper);

		UsersDTO q = new UsersDTO();
		q.setEndTime("2026-12-25");
		AgentCountDataVO vo = svc.agentDataCount(q);
		assertEquals(0, new BigDecimal("700.00").compareTo(vo.getNetDeposit()));
		assertEquals(1, vo.getNumberOfInvited());
	}

	@Test
	@SuppressWarnings("unchecked")
	void verifyCheckCodeEnforcesProdStrictnessAndAllowsUniversalCodeOnlyInTestEnv() throws Exception {
		RedisTemplate<Object, Object> redis = mock(RedisTemplate.class);
		ValueOperations<Object, Object> valOps = mock(ValueOperations.class);
		when(redis.opsForValue()).thenReturn(valOps);
		when(valOps.get("k1")).thenReturn(654321);

		UsersServiceImpl svc = new UsersServiceImpl();
		setField(svc, "redisTemplate", redis);
		setField(svc, "testUniversalCode", "123456");

		// 生产环境（testUniversalCodeEnabled=false）：严禁万能码 123456，校验真实码并一次性销毁
		setField(svc, "testUniversalCodeEnabled", false);
		assertThrows(IllegalArgumentException.class, () -> svc.verifyCheckCode("k1", "123456"));
		assertDoesNotThrow(() -> svc.verifyCheckCode("k1", "654321"));
		verify(redis, times(1)).delete("k1");

		// 测试环境（testUniversalCodeEnabled=true）：允许测试万能码 123456
		setField(svc, "testUniversalCodeEnabled", true);
		assertDoesNotThrow(() -> svc.verifyCheckCode("k_missing", "123456"));
	}

	@Test
	void batchSettlementAccumulatesRunningBalancesPerAgent() throws Exception {
		UsersEntity agent = new UsersEntity();
		agent.setId(50L); agent.setUserUid("A50"); agent.setUserName("Agent50");
		agent.setMoney(null); // 同步验证初始余额为 null 时不抛 NPE

		IUsersService usersSvc = mock(IUsersService.class);
		when(usersSvc.getById(50L)).thenReturn(agent);
		when(usersSvc.moneyChange(any())).thenAnswer(inv -> {
			MoneyChangeDTO d = inv.getArgument(0);
			BigDecimal cur = agent.getMoney() != null ? agent.getMoney() : BigDecimal.ZERO;
			agent.setMoney(cur.add(d.getMoney()));
			return true;
		});

		List<WithdrawalRecordEntity> savedLogs = new ArrayList<>();
		IWithdrawalRecordService wSvc = mock(IWithdrawalRecordService.class);
		when(wSvc.saveBatch(anyCollection())).thenAnswer(inv -> {
			savedLogs.addAll(inv.getArgument(0));
			return true;
		});

		CommissionRecordsServiceImpl commSvc = spy(new CommissionRecordsServiceImpl());
		doReturn(true).when(commSvc).updateBatchById(anyCollection());
		setField(commSvc, "usersService", usersSvc);
		setField(commSvc, "withdrawalRecordService", wSvc);

		List<CommissionRecordsEntity> batch = new ArrayList<>();
		for (String amt : new String[]{"1.25", "2.50", "3.00"}) {
			CommissionRecordsEntity r = new CommissionRecordsEntity();
			r.setAgentId(50L);
			r.setRebateCommission(new BigDecimal(amt));
			r.setStatisticPeriod(StatisticPeriodEnum.DAY);
			batch.add(r);
		}
		commSvc.processRecords(batch, StatisticPeriodEnum.DAY);

		assertEquals(3, savedLogs.size());
		assertEquals(0, new BigDecimal("1.25").compareTo(savedLogs.get(0).getRemainingBalance()));
		assertEquals(0, new BigDecimal("3.75").compareTo(savedLogs.get(1).getRemainingBalance()));
		assertEquals(0, new BigDecimal("6.75").compareTo(savedLogs.get(2).getRemainingBalance()));
		assertEquals(0, new BigDecimal("6.75").compareTo(agent.getMoney()));
	}

	@Test
	@SuppressWarnings("unchecked")
	void submitWithdrawalChecksEmptySettingsOwnershipUsesAgentCommissionAndRollsBackQuotaOnFail() throws Exception {
		mockAuthUser(70L);
		WithdrawalRecordServiceImpl wSvc = new WithdrawalRecordServiceImpl();
		SettingsMapper settingsMapper = mock(SettingsMapper.class);
		ISettingsService settingsSvc = mock(ISettingsService.class);
		when(settingsSvc.getBaseMapper()).thenReturn(settingsMapper);
		when(settingsMapper.selectList(any())).thenReturn(Collections.emptyList());
		setField(wSvc, "settingsService", settingsSvc);

		// 1. 空配置应返回业务异常而非 IndexOutOfBoundsException
		WithdrawalRequestDTO req = new WithdrawalRequestDTO();
		req.setTradeAccountId(888L);
		IllegalArgumentException emptyEx = assertThrows(IllegalArgumentException.class, () -> wSvc.submitWithdrawal(req));
		assertTrue(emptyEx.getMessage().contains("未找到提现配置"));

		// 2. 校验目标交易账户归属（防 IDOR）
		SettingsEntity setting = new SettingsEntity();
		setting.setMinWithdrawAmount(new BigDecimal("10.00"));
		setting.setWithdrawAuditMode(WithdrawAuditModeEnum.AUTOAUDIT);
		setting.setMaxAutoAuditAmount(new BigDecimal("500.00"));
		setting.setWithdrawFrequency(WithdrawFrequencyEnum.DAYONE);
		when(settingsMapper.selectList(any())).thenReturn(Collections.singletonList(setting));

		UsersEntity agent = new UsersEntity();
		agent.setId(70L); agent.setUserUid("A70"); agent.setUserName("Agent70");
		agent.setMoney(new BigDecimal("100.00"));
		IUsersService usersSvc = mock(IUsersService.class);
		when(usersSvc.getById(70L)).thenReturn(agent);
		ITradeAccountService tradeAccSvc = mock(ITradeAccountService.class);
		AgentTradeAccountEntity ownedAcc = new AgentTradeAccountEntity();
		ownedAcc.setId(7001L); ownedAcc.setUserId(70L);
		when(tradeAccSvc.selectTradeAccountList(70L)).thenReturn(Collections.singletonList(ownedAcc));

		setField(wSvc, "usersService", usersSvc);
		setField(wSvc, "tradeAccountService", tradeAccSvc);

		WithdrawalRequestDTO foreignReq = new WithdrawalRequestDTO();
		foreignReq.setTradeAccountId(999999L);
		IllegalArgumentException idorEx = assertThrows(IllegalArgumentException.class, () -> wSvc.submitWithdrawal(foreignReq));
		assertTrue(idorEx.getMessage().contains("非本人账户"));

		// 3. 本人账户自动审核成功：使用 AGENT_COMMISSION、带 orderNo 幂等键、设置 withdrawalTime
		RedisTemplate<Object, Object> redis = mock(RedisTemplate.class);
		ValueOperations<Object, Object> valOps = mock(ValueOperations.class);
		when(redis.opsForValue()).thenReturn(valOps);
		when(valOps.increment(any(), eq(1L))).thenReturn(1L);
		IAccountClient accClient = mock(IAccountClient.class);
		when(accClient.recharge(any())).thenReturn(R.status(true));
		WithdrawalRecordMapper wMapper = mock(WithdrawalRecordMapper.class);
		when(wMapper.insertOrUpdate(any(WithdrawalRecordEntity.class))).thenAnswer(inv -> {
			WithdrawalRecordEntity e = inv.getArgument(0);
			if (e.getId() == null) e.setId(555L);
			return true;
		});

		setField(wSvc, "redisTemplate", redis);
		setField(wSvc, "accountClient", accClient);
		setField(wSvc, "baseMapper", wMapper);

		WithdrawalRequestDTO ownedReq = new WithdrawalRequestDTO();
		ownedReq.setTradeAccountId(7001L); ownedReq.setUserId(70L);
		assertTrue(wSvc.submitWithdrawal(ownedReq));

		ArgumentCaptor<HandRechargeVO> rechargeCap = ArgumentCaptor.forClass(HandRechargeVO.class);
		verify(accClient).recharge(rechargeCap.capture());
		assertEquals(MoneyRecordsType.AGENT_COMMISSION, rechargeCap.getValue().getType());
		assertEquals("AGENT_WD_555", rechargeCap.getValue().getOrderNo());

		ArgumentCaptor<WithdrawalRecordEntity> wCap = ArgumentCaptor.forClass(WithdrawalRecordEntity.class);
		verify(wMapper).insertOrUpdate(wCap.capture());
		assertNotNull(wCap.getValue().getWithdrawalTime());

		// 4. 自动审核上游失败时，必须回退频控计数
		when(accClient.recharge(any())).thenReturn(R.fail("core timeout"));
		when(valOps.decrement(any())).thenReturn(0L);
		assertThrows(IllegalArgumentException.class, () -> wSvc.submitWithdrawal(ownedReq));
		verify(valOps).decrement(contains("70:DAILY"));
	}

	@Test
	void refuseWithdrawalPreservesConcurrentCommissionInRemainingBalanceAndReleasesFrozen() throws Exception {
		WithdrawalRecordEntity rec = new WithdrawalRecordEntity();
		rec.setId(900L); rec.setAgentId(60L); rec.setAmount(new BigDecimal("100.00"));
		rec.setStatus(WithdrawalRecordSatusEnum.WAIT);

		UsersEntity agent = new UsersEntity();
		agent.setId(60L);
		agent.setMoney(new BigDecimal("20.00"));
		agent.setFrozenMoney(new BigDecimal("100.00"));

		IUsersService usersSvc = mock(IUsersService.class);
		when(usersSvc.getById(60L)).thenReturn(agent);
		when(usersSvc.moneyChange(any())).thenAnswer(inv -> {
			MoneyChangeDTO d = inv.getArgument(0);
			agent.setMoney(agent.getMoney().add(d.getMoney()));
			return true;
		});
		WithdrawalRecordMapper wMapper = mock(WithdrawalRecordMapper.class);
		when(wMapper.selectById(900L)).thenReturn(rec);
		when(wMapper.insertOrUpdate(any(WithdrawalRecordEntity.class))).thenReturn(true);

		WithdrawalRecordServiceImpl wSvc = new WithdrawalRecordServiceImpl();
		setField(wSvc, "baseMapper", wMapper);
		setField(wSvc, "usersService", usersSvc);

		WithdrawalRecordAuditDTO audit = new WithdrawalRecordAuditDTO();
		audit.setId(900L);
		audit.setStatus(WithdrawalAuditEnum.REFUSE);
		audit.setRemark("Account frozen");
		assertTrue(wSvc.refuseOrPass(audit));

		assertEquals(0, new BigDecimal("120.00").compareTo(rec.getRemainingBalance()));
		assertEquals(0, new BigDecimal("120.00").compareTo(agent.getMoney()));
		assertEquals(0, BigDecimal.ZERO.compareTo(agent.getFrozenMoney()));
		assertEquals(WithdrawalRecordSatusEnum.FAIL, rec.getStatus());
	}

	@Test
	void agentRebateConfigUpdateRejectsSelfAndNonDirectChild() throws Exception {
		mockAuthUser(10L);
		RebateConfigServiceImpl svc = new RebateConfigServiceImpl();
		IUsersService usersSvc = mock(IUsersService.class);
		UsersEntity grandChild = new UsersEntity();
		grandChild.setId(30L); grandChild.setAgentId(20L); // 上级是 20，不是当前代理 10
		when(usersSvc.getById(30L)).thenReturn(grandChild);
		setField(svc, "usersService", usersSvc);

		AgentRebateConfigUpdateDTO selfDto = new AgentRebateConfigUpdateDTO();
		selfDto.setUserId(10L);
		assertThrows(IllegalArgumentException.class, () -> svc.agentRebateConfigUpdate(selfDto));

		AgentRebateConfigUpdateDTO nonDirectDto = new AgentRebateConfigUpdateDTO();
		nonDirectDto.setUserId(30L);
		assertThrows(SecurityException.class, () -> svc.agentRebateConfigUpdate(nonDirectDto));
	}

	@Test
	void securityAndAopContractsEnforcedAcrossControllersServicesAndAdvice() throws Exception {
		// 1. 全部 CRM 控制器均须具备 @PreAuth 角色隔离
		for (Class<?> c : new Class<?>[]{UsersController.class, SettingsController.class, CommissionRecordsController.class,
			WithdrawalRecordController.class, InvitationController.class}) {
			PreAuth preAuth = c.getAnnotation(PreAuth.class);
			assertNotNull(preAuth, c.getSimpleName() + " must declare @PreAuth");
			assertEquals(RoleConstant.HAS_ROLE_ADMIN, preAuth.value());
		}
		PreAuth jobAuth = JobController.class.getAnnotation(PreAuth.class);
		assertNotNull(jobAuth);
		assertEquals(RoleConstant.HAS_ROLE_ADMINISTRATOR, jobAuth.value());

		// 2. 不得存在 private @Transactional 或 private @RedisLock（防 Spring AOP 自调用失效）
		for (Class<?> svcCls : new Class<?>[]{UsersServiceImpl.class, CommissionRecordsServiceImpl.class,
			WithdrawalRecordServiceImpl.class, RebateConfigServiceImpl.class, SettingsServiceImpl.class,
			MultiLevelRebateTemplate.class}) {
			for (Method m : svcCls.getDeclaredMethods()) {
				if (Modifier.isPrivate(m.getModifiers())) {
					assertFalse(m.isAnnotationPresent(Transactional.class), svcCls.getSimpleName() + "." + m.getName() + " must not be private @Transactional");
					assertFalse(m.isAnnotationPresent(RedisLock.class), svcCls.getSimpleName() + "." + m.getName() + " must not be private @RedisLock");
				}
			}
		}
		assertTrue(CommissionRecordsServiceImpl.class.getMethod("processRebate").isAnnotationPresent(RedisLock.class));
		assertTrue(CommissionRecordsServiceImpl.class.getMethod("processOrderJob").isAnnotationPresent(RedisLock.class));
		assertTrue(CommissionRecordsServiceImpl.class.getMethod("instantSettlement").isAnnotationPresent(RedisLock.class));

		// 3. 全局异常处理器必须脱敏数据库错误，严禁向前端泄露 SQL/表名
		GlobalControllerAdvice advice = new GlobalControllerAdvice();
		R<Void> resp = advice.handleDatabaseException(new DataAccessResourceFailureException("Table 'bladex.agent_users' doesn't exist"));
		assertFalse(resp.isSuccess());
		assertFalse(resp.getMsg().contains("bladex"));
		assertFalse(resp.getMsg().contains("agent_users"));
	}
}
