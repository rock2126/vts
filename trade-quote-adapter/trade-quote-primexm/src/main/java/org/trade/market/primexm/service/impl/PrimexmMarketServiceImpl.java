package org.trade.market.primexm.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.trade.market.conf.StaticCacheInfo;
import org.trade.market.entity.QuoteSourceEntity;
import org.trade.market.enums.QuoteSourceType;
import org.trade.market.enums.UsableStatus;
import org.trade.market.primexm.conf.PrimexmConnectInfo;
import org.trade.market.primexm.conf.PrimexmConnectStart;
import org.trade.market.primexm.conf.SessionSettings;
import org.trade.market.primexm.cron.PrimexmReconnectCron;
import org.trade.market.primexm.market.Stream;
import org.trade.market.service.IQuoteSourceMarketService;
import org.trade.market.service.IMarketService;
import org.trade.market.vo.HedgeCancelVO;
import org.trade.market.vo.HedgeOrderVO;

import java.util.*;

/**
 * PrimeXM 行情
 */
@Slf4j
@Service("PrimexmMarketServiceImpl")
public class PrimexmMarketServiceImpl implements IQuoteSourceMarketService {

	@Autowired
	private IMarketService marketService;

	/**
	 * 启动连接
	 * @param quoteSource
	 */
	@Override
	public void startConnect(String quoteSource) {
		PrimexmConnectInfo primexmConnectInfo = getQuoteSourceCodeConf(quoteSource);

		List<PrimexmConnectInfo> listDs = new ArrayList<>();
		if (primexmConnectInfo == null) {
			Enumeration<String> quoteSourceKeys = StaticCacheInfo.quoteSourceConfigMap.keys();
			while (quoteSourceKeys.hasMoreElements()) {
				String quoteSourceCode = quoteSourceKeys.nextElement();
				PrimexmConnectInfo connect = getQuoteSourceCodeConf(quoteSourceCode);
				if (connect != null) listDs.add(connect);
			}
		} else {
			listDs.add(primexmConnectInfo);
		}

		for (PrimexmConnectInfo connect : listDs) {
			// 记录连接时间
			marketService.saveLastConnectTime(connect.getId());

			SessionSettings streamSession = new SessionSettings(
				connect.getQuoteSourceCode(),
				connect.getHost(),
				connect.getPort(),
				connect.getUsername(),
				connect.getPassword(),
				connect.getSenderCompId(),
				connect.getTargetCompId(),
				connect.getResetOnLogon(),
				connect.getSsl());
			Stream primexmStream = new Stream(streamSession);
			log.info("---------------------------------------------- 启动 {} PrimeXM 连接 ----------------------------------------------", connect.getQuoteSourceCode());
			Boolean isConnect = primexmStream.connect();// 创建连接
			PrimexmConnectStart.marketMap.put(connect.getQuoteSourceCode(), primexmStream);
			PrimexmConnectStart.infoMap.put(connect.getQuoteSourceCode(), connect);
			if (isConnect && isConnect(connect.getQuoteSourceCode())) {
				log.info("---------------------------------------------- 订阅 {} PrimeXM 品种价格 ----------------------------------------------", connect.getQuoteSourceCode());
				subAllSymbol(connect.getQuoteSourceCode());		// 订阅品种价格
			}
		}
	}
	/**
	 * 行情行情源配置
	 * @param quoteSourceCode
	 * @return
	 */
	private PrimexmConnectInfo getQuoteSourceCodeConf(String quoteSourceCode) {
		PrimexmConnectInfo connect = null;
		if (quoteSourceCode != null) {
			do {
				if (StaticCacheInfo.quoteSourceConfigMap != null) {
					QuoteSourceEntity quoteSourceEntity = StaticCacheInfo.quoteSourceConfigMap.get(quoteSourceCode);
					if (quoteSourceEntity.getQuoteSourceType() == QuoteSourceType.PRIMEXM && quoteSourceEntity.getStatus() == UsableStatus.ENABLE) {
						String confInfo = quoteSourceEntity.getConfInfo();
						if (JSON.isValidObject(confInfo)) {
							JSONObject jsonConf = JSON.parseObject(confInfo);

							connect = new PrimexmConnectInfo();
							connect.setId(quoteSourceEntity.getId());
							connect.setQuoteSourceCode(quoteSourceEntity.getCode());
							connect.setHost(jsonConf.getString("host"));
							connect.setPort(jsonConf.getInteger("port"));
							connect.setUsername(jsonConf.getString("username"));
							connect.setPassword(jsonConf.getString("password"));
							connect.setSenderCompId(jsonConf.getString("senderCompId"));
							connect.setTargetCompId(jsonConf.getString("targetCompId"));
							connect.setResetOnLogon("Y");
							connect.setSsl("N");
						}
					}
				}
				try { Thread.sleep(1000); } catch (InterruptedException e) { }
			} while (StaticCacheInfo.quoteSourceConfigMap == null);
		}
		return connect;
	}

	/**
	 * 重新启动连接
	 * @param quoteSource
	 */
	@Override
	public void reConnect(String quoteSource) {
		// 记录连接时间
		PrimexmConnectInfo connectInfo = PrimexmConnectStart.infoMap.get(quoteSource);
		if (connectInfo != null) marketService.saveLastConnectTime(connectInfo.getId());

		PrimexmConnectStart.marketMap.get(quoteSource).disconnect();		// 断开连接
		Boolean isConnect = PrimexmConnectStart.marketMap.get(quoteSource).connect();// 重新连接 PrimeXM
		if (isConnect) subAllSymbol(quoteSource);	// 订阅行情
	}

	/**
	 * 关闭连接
	 * @param quoteSource
	 */
	@Override
	public void closeConnect(String quoteSource) {
		log.info("---------------------------------------------- 关闭 {} PrimeXM 连接 ----------------------------------------------", quoteSource);
		if (PrimexmConnectStart.marketMap.get(quoteSource) != null) PrimexmConnectStart.marketMap.get(quoteSource).disconnect();		// 断开连接
		// 删除连接信息
		PrimexmConnectStart.marketMap.remove(quoteSource);
		PrimexmConnectStart.infoMap.remove(quoteSource);
		PrimexmReconnectCron.syncTimeMap.remove(quoteSource);
	}

	/**
	 * 是否连接成功
	 * @param quoteSource
	 */
	@Override
	public Boolean isConnect(String quoteSource) {
		Stream stream = PrimexmConnectStart.marketMap.get(quoteSource);
		if (stream != null) return stream.session.isLoggedOn();

		return false;
	}

	/**
	 * 订阅交易品种
	 * @param quoteSource
	 * @param symbol
	 */
	@Override
	public void subSymbol(String quoteSource, String symbol) {
		try {
			Stream stream = PrimexmConnectStart.marketMap.get(quoteSource);
			if (stream != null) {
				stream.initiator.subscribe(symbol);
			}
		} catch (Exception e) {
			log.error("{} 订阅交易品种异常 Exception: {}", quoteSource + "-" + symbol, e.getMessage());
		}
	}

	/**
	 * 订阅全部交易品种
	 * @param quoteSource
	 */
	@Override
	public void subAllSymbol(String quoteSource) {
		subAll(quoteSource, true);
	}

	/**
	 * 取消订阅品种
	 * @param quoteSource
	 * @param symbol
	 */
	@Override
	public void unsubSymbol(String quoteSource, String symbol) {
		try {
			Stream stream = PrimexmConnectStart.marketMap.get(quoteSource);
			if (stream != null) {
				stream.initiator.unsubscribe(symbol);
			}
		} catch (Exception e) {
			log.error("{} 交易品种重新订阅异常 Exception: {}", quoteSource + "-" + symbol, e.getMessage());
		}
	}

	/**
	 * 取消订阅全部品种
	 * @param quoteSource
	 */
	@Override
	public void unsubAllSymbol(String quoteSource) {
		subAll(quoteSource, false);
	}

	/**
	 * 订阅全部品种
	 * @param quoteSource
	 * @param isSubscribe
	 */
	private void subAll(String quoteSource, Boolean isSubscribe) {
		try {
			Stream stream = PrimexmConnectStart.marketMap.get(quoteSource);
			if (stream != null) {
				StringBuilder subscribeStr = new StringBuilder();
				Set<String> subSymbol = new HashSet<>();
				// 循环遍历所有品种
				Enumeration<String> subKeys = StaticCacheInfo.subscribeSymbolMap.keys();
				while (subKeys.hasMoreElements()) {
					String subKey = subKeys.nextElement();
					try {
						String[] split = subKey.split("-");
						if (split.length == 2 && split[0].equals(quoteSource)) {
							String symbol = split[1];
							if (isSubscribe) stream.initiator.subscribe(symbol);	// 订阅交易品种
							else stream.initiator.unsubscribe(symbol);	// 取消订阅交易品种
							subscribeStr.append(symbol).append(", ");
						}
						// TODO 错误的产品订阅失败，无提示返回
					} catch (Exception e) {
						log.error("{} 订阅交易品种异常 Exception: {}", subKey, e.getMessage());
					}
				}
				stream.initiator.subscribe("ABC");
				log.info("{} 订阅交易品种：{}", quoteSource, subscribeStr.toString());
			}
		} catch (Exception e) {
			log.error("{} 订阅全部交易品种异常 Exception: {}", quoteSource, e.getMessage());
		}
	}

	/**
	 * A-Book 飞单：向 PrimexM 发送对冲订单
	 */
	@Override
	public String placeOrder(HedgeOrderVO vo) {
			String quoteSource = vo.getQuoteSourceCode();
			Stream stream = PrimexmConnectStart.marketMap.get(quoteSource);
			if (stream == null || !isConnect(quoteSource)) {
					log.error("PrimexM [{}] placeOrder failed — not connected", quoteSource);
					return null;
			}
			log.info("PrimexM [{}] placeOrder: orderId={} symbol={} side={} qty={} price={}",
					quoteSource, vo.getOrderId(), vo.getSymbol(), vo.getBuySell(), vo.getQty(), vo.getPrice());
			return stream.initiator.sendOrder(vo);
	}

	/**
	 * A-Book 撤单：向 PrimexM 发送撤单请求
	 */
	@Override
	public boolean cancelOrder(HedgeCancelVO vo) {
			String quoteSource = vo.getQuoteSourceCode();
			Stream stream = PrimexmConnectStart.marketMap.get(quoteSource);
			if (stream == null || !isConnect(quoteSource)) {
					log.error("PrimexM [{}] cancelOrder failed — not connected", quoteSource);
					return false;
			}
			return stream.initiator.cancelOrder(vo.getOrderId(), vo.getClOrdId());
	}
}
