package org.trade.social.handler;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.rabbitmq.client.Channel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springblade.core.redis.cache.BladeRedis;
import org.springblade.core.tool.api.R;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.trade.core.entity.BagOrderEntity;
import org.trade.core.entity.OrdersEntity;
import org.trade.core.entity.TradeRecordsEntity;
import org.trade.core.enums.BagOrderStatus;
import org.trade.core.enums.MarginType;
import org.trade.core.enums.OrderCreateReason;
import org.trade.core.enums.OrderMode;
import org.trade.core.enums.OrderType;
import org.trade.core.enums.TradeDirection;
import org.trade.core.enums.TradeType;
import org.trade.core.feign.ITradeClient;
import org.trade.core.vo.save.OrderCreateVO;
import org.trade.core.vo.save.OrderMarginCreateVO;
import org.trade.social.constants.FlagEnum;
import org.trade.social.constants.FollowerOrderStatusEnum;
import org.trade.social.constants.FollowerStatusEnum;
import org.trade.social.constants.FollowerTypeEnum;
import org.trade.social.constants.LeadAuditStatusEnum;
import org.trade.social.entity.FollowerEntity;
import org.trade.social.entity.FollowerOrdersEntity;
import org.trade.social.entity.LeadEntity;
import org.trade.social.entity.LeadOrdersEntity;
import org.trade.social.mapper.OtherMapper;
import org.trade.social.service.IFollowerOrdersService;
import org.trade.social.service.IFollowerService;
import org.trade.social.service.ILeadOrdersService;
import org.trade.social.service.ILeadService;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@SuppressWarnings("unchecked")
class TradeRecordsQueueHandlerTest {

	private TradeRecordsQueueHandler handler;
	private ILeadOrdersService leadOrdersService;
	private IFollowerOrdersService followerOrdersService;
	private ILeadService leadService;
	private IFollowerService followerService;
	private ITradeClient tradeClient;
	private OtherMapper otherMapper;
	private BladeRedis bladeRedis;
	private RedisTemplate<String, Object> redisTemplate;
	private ValueOperations<String, Object> valueOperations;
	private Channel channel;

	@BeforeEach
	@SuppressWarnings("unchecked")
	void setUp() {
		handler = new TradeRecordsQueueHandler();
		leadOrdersService = mock(ILeadOrdersService.class);
		followerOrdersService = mock(IFollowerOrdersService.class);
		leadService = mock(ILeadService.class);
		followerService = mock(IFollowerService.class);
		tradeClient = mock(ITradeClient.class);
		otherMapper = mock(OtherMapper.class);
		bladeRedis = mock(BladeRedis.class);
		redisTemplate = mock(RedisTemplate.class);
		valueOperations = mock(ValueOperations.class);
		channel = mock(Channel.class);

		when(bladeRedis.getRedisTemplate()).thenReturn(redisTemplate);
		when(redisTemplate.opsForValue()).thenReturn(valueOperations);
		when(valueOperations.setIfAbsent(anyString(), any(), any(Duration.class))).thenReturn(Boolean.TRUE);

		setField(handler, "leadOrdersService", leadOrdersService);
		setField(handler, "followerOrdersService", followerOrdersService);
		setField(handler, "leadService", leadService);
		setField(handler, "followerService", followerService);
		setField(handler, "tradeClient", tradeClient);
		setField(handler, "otherMapper", otherMapper);
		setField(handler, "bladeRedis", bladeRedis);
	}

	private static void setField(Object target, String name, Object value) {
		try {
			Field field = target.getClass().getDeclaredField(name);
			field.setAccessible(true);
			field.set(target, value);
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
	}

	private static Message message(String body, long deliveryTag, boolean redelivered) {
		MessageProperties props = new MessageProperties();
		props.setDeliveryTag(deliveryTag);
		props.setRedelivered(redelivered);
		return new Message(body == null ? new byte[0] : body.getBytes(StandardCharsets.UTF_8), props);
	}

	private static LeadEntity activeLead(Long leadId, Long tradeAccountId) {
		LeadEntity lead = new LeadEntity();
		lead.setId(leadId);
		lead.setTradeAccountId(tradeAccountId);
		lead.setAuditStatus(LeadAuditStatusEnum.APPROVED.getValue());
		lead.setOpenFlag(FlagEnum.TRUE.getValue());
		lead.setEnabledFlag(FlagEnum.FALSE.getValue());
		return lead;
	}

	private static FollowerEntity ratioFollower(Long id, Long leadId, Long accountId, String ratioPercent) {
		FollowerEntity follower = new FollowerEntity();
		follower.setId(id);
		follower.setLeadId(leadId);
		follower.setTradeAccountId(accountId);
		follower.setType(FollowerTypeEnum.FIXED_RATIO.getValue());
		follower.setGuaranteedAmountRatio(new BigDecimal(ratioPercent));
		follower.setStatus(FollowerStatusEnum.IN_PROGRESS.getValue());
		return follower;
	}

	private static FollowerEntity fixedAmountFollower(Long id, Long leadId, Long accountId, String fixedMargin) {
		FollowerEntity follower = new FollowerEntity();
		follower.setId(id);
		follower.setLeadId(leadId);
		follower.setTradeAccountId(accountId);
		follower.setType(FollowerTypeEnum.FIXED_AMOUNT.getValue());
		follower.setGuaranteedAmount(new BigDecimal(fixedMargin));
		follower.setStatus(FollowerStatusEnum.IN_PROGRESS.getValue());
		return follower;
	}

	private static TradeRecordsEntity tradeRecord(
		Long id, Long accountId, Long orderId, Long bagOrderId,
		TradeType inOut, TradeDirection direction, String volume
	) {
		TradeRecordsEntity record = new TradeRecordsEntity();
		record.setId(id);
		record.setTradeAccountId(accountId);
		record.setOrderId(orderId);
		record.setBagOrderId(bagOrderId);
		record.setSymbol("XAUUSD");
		record.setMode(OrderMode.NETTING);
		record.setBuySell(direction);
		record.setInOut(inOut);
		record.setTradingVolume(new BigDecimal(volume));
		record.setLeverageMultiple(100);
		record.setCreateTime(new Date());
		return record;
	}

	@Test
	void disabledSwitchByDefaultAcksWithoutExecuting() throws Exception {
		String payload = JSON.toJSONString(Collections.singletonList(
			tradeRecord(1L, 1001L, 9001L, 7777L, TradeType.IN, TradeDirection.BUY, "1.00")));

		handler.tradeRecordsHandlerManualAck(payload, message(payload, 10L, false), channel);

		verify(channel, times(1)).basicAck(10L, false);
		verifyNoMoreInteractions(channel);
		verifyNoInteractions(leadService, followerService, leadOrdersService, followerOrdersService, tradeClient);
	}

	@Test
	void normalInPropagationAggregatesMultiFillAndSupportsRatioAndFixedAmount() throws Exception {
		handler.setFollowEnabled(true);

		LeadEntity lead = activeLead(100L, 1001L);
		FollowerEntity ratioF = ratioFollower(201L, 100L, 2001L, "50");
		FollowerEntity amountF = fixedAmountFollower(202L, 100L, 2002L, "250.00");

		OrdersEntity sourceOrder = new OrdersEntity();
		sourceOrder.setId(9001L);
		sourceOrder.setMarginType(MarginType.ISOLATED_MARGIN);
		sourceOrder.setOrderMargin(new BigDecimal("500.00"));
		sourceOrder.setTakeProfit(new BigDecimal("2600.00"));
		sourceOrder.setStopLoss(new BigDecimal("2400.00"));
		sourceOrder.setConf("{\"minTrade\":0.01,\"maxTrade\":100.00}");

		when(followerOrdersService.getOne(any(Wrapper.class))).thenReturn(null);
		when(leadService.getByTradeAccountId(1001L)).thenReturn(lead);
		when(leadOrdersService.getOne(any(Wrapper.class))).thenReturn(null);
		when(otherMapper.getByOrderId(9001L)).thenReturn(sourceOrder);
		when(followerService.list(any(Wrapper.class))).thenReturn(Arrays.asList(ratioF, amountF));

		OrdersEntity ratioOrderResult = new OrdersEntity();
		ratioOrderResult.setId(9101L);
		OrdersEntity amountOrderResult = new OrdersEntity();
		amountOrderResult.setId(9102L);
		when(tradeClient.createOrder(any(OrderCreateVO.class))).thenReturn(R.data(ratioOrderResult));
		when(tradeClient.marginCreateOrder(any(OrderMarginCreateVO.class))).thenReturn(R.data(amountOrderResult));

		// Two partial depth fills (0.40 + 0.60 = 1.00 lot) for the same order
		List<TradeRecordsEntity> fills = Arrays.asList(
			tradeRecord(11L, 1001L, 9001L, 7777L, TradeType.IN, TradeDirection.BUY, "0.40"),
			tradeRecord(12L, 1001L, 9001L, 7777L, TradeType.IN, TradeDirection.BUY, "0.60")
		);
		String payload = JSON.toJSONString(fills);

		handler.tradeRecordsHandlerManualAck(payload, message(payload, 20L, false), channel);

		ArgumentCaptor<LeadOrdersEntity> leadOrderCaptor = ArgumentCaptor.forClass(LeadOrdersEntity.class);
		verify(leadOrdersService, times(1)).save(leadOrderCaptor.capture());
		assertEquals(0, new BigDecimal("1.00").compareTo(leadOrderCaptor.getValue().getTradingVolume()));
		assertEquals(7777L, leadOrderCaptor.getValue().getBagOrderId());

		ArgumentCaptor<OrderCreateVO> ratioCaptor = ArgumentCaptor.forClass(OrderCreateVO.class);
		verify(tradeClient, times(1)).createOrder(ratioCaptor.capture());
		assertEquals(2001L, ratioCaptor.getValue().getTradeAccountId());
		assertEquals(0, new BigDecimal("0.50").compareTo(ratioCaptor.getValue().getOrderVolume()));
		assertEquals(OrderType.MARKET_ORDER, ratioCaptor.getValue().getType());
		assertEquals(MarginType.ISOLATED_MARGIN, ratioCaptor.getValue().getMarginType());
		assertEquals(OrderCreateReason.FOLLOW_ORDER, ratioCaptor.getValue().getCreateReason());

		ArgumentCaptor<OrderMarginCreateVO> marginCaptor = ArgumentCaptor.forClass(OrderMarginCreateVO.class);
		verify(tradeClient, times(1)).marginCreateOrder(marginCaptor.capture());
		assertEquals(2002L, marginCaptor.getValue().getTradeAccountId());
		assertEquals(0, new BigDecimal("250.00").compareTo(marginCaptor.getValue().getBaseMargin()));
		assertEquals(OrderCreateReason.FOLLOW_ORDER, marginCaptor.getValue().getCreateReason());

		verify(followerOrdersService, times(2)).save(any(FollowerOrdersEntity.class));
		verify(channel, times(1)).basicAck(20L, false);
		verifyNoMoreInteractions(channel);
	}

	@Test
	void normalOutPropagationHandlesPartialAndFullClose() throws Exception {
		handler.setFollowEnabled(true);

		LeadEntity lead = activeLead(100L, 1001L);
		LeadOrdersEntity inLeadOrder = new LeadOrdersEntity();
		inLeadOrder.setId(500L);
		inLeadOrder.setLeadId(100L);
		inLeadOrder.setBagOrderId(7777L);
		inLeadOrder.setTradingVolume(new BigDecimal("2.00"));
		inLeadOrder.setInOut(TradeType.IN.getCode());

		FollowerOrdersEntity inFollowerOrder = new FollowerOrdersEntity();
		inFollowerOrder.setId(600L);
		inFollowerOrder.setLeadId(100L);
		inFollowerOrder.setLeadOrderId(500L);
		inFollowerOrder.setFollowerId(201L);
		inFollowerOrder.setTradeAccountId(2001L);
		inFollowerOrder.setBagOrderId(8888L);

		// Lead still has 1.50 open (closed 0.50 / 2.00 = 25%)
		BagOrderEntity leadBag = new BagOrderEntity();
		leadBag.setId(7777L);
		leadBag.setStatus(BagOrderStatus.BAG);
		leadBag.setOrderVolume(new BigDecimal("1.50"));

		BagOrderEntity followerBag = new BagOrderEntity();
		followerBag.setId(8888L);
		followerBag.setTradeAccountId(2001L);
		followerBag.setSymbol("XAUUSD");
		followerBag.setBuySell(TradeDirection.BUY);
		followerBag.setMarginType(MarginType.CROSS_MARGIN);
		followerBag.setStatus(BagOrderStatus.BAG);
		followerBag.setOrderVolume(new BigDecimal("1.00"));

		when(followerOrdersService.getOne(any(Wrapper.class))).thenReturn(null);
		when(leadService.getByTradeAccountId(1001L)).thenReturn(lead);
		when(leadOrdersService.getOne(any(Wrapper.class)))
			.thenReturn(null)        // OUT not yet recorded
			.thenReturn(inLeadOrder); // IN lead order lookup
		when(followerOrdersService.list(any(Wrapper.class))).thenReturn(Collections.singletonList(inFollowerOrder));
		when(otherMapper.getBagOrderById(7777L)).thenReturn(leadBag);
		when(otherMapper.getBagOrderById(8888L)).thenReturn(followerBag);

		OrdersEntity closeResult = new OrdersEntity();
		closeResult.setId(9201L);
		when(tradeClient.createOrder(any(OrderCreateVO.class))).thenReturn(R.data(closeResult));

		TradeRecordsEntity outRecord = tradeRecord(21L, 1001L, 9050L, 7777L, TradeType.OUT, TradeDirection.SELL, "0.50");
		outRecord.setProfit(new BigDecimal("120.00"));
		String payload = JSON.toJSONString(Collections.singletonList(outRecord));

		handler.tradeRecordsHandlerManualAck(payload, message(payload, 21L, false), channel);

		ArgumentCaptor<OrderCreateVO> closeCaptor = ArgumentCaptor.forClass(OrderCreateVO.class);
		verify(tradeClient, times(1)).createOrder(closeCaptor.capture());
		assertEquals(2001L, closeCaptor.getValue().getTradeAccountId());
		assertEquals(TradeDirection.SELL, closeCaptor.getValue().getBuySell());
		assertEquals(8888L, closeCaptor.getValue().getExecuteOrderId());
		assertEquals(0, new BigDecimal("0.25").compareTo(closeCaptor.getValue().getOrderVolume()));

		verify(leadOrdersService, times(1)).save(any(LeadOrdersEntity.class));
		verify(followerOrdersService, times(1)).save(any(FollowerOrdersEntity.class));
		verify(channel, times(1)).basicAck(21L, false);
	}

	@Test
	void followerFailureIsIsolatedSoOtherFollowersStillExecuteAndMessageAcks() throws Exception {
		handler.setFollowEnabled(true);

		LeadEntity lead = activeLead(100L, 1001L);
		FollowerEntity failingThrow = ratioFollower(201L, 100L, 2001L, "50");
		FollowerEntity failingApi = ratioFollower(202L, 100L, 2002L, "50");
		FollowerEntity succeeding = ratioFollower(203L, 100L, 2003L, "50");

		when(followerOrdersService.getOne(any(Wrapper.class))).thenReturn(null);
		when(leadService.getByTradeAccountId(1001L)).thenReturn(lead);
		when(leadOrdersService.getOne(any(Wrapper.class))).thenReturn(null);
		when(followerService.list(any(Wrapper.class))).thenReturn(Arrays.asList(failingThrow, failingApi, succeeding));

		OrdersEntity okOrder = new OrdersEntity();
		okOrder.setId(9303L);
		when(tradeClient.createOrder(any(OrderCreateVO.class)))
			.thenThrow(new RuntimeException("RPC timeout for follower 201"))
			.thenReturn(R.fail("Insufficient margin for follower 202"))
			.thenReturn(R.data(okOrder));

		String payload = JSON.toJSONString(Collections.singletonList(
			tradeRecord(31L, 1001L, 9031L, 7778L, TradeType.IN, TradeDirection.BUY, "1.00")));

		handler.tradeRecordsHandlerManualAck(payload, message(payload, 31L, false), channel);

		verify(tradeClient, times(3)).createOrder(any(OrderCreateVO.class));
		ArgumentCaptor<FollowerOrdersEntity> savedCaptor = ArgumentCaptor.forClass(FollowerOrdersEntity.class);
		verify(followerOrdersService, times(1)).save(savedCaptor.capture());
		assertEquals(203L, savedCaptor.getValue().getFollowerId());
		assertEquals(9303L, savedCaptor.getValue().getTradeOrdersId());
		verify(channel, times(1)).basicAck(31L, false);
		verifyNoMoreInteractions(channel);
	}

	@Test
	void duplicateExecutionPreventedByRedisDedupAndDatabaseIdempotency() throws Exception {
		handler.setFollowEnabled(true);

		LeadEntity lead = activeLead(100L, 1001L);
		when(followerOrdersService.getOne(any(Wrapper.class))).thenReturn(null);
		when(leadService.getByTradeAccountId(1001L)).thenReturn(lead);

		String payload = JSON.toJSONString(Collections.singletonList(
			tradeRecord(41L, 1001L, 9041L, 7779L, TradeType.IN, TradeDirection.BUY, "1.00")));

		// Case 1: Redis dedup rejects duplicate
		when(valueOperations.setIfAbsent(anyString(), any(), any(Duration.class))).thenReturn(Boolean.FALSE);
		handler.tradeRecordsHandlerManualAck(payload, message(payload, 41L, false), channel);
		verify(channel, times(1)).basicAck(41L, false);
		verifyNoInteractions(leadOrdersService, followerService, tradeClient);

		// Case 2: Redis key acquired, but DB already has LeadOrdersEntity (e.g. from CreateOrderQueueHandler)
		when(valueOperations.setIfAbsent(anyString(), any(), any(Duration.class))).thenReturn(Boolean.TRUE);
		LeadOrdersEntity existing = new LeadOrdersEntity();
		existing.setId(700L);
		when(leadOrdersService.getOne(any(Wrapper.class))).thenReturn(existing);

		handler.tradeRecordsHandlerManualAck(payload, message(payload, 42L, false), channel);
		verify(channel, times(1)).basicAck(42L, false);
		verify(leadOrdersService, never()).save(any());
		verifyNoInteractions(followerService, tradeClient);
	}

	@Test
	void followerOwnInTradeRecordUpdatesBagOrderWithoutRepropagating() throws Exception {
		handler.setFollowEnabled(true);

		FollowerOrdersEntity existingFollowerOrder = new FollowerOrdersEntity();
		existingFollowerOrder.setId(800L);
		existingFollowerOrder.setTradeOrdersId(9101L);
		existingFollowerOrder.setBagOrderId(null);

		when(followerOrdersService.getOne(any(Wrapper.class))).thenReturn(existingFollowerOrder);

		String payload = JSON.toJSONString(Collections.singletonList(
			tradeRecord(51L, 2001L, 9101L, 8889L, TradeType.IN, TradeDirection.BUY, "0.50")));

		handler.tradeRecordsHandlerManualAck(payload, message(payload, 51L, false), channel);

		ArgumentCaptor<FollowerOrdersEntity> updateCaptor = ArgumentCaptor.forClass(FollowerOrdersEntity.class);
		verify(followerOrdersService, times(1)).updateById(updateCaptor.capture());
		assertEquals(800L, updateCaptor.getValue().getId());
		assertEquals(8889L, updateCaptor.getValue().getBagOrderId());
		assertEquals(FollowerOrderStatusEnum.COMPLETED.getValue(), updateCaptor.getValue().getStatus());
		verifyNoInteractions(leadService, followerService, tradeClient);
		verify(channel, times(1)).basicAck(51L, false);
	}

	@Test
	void malformedMessagesAreDeadLetteredWithoutRequeueAndEmptyMessagesAck() throws Exception {
		handler.setFollowEnabled(true);

		// Broken JSON -> NACK without requeue (dead-letter)
		handler.tradeRecordsHandlerManualAck("{not-valid-json", message("{not-valid-json", 60L, false), channel);
		verify(channel, times(1)).basicNack(60L, false, false);

		// Non-array/non-object JSON -> NACK without requeue
		handler.tradeRecordsHandlerManualAck("12345", message("12345", 61L, false), channel);
		verify(channel, times(1)).basicNack(61L, false, false);

		// Array with missing required fields -> NACK without requeue
		handler.tradeRecordsHandlerManualAck("[{}]", message("[{}]", 62L, false), channel);
		verify(channel, times(1)).basicNack(62L, false, false);

		// Array with non-object elements or unknown enum -> NACK without requeue
		handler.tradeRecordsHandlerManualAck("[123]", message("[123]", 66L, false), channel);
		verify(channel, times(1)).basicNack(66L, false, false);

		handler.tradeRecordsHandlerManualAck("[{\"tradeAccountId\":1,\"orderId\":2,\"symbol\":\"XAUUSD\",\"buySell\":\"BUY\",\"inOut\":\"UNKNOWN\",\"tradingVolume\":1}]",
			message("bad-enum", 67L, false), channel);
		verify(channel, times(1)).basicNack(67L, false, false);

		// Empty array / null / blank -> ACK cleanly
		handler.tradeRecordsHandlerManualAck("[]", message("[]", 63L, false), channel);
		handler.tradeRecordsHandlerManualAck("null", message("null", 64L, false), channel);
		handler.tradeRecordsHandlerManualAck("   ", message("   ", 65L, false), channel);
		verify(channel, times(1)).basicAck(63L, false);
		verify(channel, times(1)).basicAck(64L, false);
		verify(channel, times(1)).basicAck(65L, false);

		verifyNoInteractions(leadService, followerService, leadOrdersService, followerOrdersService, tradeClient);
	}

	@Test
	void fullCloseAndFollowerCloseFailureIsolation() throws Exception {
		handler.setFollowEnabled(true);

		LeadEntity lead = activeLead(100L, 1001L);
		LeadOrdersEntity inLeadOrder = new LeadOrdersEntity();
		inLeadOrder.setId(501L);
		inLeadOrder.setLeadId(100L);
		inLeadOrder.setBagOrderId(7790L);
		inLeadOrder.setTradingVolume(new BigDecimal("1.00"));
		inLeadOrder.setInOut(TradeType.IN.getCode());

		FollowerOrdersEntity f1 = new FollowerOrdersEntity();
		f1.setId(601L);
		f1.setLeadId(100L);
		f1.setLeadOrderId(501L);
		f1.setFollowerId(201L);
		f1.setTradeAccountId(2001L);
		f1.setBagOrderId(8891L);

		FollowerOrdersEntity f2 = new FollowerOrdersEntity();
		f2.setId(602L);
		f2.setLeadId(100L);
		f2.setLeadOrderId(501L);
		f2.setFollowerId(202L);
		f2.setTradeAccountId(2002L);
		f2.setBagOrderId(8892L);

		BagOrderEntity finishedLeadBag = new BagOrderEntity();
		finishedLeadBag.setId(7790L);
		finishedLeadBag.setStatus(BagOrderStatus.FINISH);
		finishedLeadBag.setOrderVolume(BigDecimal.ZERO);

		BagOrderEntity f1Bag = new BagOrderEntity();
		f1Bag.setId(8891L);
		f1Bag.setTradeAccountId(2001L);
		f1Bag.setSymbol("XAUUSD");
		f1Bag.setBuySell(TradeDirection.SELL);
		f1Bag.setMarginType(MarginType.CROSS_MARGIN);
		f1Bag.setStatus(BagOrderStatus.BAG);
		f1Bag.setOrderVolume(new BigDecimal("0.40"));

		BagOrderEntity f2Bag = new BagOrderEntity();
		f2Bag.setId(8892L);
		f2Bag.setTradeAccountId(2002L);
		f2Bag.setSymbol("XAUUSD");
		f2Bag.setBuySell(TradeDirection.SELL);
		f2Bag.setMarginType(MarginType.CROSS_MARGIN);
		f2Bag.setStatus(BagOrderStatus.BAG);
		f2Bag.setOrderVolume(new BigDecimal("0.60"));

		when(followerOrdersService.getOne(any(Wrapper.class))).thenReturn(null);
		when(leadService.getByTradeAccountId(1001L)).thenReturn(lead);
		when(leadOrdersService.getOne(any(Wrapper.class)))
			.thenReturn(null)
			.thenReturn(inLeadOrder);
		when(followerOrdersService.list(any(Wrapper.class))).thenReturn(Arrays.asList(f1, f2));
		when(otherMapper.getBagOrderById(7790L)).thenReturn(finishedLeadBag);
		when(otherMapper.getBagOrderById(8891L)).thenReturn(f1Bag);
		when(otherMapper.getBagOrderById(8892L)).thenReturn(f2Bag);

		OrdersEntity f2Close = new OrdersEntity();
		f2Close.setId(9402L);
		when(tradeClient.createOrder(any(OrderCreateVO.class)))
			.thenThrow(new RuntimeException("close timeout for f1"))
			.thenReturn(R.data(f2Close));

		String payload = JSON.toJSONString(Collections.singletonList(
			tradeRecord(90L, 1001L, 9090L, 7790L, TradeType.OUT, TradeDirection.BUY, "1.00")));

		handler.tradeRecordsHandlerManualAck(payload, message(payload, 90L, false), channel);

		ArgumentCaptor<OrderCreateVO> captor = ArgumentCaptor.forClass(OrderCreateVO.class);
		verify(tradeClient, times(2)).createOrder(captor.capture());
		OrderCreateVO f2Order = captor.getAllValues().get(1);
		assertEquals(2002L, f2Order.getTradeAccountId());
		assertEquals(TradeDirection.BUY, f2Order.getBuySell());
		assertEquals(0, new BigDecimal("0.60").compareTo(f2Order.getOrderVolume()));
		assertEquals(8892L, f2Order.getExecuteOrderId());

		verify(followerOrdersService, times(1)).save(any(FollowerOrdersEntity.class));
		verify(channel, times(1)).basicAck(90L, false);
	}

	@Test
	void nonLeadOrInactiveLeadAccountsAreSkippedAndAcked() throws Exception {
		handler.setFollowEnabled(true);

		LeadEntity disabledLead = activeLead(101L, 1002L);
		disabledLead.setEnabledFlag(FlagEnum.TRUE.getValue());

		LeadEntity closedLead = activeLead(102L, 1003L);
		closedLead.setOpenFlag(FlagEnum.FALSE.getValue());

		when(followerOrdersService.getOne(any(Wrapper.class))).thenReturn(null);
		when(leadService.getByTradeAccountId(1000L)).thenReturn(null);
		when(leadService.getByTradeAccountId(1002L)).thenReturn(disabledLead);
		when(leadService.getByTradeAccountId(1003L)).thenReturn(closedLead);

		List<TradeRecordsEntity> records = Arrays.asList(
			tradeRecord(91L, 1000L, 9091L, 7791L, TradeType.IN, TradeDirection.BUY, "1.00"),
			tradeRecord(92L, 1002L, 9092L, 7792L, TradeType.IN, TradeDirection.BUY, "1.00"),
			tradeRecord(93L, 1003L, 9093L, 7793L, TradeType.IN, TradeDirection.BUY, "1.00")
		);
		String payload = JSON.toJSONString(records);

		handler.tradeRecordsHandlerManualAck(payload, message(payload, 93L, false), channel);

		verifyNoInteractions(leadOrdersService, followerService, tradeClient);
		verify(channel, times(1)).basicAck(93L, false);
	}

	@Test
	void transientFailureRequeuesOnceThenDeadLettersAndReleasesDedupKey() throws Exception {
		handler.setFollowEnabled(true);

		LeadEntity lead = activeLead(100L, 1001L);
		when(followerOrdersService.getOne(any(Wrapper.class))).thenReturn(null);
		when(leadService.getByTradeAccountId(1001L)).thenReturn(lead);
		when(leadOrdersService.getOne(any(Wrapper.class))).thenThrow(new RuntimeException("DB connection lost"));

		String payload = JSON.toJSONString(Collections.singletonList(
			tradeRecord(71L, 1001L, 9071L, 7780L, TradeType.IN, TradeDirection.BUY, "1.00")));

		// First delivery -> requeue=true & dedup key released
		handler.tradeRecordsHandlerManualAck(payload, message(payload, 71L, false), channel);
		verify(channel, times(1)).basicNack(71L, false, true);
		verify(redisTemplate, times(1)).delete(eq("follow:trade-record:dedup:100:9071:10"));

		// Redelivered -> requeue=false (dead-letter, prevent infinite loop)
		handler.tradeRecordsHandlerManualAck(payload, message(payload, 72L, true), channel);
		verify(channel, times(1)).basicNack(72L, false, false);
	}

	@Test
	void ratioVolumeRoundsDownAndRespectsMinMaxTradeLimits() throws Exception {
		handler.setFollowEnabled(true);

		LeadEntity lead = activeLead(100L, 1001L);
		FollowerEntity tooSmall = ratioFollower(201L, 100L, 2001L, "1");      // 0.333 * 1% = 0.00 < 0.01
		FollowerEntity valid = ratioFollower(202L, 100L, 2002L, "30");        // 0.333 * 30% = 0.0999 -> 0.09 (ROUND_DOWN)
		FollowerEntity tooLarge = ratioFollower(203L, 100L, 2003L, "500");    // 0.333 * 500% = 1.66 > 1.00

		OrdersEntity sourceOrder = new OrdersEntity();
		sourceOrder.setId(9081L);
		sourceOrder.setConf("{\"minTrade\":0.01,\"maxTrade\":1.00}");

		when(followerOrdersService.getOne(any(Wrapper.class))).thenReturn(null);
		when(leadService.getByTradeAccountId(1001L)).thenReturn(lead);
		when(leadOrdersService.getOne(any(Wrapper.class))).thenReturn(null);
		when(otherMapper.getByOrderId(9081L)).thenReturn(sourceOrder);
		when(followerService.list(any(Wrapper.class))).thenReturn(Arrays.asList(tooSmall, valid, tooLarge));

		OrdersEntity ok = new OrdersEntity();
		ok.setId(9802L);
		when(tradeClient.createOrder(any(OrderCreateVO.class))).thenReturn(R.data(ok));

		String singleJsonObject = "{\"id\":\"9007199254740993\",\"tradeAccountId\":\"1001\",\"orderId\":\"9081\","
			+ "\"bagOrderId\":\"7781\",\"symbol\":\"XAUUSD\",\"buySell\":\"BUY\",\"inOut\":\"IN\","
			+ "\"tradingVolume\":0.333,\"createTime\":\"2026-11-30T07:14:15Z\"}";

		handler.tradeRecordsHandlerManualAck(singleJsonObject, message(singleJsonObject, 81L, false), channel);

		ArgumentCaptor<OrderCreateVO> captor = ArgumentCaptor.forClass(OrderCreateVO.class);
		verify(tradeClient, times(1)).createOrder(captor.capture());
		assertEquals(2002L, captor.getValue().getTradeAccountId());
		assertEquals(0, new BigDecimal("0.09").compareTo(captor.getValue().getOrderVolume()));
		verify(channel, times(1)).basicAck(81L, false);
	}
}
