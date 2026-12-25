package org.trade.core.serviceUtils.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import io.jsonwebtoken.lang.Assert;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.utils.I18nUtil;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.redis.cache.BladeRedis;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.SpringUtil;
import org.springblade.system.feign.ISysClient;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springblade.common.constant.RabbitMqConstant;
import org.springblade.common.constant.RedisKey;
import org.trade.core.dto.BagOrderCreateDTO;
import org.trade.core.dto.MarketPriceDTO;
import org.trade.core.dto.SymbolConfDTO;
import org.trade.core.dto.TradeRecordsCreateDTO;
import org.trade.core.entity.*;
import org.trade.core.enums.*;
import org.trade.core.mapper.OrdersMapper;
import org.trade.core.service.*;
import org.trade.core.serviceUtils.*;
import org.trade.core.utils.QuoteFreshnessValidator;
import org.trade.core.utils.SlowTradeStep;
import org.trade.core.vo.TradeRecordCountVO;
import org.trade.core.vo.page.BagOrderPageVO;
import org.trade.core.vo.page.OrdersPageVO;
import org.trade.core.vo.search.BagOrderSearchVO;
import org.trade.core.vo.search.OrdersSearchVO;
import org.trade.core.vo.ws.WsOrderSyncVO;
import org.trade.core.vo.ws.WsTradingSyncVO;
import org.trade.listener.feign.IOrderListenerClient;

import java.math.BigDecimal;
import java.util.*;

/**
 * 交易 服务实现类
 */
@Slf4j
@Service
public class TradeServiceImpl implements ITradeService {

	private static final String DEFAULT_CURRENCY = "USD";

	private Boolean logInput = false;

	@Value("${vts.follow.enabled:false}")
	private boolean followEnabled;

	@Autowired
	private IAccountService accountService;
	@Autowired
	private IMoneyRecordsService moneyRecordsService;
	@Autowired
	private ICacheService cacheService;
	@Autowired
	private ISymbolsService symbolsService;
	@Autowired
	private IAccountGroupService hedgeGroupService;
	@Autowired
	private HedgeFillLedger hedgeLedger;
	@Autowired
	private ITradeRecordsService tradeRecordsService;
	@Autowired
	private IMarginService marginService;
	@Autowired
	private BladeRedis bladeRedis;
	@Autowired
	private IRedisService redisService;
	@Autowired
	private IExchangeSettlementService exchangeSettlementService;
	@Autowired
	private IBagOrderService bagOrderService;
	@Autowired
	private OrdersMapper ordersMapper;
	@Autowired
	private IWsInfoSyncService wsInfoSyncService;
	@Autowired
	private IOrderListenerClient orderListenerClient;
	@Autowired
	private ISysClient sysClient;
	@Autowired
	private RabbitTemplate rabbitTemplate;

	@Value("${vts.trade.max-quote-age-ms:" + QuoteFreshnessValidator.DEFAULT_MAX_QUOTE_AGE_MS + "}")
	private long maxQuoteAgeMs = QuoteFreshnessValidator.DEFAULT_MAX_QUOTE_AGE_MS;

	/** -------------------------------------------------------- 成交记录 start -------------------------------------------------------- */

	/**
	 * 创建成交记录
	 * @param bagOrder
	 * @param tradeRecordsCreateDTO
	 * @param priceData
	 * @param verifyPrice
	 * @return
	 */
	@Override
	public List<TradeRecordsEntity> tradeRecordsCreate(BagOrderEntity bagOrder, TradeRecordsCreateDTO tradeRecordsCreateDTO, JSONObject priceData, Boolean verifyPrice) {
		logInput = verifyPrice;
		List<TradeRecordsEntity> tradeRecordsList = new ArrayList<>();

		// 获取行情价格，先获取深度薄没有再获取实时行情
		List<MarketPriceDTO> marketPriceList = null;
		// 配置信息
		SymbolConfEntity symbolConf = JSON.parseObject(tradeRecordsCreateDTO.getConf(), SymbolConfEntity.class);

		// 获取深度薄，按深度成交
		if (symbolConf.getDepthOfMarket() > 0) {
			// 使用携带价格，没有携带价格取最新行情
			if (priceData != null && priceData.containsKey("buy") && priceData.containsKey("sell")) {
				String depthPriceList = tradeRecordsCreateDTO.getBuySell() == TradeDirection.BUY ? priceData.getString("sell") : priceData.getString("buy");
				marketPriceList = JSONObject.parseArray(depthPriceList, MarketPriceDTO.class);
			} else {
				BigDecimal depthVolume = BigDecimal.ZERO;
				JSONObject depthJson = redisService.getDepthJson(tradeRecordsCreateDTO.getSymbol() + "-" + tradeRecordsCreateDTO.getTradeAccountGroupId());
				Assert.notNull(depthJson, I18nUtil.language("validate.not_market_depth_null"));
				Long ts = QuoteFreshnessValidator.extractTimestamp(depthJson, "ts", "id");
				long allowedAgeMs = QuoteFreshnessValidator.effectiveMaxAgeMs(symbolConf, maxQuoteAgeMs);
				if (!QuoteFreshnessValidator.isTimestampFresh(ts, System.currentTimeMillis(), allowedAgeMs)) {
					throw new IllegalArgumentException(I18nUtil.language("core.market_delay_pause_trade"));
				}
				marketPriceList = new ArrayList<>();
				JSONArray depthPriceList = tradeRecordsCreateDTO.getBuySell() == TradeDirection.BUY ? depthJson.getJSONArray("asks") : depthJson.getJSONArray("bids");

				// 将深度价格转换成list
				for (int i = 0; i < depthPriceList.size(); i ++) {
					JSONObject priceJson = depthPriceList.getJSONObject(i);
					BigDecimal amount = priceJson.getBigDecimal("amount").setScale(2, BigDecimal.ROUND_DOWN);
					marketPriceList.add(new MarketPriceDTO(priceJson.getBigDecimal("price"), amount));
					depthVolume = depthVolume.add(amount);
					if (depthVolume.compareTo(tradeRecordsCreateDTO.getTradeVolume()) > 0) break;
				}
				// 如果深度不够成交，则以最后的深度价格全部成交
				if (marketPriceList.size() > 0 && depthVolume.compareTo(tradeRecordsCreateDTO.getTradeVolume()) < 0) {
					int maxIndex = marketPriceList.size() - 1;
					MarketPriceDTO marketPrice = marketPriceList.get(maxIndex);
					marketPrice.setAmount(new BigDecimal(999999));
					marketPriceList.set(maxIndex, marketPrice);
				}
			}
		}
		// 获取实时行情，按一口价成交
		if (marketPriceList == null) {
			// 使用携带价格，没有携带价格取最新行情
			if (priceData != null && priceData.containsKey("buy") && priceData.containsKey("sell")) {
				String priceList = tradeRecordsCreateDTO.getBuySell() == TradeDirection.BUY ? priceData.getString("sell") : priceData.getString("buy");
				marketPriceList = JSONObject.parseArray(priceList, MarketPriceDTO.class);
			} else {
				JSONObject priceJson = redisService.getPriceJson(tradeRecordsCreateDTO.getSymbol() + "-" + tradeRecordsCreateDTO.getTradeAccountGroupId());
				Long priceTime = QuoteFreshnessValidator.extractTimestamp(priceJson, "id", "ts");
				long allowedAgeMs = QuoteFreshnessValidator.effectiveMaxAgeMs(symbolConf, maxQuoteAgeMs);
				if (!QuoteFreshnessValidator.isTimestampFresh(priceTime, System.currentTimeMillis(), allowedAgeMs)) {
					throw new IllegalArgumentException(I18nUtil.language("core.market_delay_pause_trade"));
				}
				BigDecimal price = tradeRecordsCreateDTO.getBuySell() == TradeDirection.BUY ? priceJson.getBigDecimal("sell") : priceJson.getBigDecimal("buy");
				if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
					throw new IllegalArgumentException(I18nUtil.language("validate.not_market_price_null"));
				}
				marketPriceList = new ArrayList<>();
				marketPriceList.add(new MarketPriceDTO(price, new BigDecimal(999999)));
			}
		}
		Assert.isTrue(marketPriceList != null && marketPriceList.size() != 0, I18nUtil.language("validate.not_market_price_null"));

		// 限价单筛选每一档深度行情，是否符合限价价格，不满足条件的删除
		if (verifyPrice) {
			// 限价单判断价格是否符合要求
			if (tradeRecordsCreateDTO.getType() == OrderType.LIMIT_BUY_ORDER || tradeRecordsCreateDTO.getType() == OrderType.STOP_LOSS_LIMIT_BUY_ORDER
				|| (tradeRecordsCreateDTO.getType() == OrderType.STOP_LOSS_ORDER && tradeRecordsCreateDTO.getBuySell() == TradeDirection.SELL)
				|| (tradeRecordsCreateDTO.getType() == OrderType.TAKE_PROFIT_ORDER && tradeRecordsCreateDTO.getBuySell() == TradeDirection.BUY)) {
				// 限价单【买】 & 止损限价买入单【已触发】 & 止盈单【买】 & 止损单【卖】, 限价价格 >= 当前价格
				Iterator<MarketPriceDTO> marketPriceIterator = marketPriceList.iterator();
				while (marketPriceIterator.hasNext()) {
					MarketPriceDTO marketPrice = marketPriceIterator.next();
					if (tradeRecordsCreateDTO.getLimitPrice().compareTo(marketPrice.getPrice()) < 0) marketPriceIterator.remove();
				}
			} else if (tradeRecordsCreateDTO.getType() == OrderType.LIMIT_SELL_ORDER || tradeRecordsCreateDTO.getType() == OrderType.STOP_LOSS_LIMIT_SELL_ORDER
				|| (tradeRecordsCreateDTO.getType() == OrderType.STOP_LOSS_ORDER && tradeRecordsCreateDTO.getBuySell() == TradeDirection.BUY)
				|| (tradeRecordsCreateDTO.getType() == OrderType.TAKE_PROFIT_ORDER && tradeRecordsCreateDTO.getBuySell() == TradeDirection.SELL)) {
				// 限价单【卖】 & 止损限价卖出单【已触发】 & 止盈单【卖】 & 止损单【买】, 限价价格 <= 当前价格
				Iterator<MarketPriceDTO> marketPriceIterator = marketPriceList.iterator();
				while (marketPriceIterator.hasNext()) {
					MarketPriceDTO marketPrice = marketPriceIterator.next();
					if (tradeRecordsCreateDTO.getLimitPrice().compareTo(marketPrice.getPrice()) > 0) marketPriceIterator.remove();
				}
			}
		}

		if (bagOrder == null) {
			// 没有查询到持仓订单，统一都是新建持仓单
			createTradeRecords(tradeRecordsCreateDTO, tradeRecordsList, marketPriceList, null, TradeType.IN, tradeRecordsCreateDTO.getTradeVolume());
		} else {
			/**
			 * 有对应的持仓单：
			 * 		锁仓模式下是平仓，但是平仓大小要等于或小于持仓单，锁仓模式和净额模式2一致
			 * 		净额模式下：
			 * 			1、委托单和持仓单买卖方向一致，是加仓操作，占用保证金，生成一条IN的成交记录
			 * 			2、委托单和持仓单买卖方向不一致，且委托单数量等于或小于持仓单，生成一条OUT的成交记录
			 * 			3、委托单和持仓单买卖方向不一致，且委托单数量大于持仓单，生成一条OUT的成交记录和一条IN的成交记录
			 */
			if (tradeRecordsCreateDTO.getBuySell() == bagOrder.getBuySell()) {
				// 创建成交记录
				createTradeRecords(tradeRecordsCreateDTO, tradeRecordsList, marketPriceList, bagOrder.getId(), TradeType.IN, tradeRecordsCreateDTO.getTradeVolume());
			} else {
				if (tradeRecordsCreateDTO.getTradeVolume().compareTo(bagOrder.getOrderVolume()) <= 0) {
					// 创建成交记录
					createTradeRecords(tradeRecordsCreateDTO, tradeRecordsList, marketPriceList, bagOrder.getId(), TradeType.OUT, tradeRecordsCreateDTO.getTradeVolume());
				} else {
					BigDecimal subtract = tradeRecordsCreateDTO.getTradeVolume().subtract(bagOrder.getOrderVolume());
					// 创建OUT成交记录
					createTradeRecords(tradeRecordsCreateDTO, tradeRecordsList, marketPriceList, bagOrder.getId(), TradeType.OUT, bagOrder.getOrderVolume());
					// 创建IN成交记录
					createTradeRecords(tradeRecordsCreateDTO, tradeRecordsList, marketPriceList, bagOrder.getId(), TradeType.IN, subtract);
				}
			}
		}
		return tradeRecordsList;
	}

	/**
	 * 创建成交记录
	 * @param tradeRecordsList
	 * @param marketPriceList
	 * @param bagOrdertId
	 * @param tradeType
	 * @param volume
	 */
	private void createTradeRecords(TradeRecordsCreateDTO tradeRecordsCreateDTO, List<TradeRecordsEntity> tradeRecordsList, List<MarketPriceDTO> marketPriceList,
									Long bagOrdertId, TradeType tradeType, BigDecimal volume) {
		BigDecimal orderVolume = volume;
		ListIterator<MarketPriceDTO> marketPriceIterator = marketPriceList.listIterator();
		while (marketPriceIterator.hasNext()) {
			MarketPriceDTO marketPrice = marketPriceIterator.next();
			BigDecimal depthStratumVolume = marketPrice.getAmount();
			do {
				if (depthStratumVolume.compareTo(BigDecimal.ZERO) > 0) {
					BigDecimal tradeVolume = orderVolume.compareTo(depthStratumVolume) <= 0 ? orderVolume : depthStratumVolume;
					TradeRecordsEntity tradeRecord = getTradeRecordsEntity(tradeRecordsCreateDTO, bagOrdertId,
						tradeVolume, tradeType, tradeType == TradeType.IN ? marketPrice.getPrice() : null,
						tradeType == TradeType.OUT ? marketPrice.getPrice() : null, null);
					tradeRecordsList.add(tradeRecord);
					orderVolume = orderVolume.subtract(tradeVolume);
					depthStratumVolume = depthStratumVolume.subtract(tradeVolume);
					marketPrice.setAmount(depthStratumVolume);
				}
			} while (orderVolume.compareTo(BigDecimal.ZERO) > 0 && depthStratumVolume.compareTo(BigDecimal.ZERO) > 0);
			marketPriceIterator.set(marketPrice); // 修改数量
			if (depthStratumVolume.compareTo(BigDecimal.ZERO) == 0) marketPriceIterator.remove();
			if (orderVolume.compareTo(BigDecimal.ZERO) == 0) break;
		}
	}

	/**
	 * 创建成交记录实体类
	 * @param tradeRecordsCreateDTO
	 * @param bagOrdertId
	 * @param volume
	 * @param tradeType
	 * @param startPrice
	 * @param tradePrice
	 * @param priceValueId
	 * @return
	 */
	private TradeRecordsEntity getTradeRecordsEntity(TradeRecordsCreateDTO tradeRecordsCreateDTO, Long bagOrdertId, BigDecimal volume,
													 TradeType tradeType, BigDecimal startPrice, BigDecimal tradePrice, String priceValueId) {
		// 盈亏汇率
		String symbolProfitExchangeRate = null;
		if (tradeRecordsCreateDTO.getExchangeRate() != null && JSON.isValidObject(tradeRecordsCreateDTO.getExchangeRate())) {
			JSONObject exchangeRateJson = JSONObject.parseObject(tradeRecordsCreateDTO.getExchangeRate());
			symbolProfitExchangeRate = exchangeRateJson.getString("profit");
		}
		// 交易额
		SymbolConfEntity symbolConf = JSON.parseObject(tradeRecordsCreateDTO.getConf(), SymbolConfEntity.class);
		AccountEntity account = (accountService != null && tradeRecordsCreateDTO.getTradeAccountId() != null)
			? accountService.getAccount(tradeRecordsCreateDTO.getTradeAccountId()) : null;
		String accountCurrency = resolveAccountCurrency(account, tradeRecordsCreateDTO.getTradeAccountGroupId());
		BigDecimal price = startPrice != null ? startPrice : tradePrice;
		// 总交易额 = 成交价格 * 手数 * 合约大小
		BigDecimal tradeAmountTotal = price.multiply(tradeRecordsCreateDTO.getOrderVolume()).multiply(new BigDecimal(symbolConf.getContractSize()));
		// 交易额:tradeAmount 盈利货币 转换汇率 账户结算货币（默认 USD）
		if (symbolConf.getProfitCurrency() != null
			&& !symbolConf.getProfitCurrency().equalsIgnoreCase(accountCurrency)
			&& tradeAmountTotal.compareTo(BigDecimal.ZERO) != 0) {
			tradeAmountTotal = exchangeSettlementService.exchangeSettlementUsd(symbolConf.getProfitCurrency(), tradeAmountTotal, accountCurrency, symbolProfitExchangeRate);
		}
		// 单条成交记录交易额 = （成交手数 / 委托手数）* 总交易额
		BigDecimal tradeAmount = volume.divide(tradeRecordsCreateDTO.getOrderVolume(), 8, BigDecimal.ROUND_DOWN).multiply(tradeAmountTotal);

		// 计算成交部分的手续费
		BigDecimal handlingFees = BigDecimal.ZERO;
		if (tradeType == TradeType.IN) {
			// 委托单手续费
			BigDecimal orderHandlingFees = handlingFees(tradeRecordsCreateDTO.getConf(),  tradeRecordsCreateDTO.getType(),
				tradeRecordsCreateDTO.getOrderVolume(), tradeAmountTotal);
			// 成交手续费 = （成交手数 / 委托手数）* 委托单手续费
			handlingFees = volume.divide(tradeRecordsCreateDTO.getOrderVolume(), 8, BigDecimal.ROUND_DOWN).multiply(orderHandlingFees);
		}
		Long userId = account != null ? account.getClientId() : null;
		TradeRecordsEntity tradeRecord = new TradeRecordsEntity(
			null,
			tradeRecordsCreateDTO.getTradeAccountId(),
			userId,
			tradeRecordsCreateDTO.getOrderId(),
			bagOrdertId,
			tradeRecordsCreateDTO.getSymbol(),
			tradeRecordsCreateDTO.getMode(),
			tradeRecordsCreateDTO.getBuySell(),
			volume,
			tradeAmount,
			startPrice,
			tradePrice,
			priceValueId,
			tradeType,
			tradeRecordsCreateDTO.getLeverageMultiple(),
			null,
			symbolProfitExchangeRate,
			handlingFees,
			BigDecimal.ZERO,
			tradeRecordsCreateDTO.getConf(),
			null);
		if (logInput) log.warn("=== 成交记录：{}", tradeRecord.inputLog());

		return tradeRecord;
	}

	/**
	 * 计算手续费
	 * @param conf
	 * @param type
	 * @param volume
	 * @param tradeAmountTotal
	 * @return
	 */
	static BigDecimal releasePaidFees(BagOrderEntity bagOrder, BigDecimal volume) {
		BigDecimal paid = bagOrder.getPaidHandlingFees() == null ? BigDecimal.ZERO : bagOrder.getPaidHandlingFees();
		BigDecimal released = bagOrder.getOrderVolume().compareTo(volume) == 0 ? paid
			: paid.multiply(volume).divide(bagOrder.getOrderVolume(), 8, BigDecimal.ROUND_DOWN);
		bagOrder.setPaidHandlingFees(paid.subtract(released));
		return released;
	}

	static BigDecimal settlementHandlingFees(TradeRecordsEntity record) {
		if (record.getInOut() == TradeType.IN && !chargeOnOpen(record.getRemark())) record.setHandlingFees(BigDecimal.ZERO);
		return record.getHandlingFees();
	}

	static boolean chargeOnOpen(String conf) {
		SymbolConfEntity symbolConf = JSON.parseObject(conf, SymbolConfEntity.class);
		if (symbolConf == null || symbolConf.getTransactionFeeConf() == null) return false;
		return "OPEN".equals(JSON.parseObject(symbolConf.getTransactionFeeConf()).getString("chargeTiming"));
	}

	BigDecimal handlingFees(String conf, OrderType type, BigDecimal volume, BigDecimal tradeAmountTotal) {
		SymbolConfEntity symbolConf = JSON.parseObject(conf, SymbolConfEntity.class);
		if (symbolConf.getTransactionFeeConf()!=null) {
			JSONObject handlingFees = JSON.parseObject(symbolConf.getTransactionFeeConf());
			if (handlingFees.containsKey("type")) {
				if (handlingFees.getString("type").equals("trade_vol")) {
					return fitFees(handlingFees, tradeAmountTotal, type, tradeAmountTotal, volume);
				} else if (handlingFees.getString("type").equals("trade_hand")) {
					// 交易手数 = 手数
					BigDecimal tradeVolume = volume;
					return fitFees(handlingFees, tradeVolume, type, tradeAmountTotal, volume);
				}
			}
		}
		return BigDecimal.ZERO;
	}

	/**
	 * 匹配手续费扣除机制
	 * @param handlingFees
	 * @param tradeVolume
	 * @param orderType
	 * @param contractValueTotal
	 * @param handValue
	 * @return
	 */
	private BigDecimal fitFees(JSONObject handlingFees, BigDecimal tradeVolume, OrderType orderType, BigDecimal contractValueTotal, BigDecimal handValue) {
		JSONArray feesList = handlingFees.getJSONArray(handlingFees.getString("type"));
		if (feesList !=null) {
			for (int i = 0; i < feesList.size(); i ++) {
				JSONObject feesJson = feesList.getJSONObject(i);
				if (feesJson.getBigDecimal("from").compareTo(tradeVolume) <= 0
					&& feesJson.getBigDecimal("to").compareTo(tradeVolume) >= 0) {
					BigDecimal returnFee = BigDecimal.ZERO;
					// 市价、限价
					BigDecimal feeValue = orderType == OrderType.MARKET_ORDER ? feesJson.getBigDecimal("market_fee") : feesJson.getBigDecimal("limit_fee");
					// 货币、百分比
					if(feesJson.getString("compute_mode").equals("percentage")) {
						// 计算模式[百分比] = 合约价值 * 手续费百分比
						returnFee = contractValueTotal.multiply(feeValue.divide(new BigDecimal(100), 8, BigDecimal.ROUND_DOWN));
						if (logInput) log.warn("===【手续费[百分比]】: {} = {} * {}", returnFee, contractValueTotal, feeValue.divide(new BigDecimal(100), 8, BigDecimal.ROUND_DOWN));
					} else if(feesJson.getString("compute_mode").equals("currency")) {
						// 计算模式[货币] = 手续费 * 手数
						returnFee = feeValue.multiply(handValue);
						if (logInput) log.warn("===【手续费[货币]】: {} = {} * {}", returnFee, feeValue, handValue);
					}
					// 最大、最小
					if(feesJson.getBigDecimal("min_value").compareTo(returnFee) > 0) {
						returnFee = feesJson.getBigDecimal("min_value");
						if (logInput) log.warn("===【手续费[MIN]】: {}", returnFee);
					} else if(feesJson.getBigDecimal("max_value").compareTo(returnFee) < 0) {
						returnFee = feesJson.getBigDecimal("max_value");
						if (logInput) log.warn("===【手续费[MAX]】: {}", returnFee);
					}
					return returnFee.negate();
				}
			}
		}
		return BigDecimal.ZERO;
	}

	/** -------------------------------------------------------- 成交记录 end -------------------------------------------------------- */

	/** -------------------------------------------------------- 处理持仓单 start -------------------------------------------------------- */

	/**
	 * 更新持仓单
	 * @param tradeBagOrder
	 * @param tradeRecordsList
	 * @param bagOrderCreateDTO
	 * @return
	 */
	@Override
	public BagOrderEntity updateBagOrder(BagOrderEntity tradeBagOrder, List<TradeRecordsEntity> tradeRecordsList, BagOrderCreateDTO bagOrderCreateDTO) {
		return updateBagOrder(tradeBagOrder, tradeRecordsList, bagOrderCreateDTO, null, null);
	}

	/**
	 * 更新持仓单
	 * @param tradeBagOrder
	 * @param tradeRecordsList
	 * @param bagOrderCreateDTO
	 * @param symbolMarginExchangeRate 汇率
	 * @param symbolProfitExchangeRate
	 * @return
	 */
	@Override
	public BagOrderEntity updateBagOrder(BagOrderEntity tradeBagOrder, List<TradeRecordsEntity> tradeRecordsList, BagOrderCreateDTO bagOrderCreateDTO, String symbolMarginExchangeRate, String symbolProfitExchangeRate) {
		// 修改持仓单，更新redis和数据库，并计算盈亏
		BagOrderEntity bagOrder = tradeBagOrder;
		// 先处理平仓
		for (TradeRecordsEntity tradeRecord : tradeRecordsList) {
			if (tradeRecord.getInOut() == TradeType.OUT) {
				bagOrder = bigOrderOut(bagOrder, tradeRecord, bagOrderCreateDTO, symbolMarginExchangeRate, symbolProfitExchangeRate);
			}
		}
		// 后处理开仓
		for (TradeRecordsEntity tradeRecord : tradeRecordsList) {
			if (tradeRecord.getInOut() == TradeType.IN) {
				bagOrder = bigOrderIn(bagOrder, tradeRecord, bagOrderCreateDTO, symbolMarginExchangeRate, symbolProfitExchangeRate);
			}
		}
		Assert.notNull(bagOrder, I18nUtil.language("validate.not_null", "bagOrder"));

		// 判断持仓单是否全部成交，全部成交则标记完成
		if (bagOrder.getOrderVolume().compareTo(BigDecimal.ZERO) == 0) {
			// 统计订单总持仓量,总盈亏。并修改订单持仓状态
			bagOrder.setStatus(BagOrderStatus.FINISH);
		}

		return bagOrder;
	}

	/**
	 * IN成交订单更新持仓单
	 * @param bagOrder
	 * @param tradeRecord
	 * @param bagOrderCreateDTO
	 * @param symbolMarginExchangeRate
	 * @param symbolProfitExchangeRate
	 * @return
	 */
	private BagOrderEntity bigOrderIn (BagOrderEntity bagOrder, TradeRecordsEntity tradeRecord, BagOrderCreateDTO bagOrderCreateDTO, String symbolMarginExchangeRate, String symbolProfitExchangeRate) {
		if (bagOrder == null) bagOrder = createBagOrder(tradeRecord, bagOrderCreateDTO);
		saveExchangeRate(symbolMarginExchangeRate, symbolProfitExchangeRate, bagOrder);		// 保存汇率
		bagOrder.setTradeAmount(bagOrder.getTradeAmount().add(tradeRecord.getTradeAmount()));	// 交易额

		// 止盈、止损不为空时，存入持仓单
		if (bagOrderCreateDTO.getStopLoss() != null || bagOrder.getOrderVolume().compareTo(BigDecimal.ZERO) == 0) bagOrder.setStopLoss(bagOrderCreateDTO.getStopLoss());
		if (bagOrderCreateDTO.getTakeProfit() != null || bagOrder.getOrderVolume().compareTo(BigDecimal.ZERO) == 0) bagOrder.setTakeProfit(bagOrderCreateDTO.getTakeProfit());

		// 开车均价（持仓单开仓价格 * 持仓单手数 + 委托单开仓价格 * 委托单手数）/（持仓单手数 + 委托单手数）
		BigDecimal startPrice = bagOrder.getStartPrice().multiply(bagOrder.getOrderVolume()).add(tradeRecord.getStartPrice().multiply(tradeRecord.getTradingVolume()))
			.divide(bagOrder.getOrderVolume().add(tradeRecord.getTradingVolume()), 8, BigDecimal.ROUND_DOWN);
		bagOrder.setStartPrice(startPrice);

		// 加入新手续费
		bagOrder.setHandlingFees(bagOrder.getHandlingFees().add(tradeRecord.getHandlingFees()));
		if (chargeOnOpen(tradeRecord.getRemark())) {
			bagOrder.setPaidHandlingFees((bagOrder.getPaidHandlingFees() == null ? BigDecimal.ZERO : bagOrder.getPaidHandlingFees())
				.add(tradeRecord.getHandlingFees()));
		}
		bagOrder.setBuySell(bagOrder.getOrderVolume().compareTo(BigDecimal.ZERO) != 0 ? bagOrder.getBuySell() : tradeRecord.getBuySell());
		bagOrder.setOrderVolume(bagOrder.getOrderVolume().add(tradeRecord.getTradingVolume()));
		bagOrder.setLeverageMultiple(tradeRecord.getLeverageMultiple());	// 以新的杠杆为主

		// 逐仓模式加新订单保证金
		if (bagOrderCreateDTO.getMarginType() == MarginType.ISOLATED_MARGIN) {
			String accountCurrency = resolveAccountCurrency(
				bagOrder.getTradeAccountId() != null ? bagOrder.getTradeAccountId() : tradeRecord.getTradeAccountId(),
				bagOrder.getAccountGroupId() != null ? bagOrder.getAccountGroupId() : bagOrderCreateDTO.getAccountGroupId());
			BigDecimal orderMargin = marginService.computeOrderBaseMargin(tradeRecord.getTradingVolume(), tradeRecord.getLeverageMultiple(), tradeRecord.getRemark(), tradeRecord.getStartPrice(), symbolMarginExchangeRate, accountCurrency);
			bagOrder.setOrderMargin(bagOrder.getOrderMargin().add(orderMargin));
			// 基础保证金
			BigDecimal orderBaseMargin = marginService.computeOrderBaseMargin(bagOrder.getOrderVolume(), bagOrder.getLeverageMultiple(), tradeRecord.getRemark(), bagOrder.getStartPrice(), symbolMarginExchangeRate, accountCurrency);
			bagOrder.setOrderBaseMargin(orderBaseMargin);
		}

		log.warn("===【IN】更新持仓单：{}", bagOrder.inputLog());
		return bagOrder;
	}

	/**
	 * OUT成交订单更新持仓单
	 * @param bagOrder
	 * @param tradeRecord
	 * @param bagOrderCreateDTO
	 * @param symbolMarginExchangeRate
	 * @param symbolProfitExchangeRate
	 * @return
	 */
	private BagOrderEntity bigOrderOut (BagOrderEntity bagOrder, TradeRecordsEntity tradeRecord, BagOrderCreateDTO bagOrderCreateDTO, String symbolMarginExchangeRate, String symbolProfitExchangeRate) {
		Assert.notNull(bagOrder, I18nUtil.language("validate.not_null", "bagOrder"));
		saveExchangeRate(symbolMarginExchangeRate, symbolProfitExchangeRate, bagOrder);		// 保存汇率
		bagOrder.setLeverageMultiple(tradeRecord.getLeverageMultiple());	// 以新的杠杆为主

		// 止盈、止损不为空时，存入持仓单
		if (bagOrderCreateDTO.getStopLoss() != null) bagOrder.setStopLoss(bagOrderCreateDTO.getStopLoss());
		if (bagOrderCreateDTO.getTakeProfit() != null) bagOrder.setTakeProfit(bagOrderCreateDTO.getTakeProfit());

		// 计算持仓单成交部分的库存费
		BigDecimal interestFees = bagOrder.getInterestFees();
		if (bagOrder.getInterestFees()!=null && bagOrder.getInterestFees().compareTo(BigDecimal.ZERO) != 0) {
			if (bagOrder.getOrderVolume().compareTo(tradeRecord.getTradingVolume()) > 0) {
				// 成交库存费 = 成交手数 / 持仓手数 * 持仓库存费
				interestFees = tradeRecord.getTradingVolume().divide(bagOrder.getOrderVolume(), 8, BigDecimal.ROUND_DOWN).multiply(bagOrder.getInterestFees());
				log.warn("===【OUT】库存费: {} = {} / {} * {}", interestFees, tradeRecord.getTradingVolume(), bagOrder.getOrderVolume(), bagOrder.getInterestFees());
			}
		}
		// 计算持仓单成交部分的手续费
		BigDecimal handlingFees = bagOrder.getHandlingFees();
		if (bagOrder.getHandlingFees()!=null && bagOrder.getHandlingFees().compareTo(BigDecimal.ZERO) != 0) {
			if (bagOrder.getOrderVolume().compareTo(tradeRecord.getTradingVolume()) > 0) {
				// 成交手续费 = 成交手数 / 持仓手数 * 持仓手续费
				handlingFees = bagOrder.getHandlingFees().multiply(tradeRecord.getTradingVolume()).divide(bagOrder.getOrderVolume(), 8, BigDecimal.ROUND_DOWN);
				log.warn("===【OUT】手续费: {} = {} / {} * {}", handlingFees, tradeRecord.getTradingVolume(), bagOrder.getOrderVolume(), bagOrder.getHandlingFees());
			}
		}

		// 逐仓模式减新订单保证金
		if (bagOrderCreateDTO.getMarginType() == MarginType.ISOLATED_MARGIN) {
			String accountCurrency = resolveAccountCurrency(
				bagOrder.getTradeAccountId() != null ? bagOrder.getTradeAccountId() : tradeRecord.getTradeAccountId(),
				bagOrder.getAccountGroupId() != null ? bagOrder.getAccountGroupId() : bagOrderCreateDTO.getAccountGroupId());
			// 追加保证金后1手的平均保证金
			BigDecimal oneMargin = bagOrder.getOrderMargin().divide(bagOrder.getOrderVolume(), 8, BigDecimal.ROUND_DOWN);
			// 订单保证金 = 原订单保证金 -（平仓手数 * 追加保证金后1手的平均保证金）
			BigDecimal subtract = bagOrder.getOrderMargin().subtract(tradeRecord.getTradingVolume().multiply(oneMargin));
			bagOrder.setOrderMargin(subtract);
			// 基础保证金
			BigDecimal orderBaseMargin = marginService.computeOrderBaseMargin(bagOrder.getOrderVolume().subtract(tradeRecord.getTradingVolume()),
				bagOrder.getLeverageMultiple(), tradeRecord.getRemark(), bagOrder.getStartPrice(), symbolMarginExchangeRate, accountCurrency);
			bagOrder.setOrderBaseMargin(orderBaseMargin);
		}

		// 已在开仓扣款的部分只从持仓展示余额移除，不再形成平仓扣款。
		BigDecimal releasedPaidFees = releasePaidFees(bagOrder, tradeRecord.getTradingVolume());
		// 扣除手续费、手数、库存费
		bagOrder.setInterestFees(bagOrder.getInterestFees().subtract(interestFees));
		bagOrder.setHandlingFees(bagOrder.getHandlingFees().subtract(handlingFees));
		bagOrder.setOrderVolume(bagOrder.getOrderVolume().subtract(tradeRecord.getTradingVolume()));

		// 计算盈亏
		tradeRecord.setStartPrice(bagOrder.getStartPrice());
		SymbolConfDTO symbolConf = JSON.parseObject(bagOrderCreateDTO.getConf(), SymbolConfDTO.class);
		BigDecimal profitOrLoss = profitOrLoss(tradeRecord, bagOrder, tradeRecord.getTradePrice(), symbolConf, symbolProfitExchangeRate);

		// 记录盈亏
		tradeRecord.setProfit(profitOrLoss);
		// 记录手续费 = 持仓单扣除部分手续费 + 成交手续费
		tradeRecord.setHandlingFees(handlingFees.subtract(releasedPaidFees).add(tradeRecord.getHandlingFees()));
		// 记录库存费
		tradeRecord.setInterestFees(interestFees);

		log.warn("===【OUT】更新持仓单：{}", bagOrder.inputLog());
		return bagOrder;
	}

	/**
	 * 创建持仓单
	 * @param tradeRecord
	 * @param bagOrderCreateDTO
	 * @return
	 */
	private BagOrderEntity createBagOrder(TradeRecordsEntity tradeRecord, BagOrderCreateDTO bagOrderCreateDTO) {
		BagOrderEntity bagOrder = new BagOrderEntity();
		BeanUtils.copyProperties(tradeRecord, bagOrder);
		bagOrder.setId(tradeRecord.getBagOrderId());
		bagOrder.setAccountGroupId(bagOrderCreateDTO.getAccountGroupId());
		bagOrder.setHandlingFees(BigDecimal.ZERO);
		bagOrder.setInterestFees(BigDecimal.ZERO);
		bagOrder.setMode(bagOrderCreateDTO.getMode());
		bagOrder.setMarginType(bagOrderCreateDTO.getMarginType());
		bagOrder.setOrderMargin(bagOrderCreateDTO.getMarginType() == MarginType.ISOLATED_MARGIN ? BigDecimal.ZERO : bagOrderCreateDTO.getOrderMargin());
		bagOrder.setOrderBaseMargin(bagOrderCreateDTO.getMarginType() == MarginType.ISOLATED_MARGIN ? BigDecimal.ZERO : bagOrderCreateDTO.getOrderMargin());
		bagOrder.setExchangeRate(bagOrderCreateDTO.getExchangeRate());
		bagOrder.setOrderVolume(BigDecimal.ZERO);
		bagOrder.setTradeAmount(BigDecimal.ZERO);
		bagOrder.setStartPrice(tradeRecord.getStartPrice());
		bagOrder.setTakeProfit(bagOrderCreateDTO.getTakeProfit());
		bagOrder.setStopLoss(bagOrderCreateDTO.getStopLoss());
		bagOrder.setConf(bagOrderCreateDTO.getConf());
		bagOrder.setLeverageMultiple(bagOrderCreateDTO.getLeverageMultiple());
		bagOrder.setStatus(BagOrderStatus.BAG);
		bagOrder.setRemark(null);
		return bagOrder;
	}

	/**
	 * 保存汇率
	 * @param symbolMarginExchangeRate
	 * @param symbolProfitExchangeRate
	 * @param bagOrder
	 */
	private void saveExchangeRate(String symbolMarginExchangeRate, String symbolProfitExchangeRate, BagOrderEntity bagOrder) {
		// 保存汇率
		if (symbolMarginExchangeRate != null) {
			JSONObject exchangeRate = null;
			if (bagOrder.getExchangeRate() != null && JSON.isValidObject(bagOrder.getExchangeRate()))
				exchangeRate = JSONObject.parseObject(bagOrder.getExchangeRate());
			else exchangeRate = new JSONObject();
			exchangeRate.put("margin", symbolMarginExchangeRate);
			bagOrder.setExchangeRate(exchangeRate.toJSONString());
		}
		if (symbolProfitExchangeRate != null) {
			JSONObject exchangeRate = null;
			if (bagOrder.getExchangeRate() != null && JSON.isValidObject(bagOrder.getExchangeRate()))
				exchangeRate = JSONObject.parseObject(bagOrder.getExchangeRate());
			else exchangeRate = new JSONObject();
			exchangeRate.put("profit", symbolProfitExchangeRate);
			bagOrder.setExchangeRate(exchangeRate.toJSONString());
		}
	}


	/** -------------------------------------------------------- 处理持仓单 end -------------------------------------------------------- */

	/**
	 * 获取生成成交记录持仓单（注意：开仓情况下成交记录为空）
	 * @param tradeRecordsCreateDTO
	 * @return
	 */
	@Override
	public BagOrderEntity tradeBagOrder(TradeRecordsCreateDTO tradeRecordsCreateDTO) {
		BagOrderEntity bagOrder = null;

		// 无论净值还是锁仓模式，携带执行订单号的统一去查持仓单
		if (tradeRecordsCreateDTO.getExecuteOrderId() != null){
			bagOrder = redisService.getBagOrder(tradeRecordsCreateDTO.getSymbol(), tradeRecordsCreateDTO.getTradeAccountGroupId(), tradeRecordsCreateDTO.getExecuteOrderId());
			Assert.notNull(bagOrder, I18nUtil.language("validate.not_null", "ExecuteOrder"));
			Assert.isTrue(bagOrder.getOrderVolume().compareTo(BigDecimal.ZERO) != 0 || bagOrder.getStatus() == BagOrderStatus.BAG, I18nUtil.language("core.bag_order_finish"));
			// 携带执行订单号平仓，委托单买卖方向必须和持仓单相反，且订单数量要等于或小于持仓单
			Assert.isTrue(tradeRecordsCreateDTO.getExecuteOrderId() != null
					&& tradeRecordsCreateDTO.getBuySell() != bagOrder.getBuySell()
					&& tradeRecordsCreateDTO.getTradeVolume().compareTo(bagOrder.getOrderVolume()) <= 0,
				"委托单与持仓单不对应");
		} else {
			// 根据持仓订单信息，判断是净额
			if (tradeRecordsCreateDTO.getMode() == OrderMode.NETTING) {
				try (var timer = new SlowTradeStep("position.nettingLookup", tradeRecordsCreateDTO.getSymbol())) {
					bagOrder = redisService.getNettingBagOrder(
						tradeRecordsCreateDTO.getTradeAccountId(),
						tradeRecordsCreateDTO.getTradeAccountGroupId(),
						tradeRecordsCreateDTO.getSymbol(),
						tradeRecordsCreateDTO.getMarginType());
					if (bagOrder == null) {
						QueryWrapper<BagOrderEntity> bagOrderQW = new QueryWrapper<>();
						bagOrderQW.eq("trade_account_id", tradeRecordsCreateDTO.getTradeAccountId());
						bagOrderQW.eq("symbol", tradeRecordsCreateDTO.getSymbol());
						bagOrderQW.eq("mode", tradeRecordsCreateDTO.getMode().getCode());
						bagOrderQW.eq("margin_type", tradeRecordsCreateDTO.getMarginType().getCode());
						bagOrderQW.eq("status", BagOrderStatus.BAG.getCode());
						bagOrder = bagOrderService.list(bagOrderQW).stream().findFirst().orElse(null);
					}
				}
			}
		}
		if (logInput && bagOrder != null) log.warn("=== 成交持仓单: {}", bagOrder.inputLog());
		return bagOrder;
	}

	/**
	 * 计算盈亏
	 * @param tradeRecord
	 * @param bagOrder
	 * @param price
	 * @param symbolConf
	 * @param symbolProfitExchangeRate
	 * @return
	 */
	@Override
	public BigDecimal profitOrLoss(TradeRecordsEntity tradeRecord, BagOrderEntity bagOrder, BigDecimal price, SymbolConfDTO symbolConf, String symbolProfitExchangeRate) {
		Long accountId = bagOrder != null && bagOrder.getTradeAccountId() != null
			? bagOrder.getTradeAccountId()
			: (tradeRecord != null ? tradeRecord.getTradeAccountId() : null);
		Long accountGroupId = bagOrder != null ? bagOrder.getAccountGroupId() : null;
		String accountCurrency = resolveAccountCurrency(accountId, accountGroupId);
		return profitOrLoss(tradeRecord, bagOrder, price, symbolConf, symbolProfitExchangeRate, accountCurrency);
	}

	@Override
	public BigDecimal profitOrLoss(TradeRecordsEntity tradeRecord, BagOrderEntity bagOrder, BigDecimal price, SymbolConfDTO symbolConf, String symbolProfitExchangeRate, String accountCurrency) {
		BigDecimal profitOrLoss = null;
		if (bagOrder.getBuySell() == TradeDirection.BUY){
			// 盈亏 = (平仓卖价格 - 建仓买价格) * 手数 * 合约单位
			profitOrLoss = price.subtract(bagOrder.getStartPrice()).multiply(tradeRecord.getTradingVolume()).multiply(new BigDecimal(symbolConf.getContractSize()));
			log.warn("===【BUY】盈亏: {} = ({} - {}) * {} * {}", profitOrLoss, price, bagOrder.getStartPrice(), tradeRecord.getTradingVolume(), symbolConf.getContractSize());
		} else if (bagOrder.getBuySell() == TradeDirection.SELL) {
			// 盈亏 = (建仓卖价格 - 平仓买价格) * 手数 * 合约单位
			profitOrLoss = bagOrder.getStartPrice().subtract(price).multiply(tradeRecord.getTradingVolume()).multiply(new BigDecimal(symbolConf.getContractSize()));
			log.warn("===【SELL】盈亏: {} = ({} - {}) * {} * {}", profitOrLoss, bagOrder.getStartPrice(), price, tradeRecord.getTradingVolume(), symbolConf.getContractSize());
		}

		// profitOrLoss 盈利货币 转换汇率 账户结算货币（默认 USD）
		String settlementCurrency = normalizeCurrency(accountCurrency);
		if (symbolConf.getProfitCurrency() != null
			&& !symbolConf.getProfitCurrency().equalsIgnoreCase(settlementCurrency)
			&& profitOrLoss != null
			&& profitOrLoss.compareTo(BigDecimal.ZERO) != 0) {
			profitOrLoss = exchangeSettlementService.exchangeSettlementUsd(symbolConf.getProfitCurrency(), profitOrLoss, settlementCurrency, symbolProfitExchangeRate);
		}
		return profitOrLoss;
	}

	/**
	 * 获取汇率
	 * @param exchangeRateJson
	 * @param currency
	 * @param exchangeRateType
	 * @return
	 */
	@Override
	public String exchangeRate(JSONObject exchangeRateJson, String currency, String exchangeRateType) {
		return exchangeRate(exchangeRateJson, currency, exchangeRateType, DEFAULT_CURRENCY);
	}

	@Override
	public String exchangeRate(JSONObject exchangeRateJson, String currency, String exchangeRateType, String accountCurrency) {
		String settlementCurrency = normalizeCurrency(accountCurrency);
		String sourceCurrency = hasText(currency) ? currency.trim().toUpperCase(Locale.ROOT) : null;
		BigDecimal marginExchangeRate = null;
		String marginExchangeSymbol = null;
		String symbolMarginExchangeRate = null;
		if (sourceCurrency != null && !sourceCurrency.equalsIgnoreCase(settlementCurrency)) {
			SymbolsEntity symbol = symbolsService.getSymbol(sourceCurrency + settlementCurrency);
			if (symbol == null) symbol = symbolsService.getSymbol(settlementCurrency + sourceCurrency);
			Assert.notNull(symbol, I18nUtil.language("validate.not_null", "symbol"));
			// 获取汇率产品行情
			Object priceObj = bladeRedis.getHashOps().get(RedisKey.MARKET_LATEST_PRICE, symbol.getSymbol());
			Assert.notNull(priceObj, I18nUtil.language("validate.get_price_failed"));
			JSONObject priceJson = JSON.parseObject(priceObj.toString());
			JSONObject priceDataObj = priceJson.getJSONObject("priceData");
			marginExchangeRate = priceDataObj.getBigDecimal("sell");
			marginExchangeSymbol = symbol.getSymbol();
			Assert.notNull(marginExchangeRate, I18nUtil.language("validate.not_null", "exchangeRate"));
		}
		if (marginExchangeSymbol != null && marginExchangeRate != null) {
			symbolMarginExchangeRate = marginExchangeSymbol + "," + marginExchangeRate;
			exchangeRateJson.put(exchangeRateType, symbolMarginExchangeRate);
		}
		return symbolMarginExchangeRate;
	}

	/**
	 * 计算交易额
	 * @param contractSize
	 * @param sellPrice
	 * @param totalVolume
	 * @param profitCurrency
	 * @return
	 */
	@Override
	public BigDecimal tradeAmount(Integer contractSize, BigDecimal sellPrice, BigDecimal totalVolume, String profitCurrency) {
		return tradeAmount(contractSize, sellPrice, totalVolume, profitCurrency, DEFAULT_CURRENCY);
	}

	@Override
	public BigDecimal tradeAmount(Integer contractSize, BigDecimal sellPrice, BigDecimal totalVolume, String profitCurrency, String accountCurrency) {
		String settlementCurrency = normalizeCurrency(accountCurrency);
		// 名义价值 = 当前卖价 * 手数 * 合约大小
		BigDecimal totalNominal = sellPrice.multiply(totalVolume).multiply(new BigDecimal(contractSize));
		// 名义价值:totalNominal 盈利货币 转换汇率 账户结算货币（默认 USD）
		if (profitCurrency != null
			&& !profitCurrency.equalsIgnoreCase(settlementCurrency)
			&& totalNominal.compareTo(BigDecimal.ZERO) != 0) {
			totalNominal = exchangeSettlementService.exchangeSettlementUsd(profitCurrency, totalNominal, settlementCurrency, null);
		}
		return totalNominal;
	}

	/**
	 * 保存持久化交易数据
	 * @param order
	 * @param bagOrder
	 * @param tradeRecordsUpdateList
	 * @param symbolMarginExchangeRate
	 * @param account
	 * @param accountGroup
	 * @return
	 */
	@Override
	public BigDecimal saveTradeData(OrdersEntity order, BagOrderEntity bagOrder, List<TradeRecordsEntity> tradeRecordsUpdateList, String symbolMarginExchangeRate, AccountEntity account, AccountGroupEntity accountGroup) {
		// 手动获取雪花获取 ID
		Long orderId = IdWorker.getId();	// 委托单ID
		if (order.getId() == null) order.setId(orderId);
		else orderId = order.getId();

		Long bagOrderId = IdWorker.getId();	// 持仓单ID
		if (bagOrder.getId() == null) bagOrder.setId(bagOrderId);
		else bagOrderId = bagOrder.getId();

		// 1、账户变更持久化数据
		// 【计算未实现的盈利/亏损】时，账户金额加入盈亏
		BigDecimal accountMoney = account.getMoney();	// 账户盈亏
		if (accountGroup.getUsableAdvanceCharge() == UsableAdvanceCharge.PROFIT_LOSS) {
			R<BigDecimal> accountProfitR = orderListenerClient.accountProfit(bagOrder.getTradeAccountId());
			if (accountProfitR.isSuccess())
				accountMoney = accountMoney.add(accountProfitR.getData());
		}
		// 更新保证金
		// 根据订单保证金类型更新，全仓只更新交易账户全仓保证金，逐仓只更新账户逐仓保证金
		if (bagOrder.getMarginType() == MarginType.CROSS_MARGIN) {
			BigDecimal crossMargin = marginService.accountCrossMargin(bagOrder.getTradeAccountId(), tradeRecordsUpdateList, symbolMarginExchangeRate);
			if (account.getMargin().compareTo(crossMargin) < 0)
				Assert.isTrue(accountMoney.compareTo(crossMargin.add(account.getIsolatedMargin())) >= 0, I18nUtil.language("core.margin_insufficient"));
			account.setMargin(crossMargin);
		} else {
			BigDecimal isolatedMargin = marginService.accountIsolatedMargin(bagOrder.getTradeAccountId(), tradeRecordsUpdateList, symbolMarginExchangeRate);
			if (account.getIsolatedMargin().compareTo(isolatedMargin) < 0)
				Assert.isTrue(accountMoney.compareTo(account.getMargin().add(isolatedMargin)) >= 0, I18nUtil.language("core.margin_insufficient"));
			account.setIsolatedMargin(isolatedMargin);
		}

		// 定义成交记录统计信息
		TradeType tradeType = null;
		BigDecimal tradeVolume = BigDecimal.ZERO, closePrice = BigDecimal.ZERO, openPrice = BigDecimal.ZERO, tradeAmount = BigDecimal.ZERO;
		List<TradeRecordsEntity> tradeRecordsFollow = new ArrayList<>();
		// 多笔成交记录手续费、库存费、盈亏汇总保存
		BigDecimal handlingFees = BigDecimal.ZERO, interestFees = BigDecimal.ZERO, profit = BigDecimal.ZERO;
		StringBuilder handlingFeesRemark = new StringBuilder("【手续费】成交记录：");
		StringBuilder interestFeesRemark = new StringBuilder("【库存费】成交记录：");
		StringBuilder profitRemark = new StringBuilder("【盈亏】成交记录：");
		boolean chargesOpeningFee = false;
		// 2、遍历成交记录，获取成交记录盈亏、手续费、库存费等信息、生成资金变更记录持久化数据
		for (TradeRecordsEntity tradeRecords : tradeRecordsUpdateList) {
			// 补全成交记录信息
			tradeRecords.setId(IdWorker.getId());
			if (tradeRecords.getInOut() == TradeType.IN && chargeOnOpen(tradeRecords.getRemark())
				&& tradeRecords.getHandlingFees().signum() < 0) chargesOpeningFee = true;
			settlementHandlingFees(tradeRecords);
			tradeRecords.setRemark(null);
			tradeRecords.setOrderId(orderId);
			tradeRecords.setBagOrderId(bagOrderId);
			// 兼容旧配置的平仓收费；OPEN 配置在开仓成交时立即扣款。
			if (tradeRecords.getHandlingFees().compareTo(BigDecimal.ZERO) != 0) {
				handlingFees = handlingFees.add(tradeRecords.getHandlingFees());
				handlingFeesRemark.append(tradeRecords.getId()).append(" ");
			}
			// 平仓结算库存费与盈亏。
			if (tradeRecords.getInOut() == TradeType.OUT) {
				// 扣除库存费 (正数是补贴给用户金额，负数是扣除用户金额)
				if (tradeRecords.getInterestFees().compareTo(BigDecimal.ZERO) != 0) {
					interestFees = interestFees.add(tradeRecords.getInterestFees());
					interestFeesRemark.append(tradeRecords.getId()).append(" ");
				}
				// 扣除盈亏
				if (tradeRecords.getProfit().compareTo(BigDecimal.ZERO) != 0) {
					profit = profit.add(tradeRecords.getProfit());
					profitRemark.append(tradeRecords.getId()).append(" ");
				}
			}

			// 聚合数据
			tradeRecordsFollow.add(tradeRecords);
			tradeAmount = tradeAmount.add(tradeRecords.getTradeAmount());
			tradeVolume = tradeVolume.add(tradeRecords.getTradingVolume());
			if (tradeType == null) tradeType = tradeRecords.getInOut();
			else if (tradeType != tradeRecords.getInOut()) tradeType = TradeType.IN_OUT;
			// 最后一笔的成交价
			if (tradeRecords.getInOut() == TradeType.OUT) closePrice = tradeRecords.getTradePrice();
			else openPrice = tradeRecords.getStartPrice();
		}
		// Opening fees must also fit within available funds; closing-only orders remain allowed.
		if (chargesOpeningFee) {
			Assert.isTrue(accountMoney.add(handlingFees).add(profit).compareTo(account.getMargin().add(account.getIsolatedMargin())) >= 0,
				I18nUtil.language("core.margin_insufficient"));
		}
		List<MoneyRecordsEntity> moneyRecordsList = new ArrayList<>();
		// 扣除手续费
		if (handlingFees.compareTo(BigDecimal.ZERO) != 0) {
			BigDecimal oldMoney = account.getMoney();
			BigDecimal newMoney = oldMoney.add(handlingFees);
			moneyRecordsList.add(new MoneyRecordsEntity(IdWorker.getId(), account.getId(), account.getClientId(), MoneyRecordsType.HANDLING_FEES, handlingFees, newMoney, oldMoney, handlingFeesRemark.toString(), "system",String.valueOf(order.getId())));
			account.setMoney(newMoney);
		}
		// 扣除库存费 (正数是补贴给用户金额，负数是扣除用户金额)
		if (interestFees.compareTo(BigDecimal.ZERO) != 0) {
			BigDecimal oldMoney = account.getMoney();
			BigDecimal newMoney = oldMoney.add(interestFees);
			moneyRecordsList.add(new MoneyRecordsEntity(IdWorker.getId(), account.getId(),  account.getClientId(),MoneyRecordsType.INTEREST_FEES, interestFees, newMoney, oldMoney, interestFeesRemark.toString(), "system",String.valueOf(order.getId())));
			account.setMoney(newMoney);
		}
		// 扣除盈亏
		if (profit.compareTo(BigDecimal.ZERO) != 0) {
			BigDecimal oldMoney = account.getMoney();
			BigDecimal newMoney = oldMoney.add(profit);
			moneyRecordsList.add(new MoneyRecordsEntity(IdWorker.getId(), account.getId(),  account.getClientId(),MoneyRecordsType.PROFIT, profit, newMoney, oldMoney, profitRemark.toString(), "system",String.valueOf(order.getId())));
			account.setMoney(newMoney);
		}
		// 判断账户是否要进行归零操作
		if(account.getMoney().compareTo(BigDecimal.ZERO) < 0){
			// 判断账户组强平后补偿负结余是否开启
			if (accountGroup.getEnableQphbcfjy()) {
				BigDecimal oldMoney = account.getMoney();
				BigDecimal newMoney = BigDecimal.ZERO;
				moneyRecordsList.add(new MoneyRecordsEntity(IdWorker.getId(), account.getId(), account.getClientId(), MoneyRecordsType.ZERO, oldMoney.negate(), newMoney, oldMoney, "盈亏归零", "system",String.valueOf(order.getId())));
				account.setMoney(newMoney);
			}
		}

		// 3、委托单持久化数据
		String bagOrderIdStr = String.valueOf(bagOrderId);
		order.setBagOrderIds(order.getBagOrderIds() == null ? bagOrderIdStr :
			(order.getBagOrderIds().contains(bagOrderIdStr) ? order.getBagOrderIds() : order.getBagOrderIds() + "," + bagOrderId));
		order.setInOut(order.getInOut() == null ? tradeType : (order.getInOut() == tradeType ? tradeType : TradeType.IN_OUT));
		order.setTradingVolume(tradeVolume.add(order.getTradingVolume() == null ? BigDecimal.ZERO : order.getTradingVolume()));
		order.setTradeAmount(tradeAmount);
		// 委托单订单手数等于委托单成交手数时，委托单订单全部成交
		if (order.getOrderVolume().compareTo(order.getTradingVolume() == null ? BigDecimal.ZERO : order.getTradingVolume()) == 0) {
			order.setStatus(OrderStatus.FINISH);
			order.setFinishTime(new Date());
			order.setTradePrice(tradeType == TradeType.IN ? openPrice : closePrice);
		} else {
			order.setStatus(OrderStatus.ENTRUST);
			order.setTradePrice(tradeType == TradeType.IN ? openPrice : closePrice);
		}

		// 4、持仓单持久化数据
		if (bagOrder.getStatus() == BagOrderStatus.FINISH) {
			bagOrder.setClosePrice(closePrice);
			bagOrder.setFinishTime(new Date());
		} else {
			// 更新基础保证金
			if (bagOrder.getMarginType() == MarginType.CROSS_MARGIN) {
				String accountCurrency = resolveAccountCurrency(account, accountGroup);
				// 基础保证金
				BigDecimal orderBaseMargin = marginService.computeOrderBaseMargin(bagOrder.getOrderVolume(),
					bagOrder.getLeverageMultiple(), bagOrder.getConf(), bagOrder.getStartPrice(), symbolMarginExchangeRate, accountCurrency);
				bagOrder.setOrderBaseMargin(orderBaseMargin);
			}
		}

		// 统一存储并加事务
		ITradeService tradeService = SpringUtil.getBean(ITradeService.class);
		try (var timer = new SlowTradeStep("trade.saveTradeDataTr", order.getSymbol())) {
			tradeService.saveTradeDataTr(order, bagOrder, tradeRecordsUpdateList, account, moneyRecordsList);
		}

		// 7、其他操作
		tradeService.orderFinishUpdate(order, symbolMarginExchangeRate);
		tradeService.bagOrderFinishUpdate(bagOrder, symbolMarginExchangeRate);
		// 发送消息队列(跟单-成交记录信息)，受配置开关 vts.follow.enabled 控制（默认关闭）
		if (followEnabled && rabbitTemplate != null && !tradeRecordsFollow.isEmpty()) {
			try {
				rabbitTemplate.convertAndSend(RabbitMqConstant.FOLLOW_TRADE_RECORDS_QUEUE, JSON.toJSONString(tradeRecordsFollow));
			} catch (Exception e) {
				log.error("发送跟单成交记录队列失败 orderId={}", order.getId(), e);
			}
		}

		return tradeVolume;
	}

	/**
	 * 保存持久化交易数据 【事务】
	 * @param order
	 * @param bagOrder
	 * @param tradeRecordsUpdateList
	 * @param account
	 * @param moneyRecordsList
	 */
	@Override
	@Transactional
	public void saveTradeDataTr(OrdersEntity order, BagOrderEntity bagOrder, List<TradeRecordsEntity> tradeRecordsUpdateList, AccountEntity account, List<MoneyRecordsEntity> moneyRecordsList) {
		// 更新账户
		boolean accountSave = accountService.updateById(account);
		// 批量新增账户变更记录
		boolean moneyRecordSave = true;
		if (moneyRecordsList.size() > 0) moneyRecordsService.saveBatch(moneyRecordsList);
		// 批量新增成交记录
		boolean tradeRecordSave = tradeRecordsService.saveBatch(tradeRecordsUpdateList);
		// 保存委托订单
		IOrdersService ordersService = SpringUtil.getBean(IOrdersService.class);
		boolean orderSave = ordersService.saveOrUpdate(order);
		// 保存持仓订单
		bagOrder.setUserId(account.getClientId());
		boolean bagOrderSave = bagOrderService.saveOrUpdate(bagOrder);
		Assert.isTrue(accountSave && moneyRecordSave && tradeRecordSave && orderSave && bagOrderSave, I18nUtil.language("return.save_fail"));

		AccountGroupEntity group = hedgeGroupService.getAccountGroup(account.getAccountGroupId());
		if (Boolean.FALSE.equals(group.getIsSimulate())) {
			SymbolsEntity symbol = symbolsService.getSymbol(order.getSymbol());
			BookType book = symbol != null && symbol.getBookType() != null ? symbol.getBookType() : group.getBookType();
			String source = symbol != null && symbol.getHedgeSourceCode() != null ? symbol.getHedgeSourceCode() : group.getHedgeSourceCode();
			Integer contractSize = JSON.parseObject(order.getConf(), SymbolConfEntity.class).getContractSize();
			for (TradeRecordsEntity fill : tradeRecordsUpdateList) {
				hedgeLedger.record(fill, book, source, contractSize);
			}
		}

		// 6、更新 redis 缓存
		// websocket 清除缓存, 交易账号同步
		cacheService.updateAccount(account);
		// 持仓订单完成，移除redis，没有完成则更新
		if (bagOrder.getStatus() == BagOrderStatus.BAG) redisService.updateBagOrder(bagOrder);
		else redisService.deleteBagOrder(bagOrder);
		// 限价订单未全部成交，更新reids，重新监控
		if (order.getStatus() == OrderStatus.ENTRUST && order.getType() != OrderType.MARKET_ORDER) {
			redisService.addLimitOrder(order, account.getAccountGroupId());
		}
	}

	/**
	 * 委托订单完成后，异步更新委托订单信息
	 * @param order
	 * @param symbolMarginExchangeRate
	 */
	@Async
	@Override
	public void orderFinishUpdate(OrdersEntity order, String symbolMarginExchangeRate) {
		if (order.getStatus() != OrderStatus.ENTRUST) {
			// 更新统计委托单 统计成交均价、手续费、盈亏
			TradeRecordCountVO tradeRecordCountVO = tradeRecordsService.tradeRecordCount(order.getId(), null, null);
			if(tradeRecordCountVO != null) {
				order.setProfit(tradeRecordCountVO.getProfit());
				order.setHandlingFees(tradeRecordCountVO.getHandlingFees());
				if (order.getInOut() == TradeType.IN) order.setTradePrice(tradeRecordCountVO.getStartPrice());
				else if (order.getInOut() == TradeType.OUT) order.setTradePrice(tradeRecordCountVO.getTradePrice());
				else if (order.getInOut() == TradeType.IN_OUT)
					order.setTradePrice(tradeRecordCountVO.getTradePrice().add(tradeRecordCountVO.getStartPrice())
						.divide(new BigDecimal(2), 8, BigDecimal.ROUND_DOWN));
				String accountCurrency = resolveAccountCurrency(order.getTradeAccountId(), null);
				order.setOrderMargin(marginService.computeOrderBaseMargin(order.getOrderVolume(),
					order.getLeverageMultiple(), order.getConf(), order.getTradePrice(), symbolMarginExchangeRate, accountCurrency));
			}
			String orderConf = order.getConf();
			order.setConf("");
			ordersMapper.updateById(order);

			// 发送消息队列(跟单-创建订单信息)：保留品种配置用于跟单手数校验，并包含止盈止损平仓单以完成平仓同步和分润结算
			if (order.getInOut() == TradeType.OUT
				|| (order.getType() != OrderType.STOP_LOSS_ORDER && order.getType() != OrderType.TAKE_PROFIT_ORDER)) {
				order.setConf(orderConf);
				rabbitTemplate.convertAndSend(RabbitMqConstant.FOLLOW_CREATE_ORDER_QUEUE, JSON.toJSONString(order));
			}
		}
	}

	/**
	 * 持仓订单完成后，异步更新持仓订单信息
	 * @param bagOrder
	 * @param symbolMarginExchangeRate
	 */
	@Async
	@Override
	public void bagOrderFinishUpdate(BagOrderEntity bagOrder, String symbolMarginExchangeRate) {
		if (bagOrder.getStatus() == BagOrderStatus.FINISH) {
			// 持仓单完成统计更新持仓单，统计持仓单out成交记录的交易手数、盈亏、手续费、库存费、订单保证金
			TradeRecordCountVO tradeRecordCountVO = tradeRecordsService.tradeRecordCount(null, bagOrder.getId(), TradeType.OUT);
			if (tradeRecordCountVO != null) {
				bagOrder.setOrderVolume(tradeRecordCountVO.getTradingVolume());
				bagOrder.setProfit(tradeRecordCountVO.getProfit());
				bagOrder.setInterestFees(tradeRecordCountVO.getInterestFees());
				TradeRecordCountVO allFees = tradeRecordsService.tradeRecordCount(null, bagOrder.getId(), null);
				bagOrder.setHandlingFees(allFees.getHandlingFees());
				bagOrder.setClosePrice(tradeRecordCountVO.getTradePrice());
				String accountCurrency = resolveAccountCurrency(bagOrder.getTradeAccountId(), bagOrder.getAccountGroupId());
				bagOrder.setOrderBaseMargin(marginService.computeOrderBaseMargin(bagOrder.getOrderVolume(),
					bagOrder.getLeverageMultiple(), bagOrder.getConf(), bagOrder.getStartPrice(), symbolMarginExchangeRate, accountCurrency));
			}
			bagOrder.setConf("");
			bagOrderService.updateById(bagOrder);
		}
	}

	/**
	 * 订单变更websocket同步
	 * @param accountId
	 * @param wsOrderSyncType
	 */
	@Async
	@Override
	public void orderWsSync(Long accountId, WsOrderSyncType wsOrderSyncType) {
		WsOrderSyncVO wsOrderSync = new WsOrderSyncVO();
		wsOrderSync.setAccountId(accountId);
		wsOrderSync.setType(wsOrderSyncType);
		// 查询信息
		orderInfo(accountId, wsOrderSync);
		// 发送同步MQTT
		wsInfoSyncService.sendSyncMQTT(wsOrderSync);
	}

	/**
	 * 成交记录websocket同步
	 * @param accountId
	 * @param tradeRecordsList
	 */
	@Async
	@Override
	public void tradeWsSync(Long accountId, List<TradeRecordsEntity> tradeRecordsList) {
		WsTradingSyncVO wsTradingSyncVO = new WsTradingSyncVO();
		wsTradingSyncVO.setAccountId(accountId);
		wsTradingSyncVO.setType(WsOrderSyncType.TRADING);
		wsTradingSyncVO.setTradeRecordsList(tradeRecordsList);
		// 发送同步MQTT
		wsInfoSyncService.sendSyncMQTT(wsTradingSyncVO);
	}

	/**
	 * 交易延迟 (委托单存库延迟、市价单获取价格延迟)
	 * @param userId
	 */
	@Override
	public void tradeDelay(Long userId) {
		// 判断是否加入延迟用户组
		Boolean member = bladeRedis.getSetOps().isMember(RedisKey.TRADE_DELAY_USER, userId);
		if (member) {
			R<String> paramValueR = sysClient.getParamValue("trade.delay-time");
			Long delayTime = (paramValueR.isSuccess() && paramValueR.getData() != null) ? Long.valueOf(paramValueR.getData()) : 1000L;
			try {
				Thread.sleep(delayTime);
			} catch (InterruptedException e) {
				log.error("异常 Exception: ", e);
			}
		}
	}

	/**
	 * 账户信息、持仓中的订单、委托中的限价单【除止盈止损单】
	 * @param accountId
	 * @param wsOrderSyncVO
	 */
	private void orderInfo(Long accountId, WsOrderSyncVO wsOrderSyncVO) {
		Query query = new Query().setCurrent(1).setSize(100);
		if (wsOrderSyncVO.getType() == WsOrderSyncType.LIMIT_ORDER) {
			// 查询限价单信息
			OrdersSearchVO ordersSearch = new OrdersSearchVO();
			ordersSearch.setAccountId(String.valueOf(accountId));
			ordersSearch.setStatus(OrderStatus.ENTRUST.getCode());
			String[] typeArray = new String[]{OrderType.LIMIT_BUY_ORDER.getCode(), OrderType.LIMIT_SELL_ORDER.getCode(),
				OrderType.STOP_LOSS_LIMIT_BUY_ORDER.getCode(), OrderType.STOP_LOSS_LIMIT_SELL_ORDER.getCode(),
				OrderType.STOP_LOSS_MARKET_BUY_ORDER.getCode(), OrderType.STOP_LOSS_MARKET_SELL_ORDER.getCode()};
			ordersSearch.setType(String.join(",", typeArray));
			List<OrdersPageVO> ordersPageVOS = ordersMapper.selectOrdersPage(Condition.getPage(query), ordersSearch, null, null);
			wsOrderSyncVO.setLimiteOrderList(ordersPageVOS);
		} else if (wsOrderSyncVO.getType() == WsOrderSyncType.MARKET_ORDER) {
			// 查询持仓订单信息
			BagOrderSearchVO bagOrderSearch = new BagOrderSearchVO();
			bagOrderSearch.setAccountId(String.valueOf(accountId));
			bagOrderSearch.setStatus(BagOrderStatus.BAG);
			IPage<BagOrderPageVO> snapshotPage = new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(1, 100, false);
			IPage<BagOrderPageVO> bagOrderPages = bagOrderService.selectBagOrderPage(snapshotPage, bagOrderSearch);
			wsOrderSyncVO.setBagOrderList(bagOrderPages.getRecords());
		}
	}

	private String resolveAccountCurrency(AccountEntity account, AccountGroupEntity accountGroup) {
		if (account != null && hasText(account.getCurrencyUnit())) {
			return normalizeCurrency(account.getCurrencyUnit());
		}
		if (accountGroup != null && hasText(accountGroup.getCurrencyUnit())) {
			return normalizeCurrency(accountGroup.getCurrencyUnit());
		}
		if (account != null && account.getAccountGroupId() != null) {
			return resolveAccountGroupCurrency(account.getAccountGroupId());
		}
		return DEFAULT_CURRENCY;
	}

	private String resolveAccountCurrency(AccountEntity account, Long accountGroupId) {
		if (account != null && hasText(account.getCurrencyUnit())) {
			return normalizeCurrency(account.getCurrencyUnit());
		}
		Long resolvedGroupId = accountGroupId != null ? accountGroupId : (account != null ? account.getAccountGroupId() : null);
		return resolveAccountGroupCurrency(resolvedGroupId);
	}

	private String resolveAccountCurrency(Long accountId, Long accountGroupId) {
		AccountEntity account = (accountId != null && accountService != null) ? accountService.getAccount(accountId) : null;
		return resolveAccountCurrency(account, accountGroupId);
	}

	private String resolveAccountGroupCurrency(Long accountGroupId) {
		if (accountGroupId != null && hedgeGroupService != null) {
			AccountGroupEntity accountGroup = hedgeGroupService.getAccountGroup(accountGroupId);
			if (accountGroup != null && hasText(accountGroup.getCurrencyUnit())) {
				return normalizeCurrency(accountGroup.getCurrencyUnit());
			}
		}
		return DEFAULT_CURRENCY;
	}

	private static String normalizeCurrency(String currency) {
		if (!hasText(currency)) {
			return DEFAULT_CURRENCY;
		}
		return currency.trim().toUpperCase(Locale.ROOT);
	}

	private static boolean hasText(String value) {
		return value != null && !value.trim().isEmpty();
	}

}
