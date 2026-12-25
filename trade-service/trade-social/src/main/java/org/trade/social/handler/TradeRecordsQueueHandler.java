package org.trade.social.handler;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONException;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.google.gson.Gson;
import com.rabbitmq.client.Channel;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springblade.common.constant.RabbitMqConstant;
import org.springblade.core.redis.cache.BladeRedis;
import org.springblade.core.tool.api.R;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.trade.core.entity.BagOrderEntity;
import org.trade.core.entity.OrdersEntity;
import org.trade.core.entity.SymbolConfEntity;
import org.trade.core.entity.TradeRecordsEntity;
import org.trade.core.enums.BagOrderStatus;
import org.trade.core.enums.MarginType;
import org.trade.core.enums.OrderCreateReason;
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

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 成交记录 处理器
 *
 * <p>Consumes {@code List<TradeRecordsEntity>} (or a single {@code TradeRecordsEntity}) published by
 * {@code TradeServiceImpl.saveTradeData} on {@link RabbitMqConstant#FOLLOW_TRADE_RECORDS_QUEUE}.
 * Guarded by {@code vts.follow.enabled} (default {@code false}).
 *
 * @author yangkai.shen
 */
@Slf4j
@RabbitListener(queues = RabbitMqConstant.FOLLOW_TRADE_RECORDS_QUEUE, ackMode = "MANUAL")
@Component
public class TradeRecordsQueueHandler {

	private static final String DEDUP_KEY_PREFIX = "follow:trade-record:dedup:";
	private static final Duration DEDUP_TTL = Duration.ofHours(24);
	private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);
	private static final int DEFAULT_VOLUME_SCALE = 2;
	private static final Gson SYMBOL_CONF_GSON = new Gson();

	@Value("${vts.follow.enabled:false}")
	private boolean followEnabled = false;

	@Autowired
	private ILeadOrdersService leadOrdersService;
	@Autowired
	private IFollowerOrdersService followerOrdersService;
	@Autowired
	private ILeadService leadService;
	@Autowired
	private IFollowerService followerService;
	@Autowired
	private ITradeClient tradeClient;
	@Autowired
	private OtherMapper otherMapper;
	@Autowired
	private BladeRedis bladeRedis;

	void setFollowEnabled(boolean followEnabled) {
		this.followEnabled = followEnabled;
	}

	@RabbitHandler
	public void tradeRecordsHandlerManualAck(String messageParams, Message message, Channel channel) {
		final long deliveryTag = message.getMessageProperties().getDeliveryTag();
		final boolean redelivered = Boolean.TRUE.equals(message.getMessageProperties().isRedelivered());

		if (!followEnabled) {
			log.debug("Copy-trading trade records consumer disabled (vts.follow.enabled=false), acking deliveryTag={}", deliveryTag);
			safeAck(channel, deliveryTag);
			return;
		}

		if (StringUtils.isBlank(messageParams)) {
			log.warn("Empty trade records message received, acking deliveryTag={}", deliveryTag);
			safeAck(channel, deliveryTag);
			return;
		}

		String trimmed = messageParams.trim();
		if ("null".equalsIgnoreCase(trimmed)) {
			log.warn("Null JSON trade records message received, acking deliveryTag={}", deliveryTag);
			safeAck(channel, deliveryTag);
			return;
		}

		List<TradeRecordsEntity> records;
		try {
			records = parseRecords(trimmed);
		} catch (MalformedTradeRecordException ex) {
			log.error("Malformed trade records message, dead-lettering deliveryTag={} length={} reason={}",
				deliveryTag, trimmed.length(), ex.getMessage());
			safeNack(channel, deliveryTag, false);
			return;
		}

		if (records.isEmpty()) {
			log.debug("Empty trade records array received, acking deliveryTag={}", deliveryTag);
			safeAck(channel, deliveryTag);
			return;
		}

		List<AggregatedTradeFill> aggregatedFills = aggregateFills(records);
		if (aggregatedFills.isEmpty()) {
			log.error("Trade records message contained no valid fills, dead-lettering deliveryTag={} rawCount={}",
				deliveryTag, records.size());
			safeNack(channel, deliveryTag, false);
			return;
		}

		try {
			// Process OUT fills before IN fills so netting flips close before reopening
			for (AggregatedTradeFill fill : aggregatedFills) {
				if (fill.inOut == TradeType.OUT) {
					processFill(fill);
				}
			}
			for (AggregatedTradeFill fill : aggregatedFills) {
				if (fill.inOut == TradeType.IN) {
					processFill(fill);
				}
			}
			safeAck(channel, deliveryTag);
		} catch (Exception ex) {
			boolean requeue = !redelivered;
			log.error("Failed processing trade records batch deliveryTag={} redelivered={} requeue={} err={}",
				deliveryTag, redelivered, requeue, ex.getMessage(), ex);
			safeNack(channel, deliveryTag, requeue);
		}
	}

	private List<TradeRecordsEntity> parseRecords(String trimmed) {
		try {
			if (trimmed.startsWith("[")) {
				List<TradeRecordsEntity> parsed = JSON.parseArray(trimmed, TradeRecordsEntity.class);
				return parsed == null ? Collections.emptyList() : parsed;
			}
			if (trimmed.startsWith("{")) {
				TradeRecordsEntity single = JSON.parseObject(trimmed, TradeRecordsEntity.class);
				return single == null ? Collections.emptyList() : Collections.singletonList(single);
			}
			throw new MalformedTradeRecordException("Expected JSON array or object");
		} catch (MalformedTradeRecordException ex) {
			throw ex;
		} catch (JSONException | IllegalArgumentException ex) {
			throw new MalformedTradeRecordException("JSON deserialization failed: " + ex.getMessage(), ex);
		} catch (Exception ex) {
			throw new MalformedTradeRecordException("Unexpected parse error: " + ex.getMessage(), ex);
		}
	}

	private List<AggregatedTradeFill> aggregateFills(List<TradeRecordsEntity> records) {
		Map<String, AggregatedTradeFill> grouped = new LinkedHashMap<>();
		for (TradeRecordsEntity record : records) {
			if (!isValidRecord(record)) {
				log.warn("Skipping invalid trade record entry orderId={} accountId={} inOut={}",
					record != null ? record.getOrderId() : null,
					record != null ? record.getTradeAccountId() : null,
					record != null ? record.getInOut() : null);
				continue;
			}
			String key = record.getTradeAccountId() + ":" + record.getOrderId() + ":" + record.getInOut().getCode();
			AggregatedTradeFill existing = grouped.get(key);
			if (existing == null) {
				grouped.put(key, AggregatedTradeFill.from(record));
			} else {
				existing.merge(record);
			}
		}
		return new ArrayList<>(grouped.values());
	}

	private boolean isValidRecord(TradeRecordsEntity record) {
		if (record == null) {
			return false;
		}
		if (record.getTradeAccountId() == null || record.getOrderId() == null) {
			return false;
		}
		if (record.getInOut() != TradeType.IN && record.getInOut() != TradeType.OUT) {
			return false;
		}
		if (record.getBuySell() == null || StringUtils.isBlank(record.getSymbol())) {
			return false;
		}
		return record.getTradingVolume() != null && record.getTradingVolume().compareTo(BigDecimal.ZERO) > 0;
	}

	private void processFill(AggregatedTradeFill fill) {
		// Check if this fill belongs to an existing follower copy order first (prevent self-amplification)
		FollowerOrdersEntity existingFollowerOrder = followerOrdersService.getOne(
			new QueryWrapper<FollowerOrdersEntity>().eq("trade_orders_id", fill.orderId));
		if (existingFollowerOrder != null) {
			if (fill.inOut == TradeType.IN && existingFollowerOrder.getBagOrderId() == null) {
				FollowerOrdersEntity update = new FollowerOrdersEntity();
				update.setId(existingFollowerOrder.getId());
				update.setTradingVolume(fill.tradingVolume);
				update.setBagOrderId(fill.bagOrderId);
				update.setUpdateTime(LocalDateTime.now());
				update.setStatus(FollowerOrderStatusEnum.COMPLETED.getValue());
				followerOrdersService.updateById(update);
				log.info("Synced follower IN trade fill followerOrderId={} tradeOrderId={} bagOrderId={} volume={}",
					existingFollowerOrder.getId(), fill.orderId, fill.bagOrderId, fill.tradingVolume);
			}
			return;
		}

		LeadEntity leadEntity = leadService.getByTradeAccountId(fill.tradeAccountId);
		if (!isActiveLead(leadEntity)) {
			log.debug("Account {} is not an active lead, skipping trade record orderId={}", fill.tradeAccountId, fill.orderId);
			return;
		}

		String dedupKey = DEDUP_KEY_PREFIX + leadEntity.getId() + ":" + fill.orderId + ":" + fill.inOut.getCode();
		if (!tryAcquireDedupKey(dedupKey)) {
			log.info("Duplicate trade record skipped by dedup key leadId={} orderId={} inOut={}",
				leadEntity.getId(), fill.orderId, fill.inOut);
			return;
		}

		boolean leadOrderPersisted = false;
		try {
			if (fill.inOut == TradeType.IN) {
				leadOrderPersisted = handleLeadIn(leadEntity, fill);
			} else if (fill.inOut == TradeType.OUT) {
				leadOrderPersisted = handleLeadOut(leadEntity, fill);
			}
			if (!leadOrderPersisted) {
				releaseDedupKey(dedupKey);
			}
		} catch (Exception ex) {
			if (!leadOrderPersisted) {
				releaseDedupKey(dedupKey);
			}
			throw ex;
		}
	}

	private boolean isActiveLead(LeadEntity leadEntity) {
		return leadEntity != null
			&& LeadAuditStatusEnum.APPROVED.eq(leadEntity.getAuditStatus())
			&& FlagEnum.isTrue(leadEntity.getOpenFlag())
			&& !FlagEnum.isTrue(leadEntity.getEnabledFlag());
	}

	private boolean handleLeadIn(LeadEntity leadEntity, AggregatedTradeFill fill) {
		LeadOrdersEntity existingLeadOrder = leadOrdersService.getOne(
			new QueryWrapper<LeadOrdersEntity>()
				.eq("lead_id", leadEntity.getId())
				.eq("trade_orders_id", fill.orderId)
				.eq("in_out", TradeType.IN.getCode()));
		if (existingLeadOrder != null) {
			log.info("Lead IN order already recorded, skipping duplicate leadId={} orderId={}",
				leadEntity.getId(), fill.orderId);
			return true;
		}

		OrdersEntity sourceOrder = loadSourceOrder(fill.orderId);
		BagOrderEntity leadBag = loadBagOrder(fill.bagOrderId);
		List<FollowerEntity> followers = followerService.list(
			new QueryWrapper<FollowerEntity>()
				.eq("lead_id", leadEntity.getId())
				.eq("status", FollowerStatusEnum.IN_PROGRESS.getValue()));

		LeadOrdersEntity leadOrder = new LeadOrdersEntity();
		leadOrder.setLeadId(leadEntity.getId());
		leadOrder.setTradeAccountId(fill.tradeAccountId);
		leadOrder.setTradeOrdersId(fill.orderId);
		leadOrder.setTradingVolume(fill.tradingVolume);
		leadOrder.setOrderMargin(sourceOrder != null ? sourceOrder.getOrderMargin() : null);
		leadOrder.setInOut(TradeType.IN.getCode());
		leadOrder.setCreateTime(LocalDateTime.now());
		leadOrder.setBagOrderId(fill.bagOrderId);
		leadOrder.setBuySell(fill.buySell.getCode());
		leadOrdersService.save(leadOrder);

		if (CollectionUtils.isEmpty(followers)) {
			log.info("No active followers for leadId={} orderId={}", leadEntity.getId(), fill.orderId);
			return true;
		}

		SymbolConfEntity symbolConf = resolveSymbolConf(sourceOrder, leadBag);
		int volumeScale = resolveVolumeScale(symbolConf);
		MarginType marginType = resolveMarginType(sourceOrder, leadBag);
		BigDecimal takeProfit = sourceOrder != null ? sourceOrder.getTakeProfit() : (leadBag != null ? leadBag.getTakeProfit() : null);
		BigDecimal stopLoss = sourceOrder != null ? sourceOrder.getStopLoss() : (leadBag != null ? leadBag.getStopLoss() : null);
		Integer leverage = fill.leverageMultiple != null
			? fill.leverageMultiple
			: (sourceOrder != null ? sourceOrder.getLeverageMultiple() : null);

		int successCount = 0;
		int failOrSkipCount = 0;
		for (FollowerEntity follower : followers) {
			try {
				if (follower == null || follower.getTradeAccountId() == null) {
					failOrSkipCount++;
					continue;
				}
				if (follower.getTradeAccountId().equals(leadEntity.getTradeAccountId())) {
					log.warn("Skipping self-copy followerId={} accountId={}", follower.getId(), follower.getTradeAccountId());
					failOrSkipCount++;
					continue;
				}

				OrdersEntity createdOrder = executeFollowerOpen(
					fill, follower, symbolConf, volumeScale, marginType, takeProfit, stopLoss, leverage);
				if (createdOrder != null && createdOrder.getId() != null) {
					followerOrdersService.save(FollowerOrdersEntity.initBagOrder(leadOrder, follower, createdOrder.getId()));
					successCount++;
				} else {
					failOrSkipCount++;
				}
			} catch (Exception ex) {
				failOrSkipCount++;
				log.error("Isolated follower open failure leadId={} followerId={} orderId={} err={}",
					leadEntity.getId(),
					follower != null ? follower.getId() : null,
					fill.orderId,
					ex.getMessage(),
					ex);
			}
		}

		log.info("Lead IN trade record propagation complete leadId={} orderId={} symbol={} volume={} total={} success={} failedOrSkipped={}",
			leadEntity.getId(), fill.orderId, fill.symbol, fill.tradingVolume, followers.size(), successCount, failOrSkipCount);
		return true;
	}

	private OrdersEntity executeFollowerOpen(
		AggregatedTradeFill fill,
		FollowerEntity follower,
		SymbolConfEntity symbolConf,
		int volumeScale,
		MarginType marginType,
		BigDecimal takeProfit,
		BigDecimal stopLoss,
		Integer leverage
	) {
		if (FollowerTypeEnum.FIXED_AMOUNT.eq(follower.getType())) {
			BigDecimal fixedMargin = follower.getGuaranteedAmount();
			if (fixedMargin == null || fixedMargin.compareTo(BigDecimal.ZERO) <= 0) {
				log.warn("Skipping follower with invalid fixed margin followerId={}", follower.getId());
				return null;
			}
			OrderMarginCreateVO vo = new OrderMarginCreateVO();
			vo.setTradeAccountId(follower.getTradeAccountId());
			vo.setSymbol(fill.symbol);
			vo.setBuySell(fill.buySell);
			vo.setType(OrderType.MARKET_ORDER);
			vo.setMarginType(marginType);
			vo.setBaseMargin(fixedMargin);
			vo.setTakeProfit(takeProfit);
			vo.setStopLoss(stopLoss);
			vo.setLeverageMultiple(leverage);
			vo.setCreateReason(OrderCreateReason.FOLLOW_ORDER);
			R<OrdersEntity> result = tradeClient.marginCreateOrder(vo);
			if (result == null || !result.isSuccess() || result.getData() == null) {
				log.warn("Follower fixed-margin order failed followerId={} orderId={} msg={}",
					follower.getId(), fill.orderId, result != null ? result.getMsg() : "null response");
				return null;
			}
			return result.getData();
		}

		if (FollowerTypeEnum.FIXED_RATIO.eq(follower.getType())) {
			BigDecimal ratio = follower.getGuaranteedAmountRatio();
			if (ratio == null || ratio.compareTo(BigDecimal.ZERO) <= 0) {
				log.warn("Skipping follower with invalid ratio followerId={}", follower.getId());
				return null;
			}
			BigDecimal copyVolume = calculateRatioVolume(fill.tradingVolume, ratio, volumeScale);
			if (copyVolume.compareTo(BigDecimal.ZERO) <= 0) {
				log.info("Skipping follower with zero calculated volume followerId={} leadVolume={} ratio={}",
					follower.getId(), fill.tradingVolume, ratio);
				return null;
			}
			if (symbolConf != null && symbolConf.getMinTrade() != null && copyVolume.compareTo(symbolConf.getMinTrade()) < 0) {
				log.info("Skipping follower volume below minTrade followerId={} volume={} minTrade={}",
					follower.getId(), copyVolume, symbolConf.getMinTrade());
				return null;
			}
			if (symbolConf != null && symbolConf.getMaxTrade() != null && copyVolume.compareTo(symbolConf.getMaxTrade()) > 0) {
				log.info("Skipping follower volume above maxTrade followerId={} volume={} maxTrade={}",
					follower.getId(), copyVolume, symbolConf.getMaxTrade());
				return null;
			}

			OrderCreateVO vo = new OrderCreateVO();
			vo.setTradeAccountId(follower.getTradeAccountId());
			vo.setSymbol(fill.symbol);
			vo.setBuySell(fill.buySell);
			vo.setType(OrderType.MARKET_ORDER);
			vo.setMarginType(marginType);
			vo.setOrderVolume(copyVolume);
			vo.setTakeProfit(takeProfit);
			vo.setStopLoss(stopLoss);
			vo.setLeverageMultiple(leverage);
			vo.setCreateReason(OrderCreateReason.FOLLOW_ORDER);
			R<OrdersEntity> result = tradeClient.createOrder(vo);
			if (result == null || !result.isSuccess() || result.getData() == null) {
				log.warn("Follower ratio order failed followerId={} orderId={} volume={} msg={}",
					follower.getId(), fill.orderId, copyVolume, result != null ? result.getMsg() : "null response");
				return null;
			}
			return result.getData();
		}

		log.warn("Skipping follower with unsupported copy type followerId={} type={}", follower.getId(), follower.getType());
		return null;
	}

	private boolean handleLeadOut(LeadEntity leadEntity, AggregatedTradeFill fill) {
		LeadOrdersEntity existingOutOrder = leadOrdersService.getOne(
			new QueryWrapper<LeadOrdersEntity>()
				.eq("lead_id", leadEntity.getId())
				.eq("trade_orders_id", fill.orderId)
				.eq("in_out", TradeType.OUT.getCode()));
		if (existingOutOrder != null) {
			log.info("Lead OUT order already recorded, skipping duplicate leadId={} orderId={}",
				leadEntity.getId(), fill.orderId);
			return true;
		}

		if (fill.bagOrderId == null) {
			log.warn("Lead OUT trade record missing bagOrderId, skipping leadId={} orderId={}",
				leadEntity.getId(), fill.orderId);
			return false;
		}

		LeadOrdersEntity inLeadOrder = leadOrdersService.getOne(
			new QueryWrapper<LeadOrdersEntity>()
				.eq("lead_id", leadEntity.getId())
				.eq("bag_order_id", fill.bagOrderId)
				.eq("in_out", TradeType.IN.getCode()));
		if (inLeadOrder == null) {
			log.warn("Matching lead IN order not found for OUT fill leadId={} bagOrderId={} orderId={}",
				leadEntity.getId(), fill.bagOrderId, fill.orderId);
			return false;
		}

		OrdersEntity sourceOrder = loadSourceOrder(fill.orderId);
		BagOrderEntity leadBag = loadBagOrder(fill.bagOrderId);
		List<FollowerOrdersEntity> followerOrders = followerOrdersService.list(
			new QueryWrapper<FollowerOrdersEntity>()
				.eq("lead_id", leadEntity.getId())
				.eq("lead_order_id", inLeadOrder.getId()));

		LeadOrdersEntity leadOutOrder = new LeadOrdersEntity();
		leadOutOrder.setLeadId(leadEntity.getId());
		leadOutOrder.setTradeAccountId(fill.tradeAccountId);
		leadOutOrder.setTradeOrdersId(fill.orderId);
		leadOutOrder.setTradingVolume(fill.tradingVolume);
		leadOutOrder.setOrderMargin(sourceOrder != null ? sourceOrder.getOrderMargin() : null);
		leadOutOrder.setInOut(TradeType.OUT.getCode());
		leadOutOrder.setProfit(fill.profit);
		leadOutOrder.setCreateTime(LocalDateTime.now());
		leadOutOrder.setBagOrderId(fill.bagOrderId);
		leadOutOrder.setBuySell(fill.buySell.getCode());
		leadOrdersService.save(leadOutOrder);

		if (CollectionUtils.isEmpty(followerOrders)) {
			log.info("No follower orders to close for leadId={} inLeadOrderId={}", leadEntity.getId(), inLeadOrder.getId());
			return true;
		}

		boolean leadFullyClosed = leadBag == null
			|| leadBag.getStatus() != BagOrderStatus.BAG
			|| leadBag.getOrderVolume() == null
			|| leadBag.getOrderVolume().compareTo(BigDecimal.ZERO) <= 0;
		BigDecimal leadCloseRatio = BigDecimal.ONE;
		if (!leadFullyClosed) {
			// leadBag.orderVolume is already reduced by fill.tradingVolume in saveTradeDataTr,
			// so remainingBeforeClose = remaining + closed gives the exact fraction closed on this step
			// (accurate across multiple consecutive partial closes).
			BigDecimal remainingBeforeClose = leadBag.getOrderVolume().add(fill.tradingVolume);
			if (remainingBeforeClose.compareTo(BigDecimal.ZERO) > 0) {
				leadCloseRatio = fill.tradingVolume
					.divide(remainingBeforeClose, 6, RoundingMode.HALF_UP)
					.min(BigDecimal.ONE);
			}
		}

		int successCount = 0;
		int failOrSkipCount = 0;
		for (FollowerOrdersEntity followerOrder : followerOrders) {
			try {
				if (followerOrder == null || followerOrder.getBagOrderId() == null) {
					log.warn("Skipping follower close: missing bagOrderId followerOrderId={}",
						followerOrder != null ? followerOrder.getId() : null);
					failOrSkipCount++;
					continue;
				}
				BagOrderEntity followerBag = loadBagOrder(followerOrder.getBagOrderId());
				if (followerBag == null
					|| followerBag.getStatus() != BagOrderStatus.BAG
					|| followerBag.getOrderVolume() == null
					|| followerBag.getOrderVolume().compareTo(BigDecimal.ZERO) <= 0) {
					log.info("Skipping follower close: position already closed bagOrderId={}", followerOrder.getBagOrderId());
					failOrSkipCount++;
					continue;
				}

				BigDecimal closeVolume = calculateCloseVolume(followerBag.getOrderVolume(), leadCloseRatio, leadFullyClosed);
				TradeDirection closeDirection = followerBag.getBuySell() == TradeDirection.BUY
					? TradeDirection.SELL : TradeDirection.BUY;

				OrderCreateVO closeVo = new OrderCreateVO();
				closeVo.setTradeAccountId(followerBag.getTradeAccountId());
				closeVo.setSymbol(followerBag.getSymbol());
				closeVo.setBuySell(closeDirection);
				closeVo.setType(OrderType.MARKET_ORDER);
				closeVo.setMarginType(followerBag.getMarginType());
				closeVo.setOrderVolume(closeVolume);
				closeVo.setExecuteOrderId(followerBag.getId());
				closeVo.setCreateReason(OrderCreateReason.FOLLOW_ORDER);

				R<OrdersEntity> closeResult = tradeClient.createOrder(closeVo);
				if (closeResult != null && closeResult.isSuccess()
					&& closeResult.getData() != null && closeResult.getData().getId() != null) {
					FollowerOrdersEntity followerOutOrder = new FollowerOrdersEntity();
					followerOutOrder.setTradeAccountId(followerOrder.getTradeAccountId());
					followerOutOrder.setLeadOrderId(fill.orderId);
					followerOutOrder.setFollowerId(followerOrder.getFollowerId());
					followerOutOrder.setLeadId(followerOrder.getLeadId());
					followerOutOrder.setBagOrderId(followerOrder.getBagOrderId());
					followerOutOrder.setTradeOrdersId(closeResult.getData().getId());
					followerOutOrder.setBuySell(closeDirection.getCode());
					followerOutOrder.setInOut(TradeType.OUT.getCode());
					followerOutOrder.setCreateTime(LocalDateTime.now());
					followerOutOrder.setUpdateTime(LocalDateTime.now());
					followerOutOrder.setStatus(FollowerOrderStatusEnum.IN_PROGRESS.getValue());
					followerOrdersService.save(followerOutOrder);
					successCount++;
				} else {
					failOrSkipCount++;
					log.warn("Follower close order failed followerId={} bagOrderId={} msg={}",
						followerOrder.getFollowerId(), followerBag.getId(),
						closeResult != null ? closeResult.getMsg() : "null response");
				}
			} catch (Exception ex) {
				failOrSkipCount++;
				log.error("Isolated follower close failure leadId={} followerId={} orderId={} err={}",
					leadEntity.getId(),
					followerOrder != null ? followerOrder.getFollowerId() : null,
					fill.orderId,
					ex.getMessage(),
					ex);
			}
		}

		log.info("Lead OUT trade record propagation complete leadId={} orderId={} bagOrderId={} fullyClosed={} total={} success={} failedOrSkipped={}",
			leadEntity.getId(), fill.orderId, fill.bagOrderId, leadFullyClosed, followerOrders.size(), successCount, failOrSkipCount);
		return true;
	}

	static BigDecimal calculateRatioVolume(BigDecimal leadVolume, BigDecimal ratioPercent, int scale) {
		return leadVolume.multiply(ratioPercent).divide(HUNDRED, Math.max(0, scale), RoundingMode.DOWN);
	}

	static BigDecimal calculateCloseVolume(BigDecimal followerVolume, BigDecimal leadCloseRatio, boolean leadFullyClosed) {
		if (leadFullyClosed) {
			return followerVolume;
		}
		int scale = Math.max(DEFAULT_VOLUME_SCALE, followerVolume.stripTrailingZeros().scale());
		BigDecimal closeVolume = followerVolume.multiply(leadCloseRatio).setScale(scale, RoundingMode.DOWN);
		if (closeVolume.compareTo(BigDecimal.ZERO) <= 0 || closeVolume.compareTo(followerVolume) > 0) {
			return followerVolume;
		}
		return closeVolume;
	}

	private OrdersEntity loadSourceOrder(Long orderId) {
		if (otherMapper == null || orderId == null) {
			return null;
		}
		return otherMapper.getByOrderId(orderId);
	}

	private BagOrderEntity loadBagOrder(Long bagOrderId) {
		if (otherMapper == null || bagOrderId == null) {
			return null;
		}
		return otherMapper.getBagOrderById(bagOrderId);
	}

	private SymbolConfEntity resolveSymbolConf(OrdersEntity sourceOrder, BagOrderEntity leadBag) {
		String conf = (sourceOrder != null && StringUtils.isNotBlank(sourceOrder.getConf()))
			? sourceOrder.getConf()
			: (leadBag != null && StringUtils.isNotBlank(leadBag.getConf()) ? leadBag.getConf() : null);
		if (StringUtils.isBlank(conf)) {
			return null;
		}
		try {
			return SYMBOL_CONF_GSON.fromJson(conf, SymbolConfEntity.class);
		} catch (Exception ex) {
			log.warn("Failed to parse SymbolConfEntity JSON, using default volume scale: {}", ex.getMessage());
			return null;
		}
	}

	private int resolveVolumeScale(SymbolConfEntity symbolConf) {
		if (symbolConf != null && symbolConf.getMinTrade() != null) {
			return Math.max(0, symbolConf.getMinTrade().stripTrailingZeros().scale());
		}
		return DEFAULT_VOLUME_SCALE;
	}

	private MarginType resolveMarginType(OrdersEntity sourceOrder, BagOrderEntity leadBag) {
		if (sourceOrder != null && sourceOrder.getMarginType() != null) {
			return sourceOrder.getMarginType();
		}
		if (leadBag != null && leadBag.getMarginType() != null) {
			return leadBag.getMarginType();
		}
		return MarginType.CROSS_MARGIN;
	}

	private boolean tryAcquireDedupKey(String dedupKey) {
		if (bladeRedis == null || bladeRedis.getRedisTemplate() == null) {
			return true;
		}
		try {
			ValueOperations<String, Object> valueOps = bladeRedis.getRedisTemplate().opsForValue();
			if (valueOps == null) {
				return true;
			}
			Boolean acquired = valueOps.setIfAbsent(dedupKey, "1", DEDUP_TTL);
			return !Boolean.FALSE.equals(acquired);
		} catch (Exception ex) {
			log.warn("Redis dedup unavailable for key={}, falling back to DB idempotency: {}", dedupKey, ex.getMessage());
			return true;
		}
	}

	private void releaseDedupKey(String dedupKey) {
		if (bladeRedis == null || bladeRedis.getRedisTemplate() == null) {
			return;
		}
		try {
			bladeRedis.getRedisTemplate().delete(dedupKey);
		} catch (Exception ex) {
			log.warn("Failed to release Redis dedup key={}: {}", dedupKey, ex.getMessage());
		}
	}

	private void safeAck(Channel channel, long deliveryTag) {
		try {
			channel.basicAck(deliveryTag, false);
		} catch (IOException ex) {
			log.error("Failed to ACK trade records message deliveryTag={} err={}", deliveryTag, ex.getMessage(), ex);
		}
	}

	private void safeNack(Channel channel, long deliveryTag, boolean requeue) {
		try {
			channel.basicNack(deliveryTag, false, requeue);
		} catch (IOException ex) {
			log.error("Failed to NACK trade records message deliveryTag={} requeue={} err={}",
				deliveryTag, requeue, ex.getMessage(), ex);
		}
	}

	private static final class AggregatedTradeFill {
		private final Long tradeAccountId;
		private final Long orderId;
		private Long bagOrderId;
		private final String symbol;
		private final TradeDirection buySell;
		private final TradeType inOut;
		private BigDecimal tradingVolume;
		private BigDecimal tradeAmount;
		private BigDecimal profit;
		private Integer leverageMultiple;

		private AggregatedTradeFill(
			Long tradeAccountId,
			Long orderId,
			Long bagOrderId,
			String symbol,
			TradeDirection buySell,
			TradeType inOut,
			BigDecimal tradingVolume,
			BigDecimal tradeAmount,
			BigDecimal profit,
			Integer leverageMultiple
		) {
			this.tradeAccountId = tradeAccountId;
			this.orderId = orderId;
			this.bagOrderId = bagOrderId;
			this.symbol = symbol;
			this.buySell = buySell;
			this.inOut = inOut;
			this.tradingVolume = tradingVolume;
			this.tradeAmount = tradeAmount;
			this.profit = profit;
			this.leverageMultiple = leverageMultiple;
		}

		private static AggregatedTradeFill from(TradeRecordsEntity record) {
			return new AggregatedTradeFill(
				record.getTradeAccountId(),
				record.getOrderId(),
				record.getBagOrderId(),
				record.getSymbol(),
				record.getBuySell(),
				record.getInOut(),
				record.getTradingVolume(),
				record.getTradeAmount(),
				record.getProfit(),
				record.getLeverageMultiple()
			);
		}

		private void merge(TradeRecordsEntity record) {
			this.tradingVolume = this.tradingVolume.add(record.getTradingVolume());
			if (record.getTradeAmount() != null) {
				this.tradeAmount = this.tradeAmount == null ? record.getTradeAmount() : this.tradeAmount.add(record.getTradeAmount());
			}
			if (record.getProfit() != null) {
				this.profit = this.profit == null ? record.getProfit() : this.profit.add(record.getProfit());
			}
			if (this.bagOrderId == null && record.getBagOrderId() != null) {
				this.bagOrderId = record.getBagOrderId();
			}
			if (this.leverageMultiple == null && record.getLeverageMultiple() != null) {
				this.leverageMultiple = record.getLeverageMultiple();
			}
		}
	}

	private static final class MalformedTradeRecordException extends RuntimeException {
		private MalformedTradeRecordException(String message) {
			super(message);
		}

		private MalformedTradeRecordException(String message, Throwable cause) {
			super(message, cause);
		}
	}
}
