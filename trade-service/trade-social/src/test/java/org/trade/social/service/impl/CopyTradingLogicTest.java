package org.trade.social.service.impl;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springblade.core.redis.cache.BladeRedis;
import org.springblade.core.tool.api.R;
import org.springframework.data.redis.core.HashOperations;
import org.trade.core.entity.OrdersEntity;
import org.trade.core.enums.OrderType;
import org.trade.core.enums.TradeDirection;
import org.trade.core.enums.TradeType;
import org.trade.core.feign.IAccountClient;
import org.trade.core.feign.ITradeClient;
import org.trade.core.vo.SocialProfitVO;
import org.trade.core.vo.save.OrderCreateVO;
import org.trade.social.constants.FlagEnum;
import org.trade.social.constants.FollowerStatusEnum;
import org.trade.social.constants.FollowerTypeEnum;
import org.trade.social.constants.LeadAuditStatusEnum;
import org.trade.social.entity.FollowerEntity;
import org.trade.social.entity.FollowerOrdersEntity;
import org.trade.social.entity.LeadEntity;
import org.trade.social.entity.LeadOrdersEntity;
import org.trade.social.exception.BizException;
import org.trade.social.mapper.OtherMapper;
import org.trade.social.service.*;
import org.trade.social.util.AssertUtils;
import org.trade.social.vo.LeadOrderVO;
import org.trade.social.vo.detail.EarningRateVO;
import org.trade.social.vo.detail.LeadStatisticsVO;
import org.trade.social.vo.detail.SymbolStatisticsVO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class CopyTradingLogicTest {

	private ApplicationServiceImpl app;
	private ILeadService leadService;
	private IFollowerService followerService;
	private ILeadOrdersService leadOrdersService;
	private IFollowerOrdersService followerOrdersService;
	private ITradeAccountEarningService earningService;
	private IProfitSharingRecordService profitSharingRecordService;
	private ITradeClient tradeClient;
	private IAccountClient accountClient;
	private BladeRedis bladeRedis;
	private OtherMapper otherMapper;

	@BeforeEach
	@SuppressWarnings("unchecked")
	void setUp() {
		app = new ApplicationServiceImpl();
		leadService = mock(ILeadService.class);
		followerService = mock(IFollowerService.class);
		leadOrdersService = mock(ILeadOrdersService.class);
		followerOrdersService = mock(IFollowerOrdersService.class);
		earningService = mock(ITradeAccountEarningService.class);
		profitSharingRecordService = mock(IProfitSharingRecordService.class);
		tradeClient = mock(ITradeClient.class);
		accountClient = mock(IAccountClient.class);
		bladeRedis = mock(BladeRedis.class);
		otherMapper = mock(OtherMapper.class);

		HashOperations<String, Object, Object> hashOps = mock(HashOperations.class);
		when(bladeRedis.getHashOps()).thenReturn(hashOps);

		setField(app, "leadService", leadService);
		setField(app, "followerService", followerService);
		setField(app, "leadOrdersService", leadOrdersService);
		setField(app, "followerOrdersService", followerOrdersService);
		setField(app, "tradeAccountEarningService", earningService);
		setField(app, "profitSharingRecordService", profitSharingRecordService);
		setField(app, "tradeClient", tradeClient);
		setField(app, "accountClient", accountClient);
		setField(app, "bladeRedis", bladeRedis);
		setField(app, "otherMapper", otherMapper);
	}

	private static void setField(Object target, String name, Object value) {
		try {
			java.lang.reflect.Field field = target.getClass().getDeclaredField(name);
			field.setAccessible(true);
			field.set(target, value);
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
	}

	@Test
	void assertUtilsThrowsBizExceptionDirectly() {
		BizException ex = assertThrows(BizException.class, () -> AssertUtils.assertTrue(false, "invalid param"));
		assertEquals("invalid param", ex.getErrorMessage());
	}

	@Test
	void leadStatisticsReturnsZeroDefaultsInsteadOfNull() {
		LeadEntity lead = new LeadEntity();
		lead.setId(100L);
		lead.setTradeAccountId(88888L);
		when(leadService.getById(100L)).thenReturn(lead);
		when(leadOrdersService.listProfit(eq(100L), any(), any())).thenReturn(Collections.emptyList());
		when(leadOrdersService.list(any(Wrapper.class))).thenReturn(Collections.emptyList());
		when(earningService.list(eq(88888L), any(), any())).thenReturn(Collections.emptyList());
		when(followerService.getAssetScaleTotal(100L)).thenReturn(BigDecimal.ZERO);
		when(followerOrdersService.getProfitByLeadId(eq(100L), any(), any())).thenReturn(BigDecimal.ZERO);

		LeadStatisticsVO vo = app.getLeadStatistics(100L, LocalDateTime.now().minusDays(7), LocalDateTime.now());
		assertEquals(BigDecimal.ZERO, vo.getWinRate());
		assertEquals(BigDecimal.ZERO, vo.getEarningRateTotal());
		assertEquals(BigDecimal.ZERO, vo.getAverageProfitRate());
		assertEquals(BigDecimal.ZERO, vo.getRetracementRate());
		assertEquals(BigDecimal.ZERO, vo.getLeadProfit());
		verify(earningService).list(eq(88888L), any(), any());
	}

	@Test
	void symbolStatisticsComputesAccuratePercentage() {
		LeadOrderVO o1 = new LeadOrderVO();
		o1.setSymbol("XAUUSD");
		o1.setProfit(new BigDecimal("100"));
		LeadOrderVO o2 = new LeadOrderVO();
		o2.setSymbol("XAUUSD");
		o2.setProfit(new BigDecimal("50"));
		LeadOrderVO o3 = new LeadOrderVO();
		o3.setSymbol("EURUSD");
		o3.setProfit(new BigDecimal("-20"));

		when(leadOrdersService.listOrders(eq(100L), any(), any())).thenReturn(Arrays.asList(o1, o2, o3));

		List<SymbolStatisticsVO> stats = app.getLeadSymbolStatistics(100L, LocalDateTime.now().minusDays(7), LocalDateTime.now());
		assertEquals(2, stats.size());
		assertEquals("XAUUSD", stats.get(0).getSymbol());
		assertEquals(new BigDecimal("66.67"), stats.get(0).getRate());
		assertEquals(new BigDecimal("150"), stats.get(0).getProfit());
		assertEquals("EURUSD", stats.get(1).getSymbol());
		assertEquals(new BigDecimal("33.33"), stats.get(1).getRate());
	}

	@Test
	void fixedRatioCopyMultipliesVolumeInsteadOfDividing() {
		LeadEntity lead = new LeadEntity();
		lead.setId(100L);
		lead.setTradeAccountId(1001L);
		lead.setAuditStatus(LeadAuditStatusEnum.APPROVED.getValue());
		lead.setOpenFlag(FlagEnum.TRUE.getValue());

		FollowerEntity follower = new FollowerEntity();
		follower.setId(200L);
		follower.setLeadId(100L);
		follower.setTradeAccountId(2002L);
		follower.setType(FollowerTypeEnum.FIXED_RATIO.getValue());
		follower.setGuaranteedAmountRatio(new BigDecimal("50")); // 50% of lead volume
		follower.setStatus(FollowerStatusEnum.IN_PROGRESS.getValue());

		OrdersEntity leadOrder = new OrdersEntity();
		leadOrder.setId(9001L);
		leadOrder.setTradeAccountId(1001L);
		leadOrder.setSymbol("XAUUSD");
		leadOrder.setBuySell(TradeDirection.BUY);
		leadOrder.setType(OrderType.MARKET_ORDER);
		leadOrder.setInOut(TradeType.IN);
		leadOrder.setOrderVolume(new BigDecimal("1.00"));
		leadOrder.setTradingVolume(new BigDecimal("1.00"));
		leadOrder.setBagOrderIds("7777");
		leadOrder.setConf("{\"minTrade\":0.01,\"maxTrade\":100.00}");

		OrdersEntity mirrored = new OrdersEntity();
		mirrored.setId(9002L);

		when(followerOrdersService.getOne(any(Wrapper.class))).thenReturn(null);
		when(leadService.getByTradeAccountId(1001L)).thenReturn(lead);
		when(leadOrdersService.getOne(any(Wrapper.class))).thenReturn(null);
		when(followerService.list(any(Wrapper.class))).thenReturn(Collections.singletonList(follower));
		when(tradeClient.createOrder(any(OrderCreateVO.class))).thenReturn(R.data(mirrored));

		app.bagOrderHandler(leadOrder);

		ArgumentCaptor<OrderCreateVO> createCaptor = ArgumentCaptor.forClass(OrderCreateVO.class);
		verify(tradeClient).createOrder(createCaptor.capture());
		assertEquals(0, new BigDecimal("0.50").compareTo(createCaptor.getValue().getOrderVolume()),
			"50% of 1.00 lot must be 0.50 lot, not 2.00");
		assertEquals(2002L, createCaptor.getValue().getTradeAccountId());

		ArgumentCaptor<FollowerOrdersEntity> savedFollowerOrder = ArgumentCaptor.forClass(FollowerOrdersEntity.class);
		verify(followerOrdersService).save(savedFollowerOrder.capture());
		assertEquals(2002L, savedFollowerOrder.getValue().getTradeAccountId(),
			"Follower order must record follower's tradeAccountId, not lead's");
	}

	@Test
	void profitSharingUsesHighWaterMarkAndCorrectPercentageFormula() {
		LeadEntity lead = new LeadEntity();
		lead.setId(100L);
		lead.setTradeAccountId(1001L);
		lead.setProfitSharingRatio(new BigDecimal("20")); // 20%

		FollowerEntity follower = new FollowerEntity();
		follower.setId(200L);
		follower.setLeadId(100L);
		follower.setTradeAccountId(2002L);
		follower.setAccountAmount(new BigDecimal("1000"));
		follower.setProfitRatio(new BigDecimal("50"));
		follower.setStopLossRatio(new BigDecimal("30"));
		follower.setStartTime(LocalDateTime.now().minusDays(1));

		FollowerOrdersEntity inOrder = new FollowerOrdersEntity();
		inOrder.setId(300L);
		inOrder.setLeadId(100L);
		inOrder.setFollowerId(200L);
		inOrder.setTradeAccountId(2002L);
		inOrder.setBagOrderId(5555L);

		OrdersEntity outOrder = new OrdersEntity();
		outOrder.setId(9100L);
		outOrder.setTradeAccountId(2002L);
		outOrder.setBuySell(TradeDirection.SELL);
		outOrder.setInOut(TradeType.OUT);
		outOrder.setBagOrderIds("5555");
		outOrder.setProfit(new BigDecimal("100.00"));
		outOrder.setTradingVolume(new BigDecimal("0.50"));

		when(leadOrdersService.getOne(any(Wrapper.class))).thenReturn(null);
		when(followerOrdersService.getOne(any(Wrapper.class)))
			.thenReturn(inOrder) // lookup inFollowerOrdersEntity
			.thenReturn(null);   // lookup existing out order
		when(followerService.getById(200L)).thenReturn(follower);
		when(leadService.getById(100L)).thenReturn(lead);
		when(followerOrdersService.getProfitByLeadIdAndFollowerId(eq(100L), eq(200L), any(), any()))
			.thenReturn(BigDecimal.ZERO)            // prior cumulative profit
			.thenReturn(new BigDecimal("100.00"));  // post cumulative profit
		when(followerOrdersService.getProfitSharingTotal(200L, 100L)).thenReturn(BigDecimal.ZERO);

		app.outOrderHandler(outOrder);

		ArgumentCaptor<SocialProfitVO> profitCaptor = ArgumentCaptor.forClass(SocialProfitVO.class);
		verify(accountClient).followProfit(profitCaptor.capture());
		assertEquals(0, new BigDecimal("20.00").compareTo(profitCaptor.getValue().getProfitMoney()),
			"20% of $100 profit must be $20.00, not $100/20 = $5.00");
		assertEquals(2002L, profitCaptor.getValue().getFollowAccountId());
		assertEquals(1001L, profitCaptor.getValue().getLeadAccountId());
	}

	@Test
	void profitSharingChargesZeroWhenCumulativeNetProfitIsNegative() {
		LeadEntity lead = new LeadEntity();
		lead.setId(100L);
		lead.setTradeAccountId(1001L);
		lead.setProfitSharingRatio(new BigDecimal("20"));

		FollowerEntity follower = new FollowerEntity();
		follower.setId(200L);
		follower.setLeadId(100L);
		follower.setTradeAccountId(2002L);
		follower.setAccountAmount(new BigDecimal("1000"));
		follower.setStartTime(LocalDateTime.now().minusDays(1));

		FollowerOrdersEntity inOrder = new FollowerOrdersEntity();
		inOrder.setId(301L);
		inOrder.setLeadId(100L);
		inOrder.setFollowerId(200L);
		inOrder.setTradeAccountId(2002L);
		inOrder.setBagOrderId(5556L);

		OrdersEntity outOrder = new OrdersEntity();
		outOrder.setId(9101L);
		outOrder.setTradeAccountId(2002L);
		outOrder.setBuySell(TradeDirection.SELL);
		outOrder.setInOut(TradeType.OUT);
		outOrder.setBagOrderIds("5556");
		outOrder.setProfit(new BigDecimal("100.00"));

		when(leadOrdersService.getOne(any(Wrapper.class))).thenReturn(null);
		when(followerOrdersService.getOne(any(Wrapper.class)))
			.thenReturn(inOrder)
			.thenReturn(null);
		when(followerService.getById(200L)).thenReturn(follower);
		when(leadService.getById(100L)).thenReturn(lead);
		// Prior loss of -$200 + current +$100 = -$100 net -> High-Water Mark charges $0!
		when(followerOrdersService.getProfitByLeadIdAndFollowerId(eq(100L), eq(200L), any(), any()))
			.thenReturn(new BigDecimal("-200.00"))
			.thenReturn(new BigDecimal("-100.00"));
		when(followerOrdersService.getProfitSharingTotal(200L, 100L)).thenReturn(BigDecimal.ZERO);

		app.outOrderHandler(outOrder);

		verify(accountClient, never()).followProfit(any());
	}

	@Test
	void peakToTroughDrawdownComputedChronologically() {
		LeadEntity lead = new LeadEntity();
		lead.setId(100L);
		lead.setTradeAccountId(88888L);
		when(leadService.getById(100L)).thenReturn(lead);
		when(leadOrdersService.listProfit(eq(100L), any(), any())).thenReturn(Collections.emptyList());
		when(leadOrdersService.list(any(Wrapper.class))).thenReturn(Collections.emptyList());
		when(followerService.getAssetScaleTotal(100L)).thenReturn(BigDecimal.ZERO);
		when(followerOrdersService.getProfitByLeadId(eq(100L), any(), any())).thenReturn(BigDecimal.ZERO);

		EarningRateVO d1 = new EarningRateVO();
		d1.setDate(LocalDate.now().minusDays(3));
		d1.setEarningRate(new BigDecimal("10.00"));
		EarningRateVO d2 = new EarningRateVO();
		d2.setDate(LocalDate.now().minusDays(2));
		d2.setEarningRate(new BigDecimal("25.00")); // peak
		EarningRateVO d3 = new EarningRateVO();
		d3.setDate(LocalDate.now().minusDays(1));
		d3.setEarningRate(new BigDecimal("15.00")); // drawdown = 10.00
		EarningRateVO d4 = new EarningRateVO();
		d4.setDate(LocalDate.now());
		d4.setEarningRate(new BigDecimal("20.00"));

		when(earningService.list(eq(88888L), any(), any())).thenReturn(Arrays.asList(d1, d2, d3, d4));

		LeadStatisticsVO vo = app.getLeadStatistics(100L, LocalDateTime.now().minusDays(7), LocalDateTime.now());
		assertEquals(new BigDecimal("20.00"), vo.getEarningRateTotal());
		assertEquals(new BigDecimal("10.00"), vo.getRetracementRate());
	}
}
