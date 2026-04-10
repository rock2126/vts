package org.trade.market.onezero.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.trade.market.conf.StaticCacheInfo;
import org.trade.market.entity.DatasourceEntity;
import org.trade.market.enums.MarketDsEnum;
import org.trade.market.enums.UsableStatus;
import org.trade.market.onezero.conf.OnezeroConnectInfo;
import org.trade.market.onezero.conf.OnezeroConnectStart;
import org.trade.market.onezero.conf.SessionSettings;
import org.trade.market.onezero.cron.OnezeroReconnectCron;
import org.trade.market.onezero.market.Stream;
import org.trade.market.service.IDsMarketService;
import org.trade.market.service.IMarketService;
import org.trade.market.vo.HedgeCancelVO;
import org.trade.market.vo.HedgeOrderVO;

import java.util.*;

/**
 * OneZero 行情
 */
@Slf4j
@Service("OnezeroMarketServiceImpl")
public class OnezeroMarketServiceImpl implements IDsMarketService {

	@Autowired
	private IMarketService marketService;

	/**
	 * 启动连接
	 * @param datasource
	 */
	@Override
	public void startConnect(String datasource) {
		OnezeroConnectInfo onezeroConnectInfo = getDatasourceConf(datasource);

		List<OnezeroConnectInfo> listDs = new ArrayList<>();
		if (onezeroConnectInfo == null) {
			Enumeration<String> dsKeys = StaticCacheInfo.dsConfMap.keys();
			while (dsKeys.hasMoreElements()) {
				String dsCode = dsKeys.nextElement();
				OnezeroConnectInfo connect = getDatasourceConf(dsCode);
				if (connect != null) listDs.add(connect);
			}
		} else {
			listDs.add(onezeroConnectInfo);
		}

		for (OnezeroConnectInfo connect : listDs) {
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
			Stream onezeroStream = new Stream(streamSession);
			log.info("---------------------------------------------- 启动 {} OneZero 连接 ----------------------------------------------", connect.getDatasource());
			Boolean isConnect = onezeroStream.connect();
			OnezeroConnectStart.marketMap.put(connect.getDatasource(), onezeroStream);
			OnezeroConnectStart.infoMap.put(connect.getDatasource(), connect);
			if (isConnect && isConnect(connect.getDatasource())) {
				log.info("---------------------------------------------- 订阅 {} OneZero 品种价格 ----------------------------------------------", connect.getDatasource());
				subAllSymbol(connect.getDatasource());
			}
		}
	}

	/**
	 * 行情数据源配置
	 * @param dsCode
	 * @return
	 */
	private OnezeroConnectInfo getDatasourceConf(String dsCode) {
		OnezeroConnectInfo connect = null;
		if (dsCode != null) {
			do {
				if (StaticCacheInfo.dsConfMap != null) {
					DatasourceEntity datasourceEntity = StaticCacheInfo.dsConfMap.get(dsCode);
					if (datasourceEntity != null && datasourceEntity.getDsType() == MarketDsEnum.ONEZERO && datasourceEntity.getStatus() == UsableStatus.ENABLE) {
						String confInfo = datasourceEntity.getConfInfo();
						if (JSON.isValidObject(confInfo)) {
							JSONObject jsonConf = JSON.parseObject(confInfo);

							connect = new OnezeroConnectInfo();
							connect.setId(datasourceEntity.getId());
							connect.setDatasource(datasourceEntity.getCode());
							connect.setHost(jsonConf.getString("host"));
							connect.setPort(jsonConf.getInteger("port"));
							connect.setUsername(jsonConf.getString("username"));
							connect.setPassword(jsonConf.getString("password"));
							connect.setSenderCompId(jsonConf.getString("senderCompId"));
							connect.setTargetCompId(jsonConf.getString("targetCompId"));
							connect.setResetOnLogon("Y");
							connect.setSsl("Y");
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
		OnezeroConnectInfo connectInfo = OnezeroConnectStart.infoMap.get(datasource);
		if (connectInfo != null) marketService.saveLastConnectTime(connectInfo.getId());

		OnezeroConnectStart.marketMap.get(datasource).disconnect();
		Boolean isConnect = OnezeroConnectStart.marketMap.get(datasource).connect();
		if (isConnect) subAllSymbol(datasource);
	}

	/**
	 * 关闭连接
	 * @param datasource
	 */
	@Override
	public void closeConnect(String datasource) {
		log.info("---------------------------------------------- 关闭 {} OneZero 连接 ----------------------------------------------", datasource);
		if (OnezeroConnectStart.marketMap.get(datasource) != null) OnezeroConnectStart.marketMap.get(datasource).disconnect();
		OnezeroConnectStart.marketMap.remove(datasource);
		OnezeroConnectStart.infoMap.remove(datasource);
		OnezeroReconnectCron.syncTimeMap.remove(datasource);
	}

	/**
	 * 是否连接成功
	 * @param datasource
	 */
	@Override
	public Boolean isConnect(String datasource) {
		Stream stream = OnezeroConnectStart.marketMap.get(datasource);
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
			Stream stream = OnezeroConnectStart.marketMap.get(datasource);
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
			Stream stream = OnezeroConnectStart.marketMap.get(datasource);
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
	 * 订阅/取消订阅全部品种
	 * @param datasource
	 * @param isSubscribe
	 */
	private void subAll(String datasource, Boolean isSubscribe) {
		try {
			Stream stream = OnezeroConnectStart.marketMap.get(datasource);
			if (stream != null) {
				StringBuilder subscribeStr = new StringBuilder();
				Enumeration<String> subKeys = StaticCacheInfo.subscribeSymbolMap.keys();
				while (subKeys.hasMoreElements()) {
					String subKey = subKeys.nextElement();
					try {
						String[] split = subKey.split("-");
						if (split.length == 2 && split[0].equals(datasource)) {
							String symbol = split[1];
							if (isSubscribe) stream.initiator.subscribe(symbol);
							else stream.initiator.unsubscribe(symbol);
							subscribeStr.append(symbol).append(", ");
						}
					} catch (Exception e) {
						log.error("{} 订阅交易品种异常 Exception: {}", subKey, e.getMessage());
					}
				}
				log.info("{} 订阅交易品种：{}", datasource, subscribeStr.toString());
			}
		} catch (Exception e) {
			log.error("{} 订阅全部交易品种异常 Exception: {}", datasource, e.getMessage());
		}
	}

        /**
         * A-Book 飞单：向 OneZero 发送对冲订单
         */
        @Override
        public String placeOrder(HedgeOrderVO vo) {
                String datasource = vo.getDatasource();
                Stream stream = OnezeroConnectStart.marketMap.get(datasource);
                if (stream == null || !isConnect(datasource)) {
                        log.error("OneZero [{}] placeOrder failed — not connected", datasource);
                        return null;
                }
                log.info("OneZero [{}] placeOrder: orderId={} symbol={} side={} qty={} price={}",
                        datasource, vo.getOrderId(), vo.getSymbol(), vo.getBuySell(), vo.getQty(), vo.getPrice());
                return stream.initiator.sendOrder(vo);
        }

        /**
         * A-Book 撤单：向 OneZero 发送撤单请求
         */
        @Override
        public boolean cancelOrder(HedgeCancelVO vo) {
                String datasource = vo.getDatasource();
                Stream stream = OnezeroConnectStart.marketMap.get(datasource);
                if (stream == null || !isConnect(datasource)) {
                        log.error("OneZero [{}] cancelOrder failed — not connected", datasource);
                        return false;
                }
                return stream.initiator.cancelOrder(vo.getOrderId(), vo.getClOrdId());
        }
}
