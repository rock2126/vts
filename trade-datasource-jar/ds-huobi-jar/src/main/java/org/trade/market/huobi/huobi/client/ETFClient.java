package org.trade.market.huobi.huobi.client;

import org.trade.market.huobi.huobi.client.req.etf.ETFSwapListRequest;
import org.trade.market.huobi.huobi.client.req.etf.ETFSwapRequest;
import org.trade.market.huobi.huobi.model.etf.ETFConfig;
import org.trade.market.huobi.huobi.model.etf.ETFSwapRecord;

import java.util.List;

public interface ETFClient {

  ETFConfig getConfig(String etfName);

  void etfSwap(ETFSwapRequest request);

  List<ETFSwapRecord> getEtfSwapList(ETFSwapListRequest request);

}
