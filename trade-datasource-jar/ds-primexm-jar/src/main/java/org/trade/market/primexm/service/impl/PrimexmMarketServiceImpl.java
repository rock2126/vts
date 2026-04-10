package org.trade.market.primexm.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.trade.market.conf.StaticCacheInfo;
import org.trade.market.entity.DatasourceEntity;
import org.trade.market.enums.MarketDsEnum;
import org.trade.market.enums.UsableStatus;
import org.trade.market.primexm.conf.PrimexmConnectInfo;
import org.trade.market.primexm.conf.PrimexmConnectStart;
import org.trade.market.primexm.conf.SessionSettings;
import org.trade.market.primexm.cron.PrimexmReconnectCron;
import org.trade.market.primexm.market.Stream;
import org.trade.market.service.IDsMarketService;
import org.trade.market.service.IMarketService;
import org.trade.market.vo.HedgeCancelVO;
import org.trade.market.vo.HedgeOrderVO;

import java.util.*;

/**
 * PrimeXM 行情
 */
@Slf4j
@Service("PrimexmMarketServiceImpl")
public class PrimexmMarketServiceImpl implements IDsMarketService {

	@Autowired
	private IMarketService marketService;

	/**
	 * 启动连接
	 * @param datasource
	 */
	@Override
	public void startConnect(String datasource) {
		PrimexmConnectInfo primexmConnectInfo = getDatasourceConf(datasource);

		List<PrimexmConnectInfo> listDs = new ArrayList<>();
		if (primexmConnectInfo == null) {
			Enumeration<String> dsKeys = StaticCacheInfo.dsConfMap.keys();
			while (dsKeys.hasMoreElements()) {
				String dsCode = dsKeys.nextElement();
				PrimexmConnectInfo connect = getDatasourceConf(dsCode);
				if (connect != null) listDs.add(connect);
			}
		} else {
			listDs.add(primexmConnectInfo);
		}

		for (PrimexmConnectInfo connect : listDs) {
			// 记录连接时间
			marketService.saveLastConnectTime(connect.getId());

			SessionSettings streamSession = new SessionSettings(
				connect.getDatasource(),
				connect.getHost(),
				connect.getPort(),
				connect.getUsername(),
				connect.getPassword(),
				connect.getSenderCompId(),
				connect.getTargetCompId(),
				connect.getResetOnLogon(),
				connect.getSsl());
			Stream primexmStream = new Stream(streamSession);
			log.info("---------------------------------------------- 启动 {} PrimeXM 连接 ----------------------------------------------", connect.getDatasource());
			Boolean isConnect = primexmStream.connect();// 创建连接
			PrimexmConnectStart.marketMap.put(connect.getDatasource(), primexmStream);
			PrimexmConnectStart.infoMap.put(connect.getDatasource(), connect);
			if (isConnect && isConnect(connect.getDatasource())) {
				log.info("---------------------------------------------- 订阅 {} PrimeXM 品种价格 ----------------------------------------------", connect.getDatasource());
				subAllSymbol(connect.getDatasource());		// 订阅品种价格
			}
		}
	}
	/**
	 * 行情数据源配置
	 * @param dsCode
	 * @return
	 */
	private PrimexmConnectInfo getDatasourceConf(String dsCode) {
		PrimexmConnectInfo connect = null;
		if (dsCode != null) {
			do {
				if (StaticCacheInfo.dsConfMap != null) {
					DatasourceEntity datasourceEntity = StaticCacheInfo.dsConfMap.get(dsCode);
					if (datasourceEntity.getDsType() == MarketDsEnum.PRIMEXM && datasourceEntity.getStatus() == UsableStatus.ENABLE) {
						String confInfo = datasourceEntity.getConfInfo();
						if (JSON.isValidObject(confInfo)) {
							JSONObject jsonConf = JSON.parseObject(confInfo);

							connect = new PrimexmConnectInfo();
							connect.setId(datasourceEntity.getId());
							connect.setDatasource(datasourceEntity.getCode());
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
			} while (StaticCacheInfo.dsConfMap == null);
		}
		return connect;
	}

	/**
	 * 重新启动连接
	 * @param datasource
	 */
	@Override
	public void reConnect(String datasource) {
		// 记录连接时间
		PrimexmConnectInfo connectInfo = PrimexmConnectStart.infoMap.get(datasource);
		if (connectInfo != null) marketService.saveLastConnectTime(connectInfo.getId());

		PrimexmConnectStart.marketMap.get(datasource).disconnect();		// 断开连接
		Boolean isConnect = PrimexmConnectStart.marketMap.get(datasource).connect();// 重新连接 PrimeXM
		if (isConnect) subAllSymbol(datasource);	// 订阅行情
	}

	/**
	 * 关闭连接
	 * @param datasource
	 */
	@Override
	public void closeConnect(String datasource) {
		log.info("---------------------------------------------- 关闭 {} PrimeXM 连接 ----------------------------------------------", datasource);
		if (PrimexmConnectStart.marketMap.get(datasource) != null) PrimexmConnectStart.marketMap.get(datasource).disconnect();		// 断开连接
		// 删除连接信息
		PrimexmConnectStart.marketMap.remove(datasource);
		PrimexmConnectStart.infoMap.remove(datasource);
		PrimexmReconnectCron.syncTimeMap.remove(datasource);
	}

	/**
	 * 是否连接成功
	 * @param datasource
	 */
	@Override
	public Boolean isConnect(String datasource) {
		Stream stream = PrimexmConnectStart.marketMap.get(datasource);
		if (stream != null) return stream.session.isLoggedOn();

		return false;
	}

	/**
	 * 订阅交易品种
	 * @param datasource
	 * @param symbol
	 */
	@Override
	public void subSymbol(String datasource, String symbol) {
		try {
			Stream stream = PrimexmConnectStart.marketMap.get(datasource);
			if (stream != null) {
				stream.initiator.subscribe(symbol);
			}
		} catch (Exception e) {
			log.error("{} 订阅交易品种异常 Exception: {}", datasource + "-" + symbol, e.getMessage());
		}
	}

	/**
	 * 订阅全部交易品种
	 * @param datasource
	 */
	@Override
	public void subAllSymbol(String datasource) {
		subAll(datasource, true);
	}

	/**
	 * 取消订阅品种
	 * @param datasource
	 * @param symbol
	 */
	@Override
	public void unsubSymbol(String datasource, String symbol) {
		try {
			Stream stream = PrimexmConnectStart.marketMap.get(datasource);
			if (stream != null) {
				stream.initiator.unsubscribe(symbol);
			}
		} catch (Exception e) {
			log.error("{} 交易品种重新订阅异常 Exception: {}", datasource + "-" + symbol, e.getMessage());
		}
	}

	/**
	 * 取消订阅全部品种
	 * @param datasource
	 */
	@Override
	public void unsubAllSymbol(String datasource) {
		subAll(datasource, false);
	}

	/**
	 * 订阅全部品种
	 * @param datasource
	 * @param isSubscribe
	 */
	private void subAll(String datasource, Boolean isSubscribe) {
		try {
			Stream stream = PrimexmConnectStart.marketMap.get(datasource);
			if (stream != null) {
				StringBuilder subscribeStr = new StringBuilder();
				Set<String> subSymbol = new HashSet<>();
				// 循环遍历所有品种
				Enumeration<String> subKeys = StaticCacheInfo.subscribeSymbolMap.keys();
				while (subKeys.hasMoreElements()) {
					String subKey = subKeys.nextElement();
					try {
						String[] split = subKey.split("-");
						if (split.length == 2 && split[0].equals(datasource)) {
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
				log.info("{} 订阅交易品种：{}", datasource, subscribeStr.toString());
			}
		} catch (Exception e) {
			log.error("{} 订阅全部交易品种异常 Exception: {}", datasource, e.getMessage());
		}
	}

	/**
	 * A-Book 飞单：向 PrimexM 发送对冲订单
	 */
	@Override
	public String placeOrder(HedgeOrderVO vo) {
			String datasource = vo.getDatasource();
			Stream stream = PrimexmConnectStart.marketMap.get(datasource);
			if (stream == null || !isConnect(datasource)) {
					log.error("PrimexM [{}] placeOrder failed — not connected", datasource);
					return null;
			}
			log.info("PrimexM [{}] placeOrder: orderId={} symbol={} side={} qty={} price={}",
					datasource, vo.getOrderId(), vo.getSymbol(), vo.getBuySell(), vo.getQty(), vo.getPrice());
			return stream.initiator.sendOrder(vo);
	}

	/**
	 * A-Book 撤单：向 PrimexM 发送撤单请求
	 */
	@Override
	public boolean cancelOrder(HedgeCancelVO vo) {
			String datasource = vo.getDatasource();
			Stream stream = PrimexmConnectStart.marketMap.get(datasource);
			if (stream == null || !isConnect(datasource)) {
					log.error("PrimexM [{}] cancelOrder failed — not connected", datasource);
					return false;
			}
			return stream.initiator.cancelOrder(vo.getOrderId(), vo.getClOrdId());
	}
}
