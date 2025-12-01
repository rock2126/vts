package org.trade.market.huobi.huobi.client;

import org.trade.market.huobi.huobi.client.req.generic.CurrencyChainsRequest;
import org.trade.market.huobi.huobi.constant.Options;
import org.trade.market.huobi.huobi.enums.ExchangeEnum;
import org.trade.market.huobi.huobi.exception.SDKException;
import org.trade.market.huobi.huobi.model.generic.CurrencyChain;
import org.trade.market.huobi.huobi.model.generic.MarketStatus;
import org.trade.market.huobi.huobi.model.generic.Symbol;
import org.trade.market.huobi.huobi.huobi.HuobiGenericService;

import java.util.List;

public interface GenericClient {

  String getSystemStatus();

  MarketStatus getMarketStatus();

  List<Symbol> getSymbols();

  List<String> getCurrencys();

  List<CurrencyChain> getCurrencyChains(CurrencyChainsRequest request);

  Long getTimestamp();

  static GenericClient create(Options options) {

    if (options.getExchange().equals(ExchangeEnum.HUOBI)) {
      return new HuobiGenericService(options);
    }
    throw new SDKException(SDKException.INPUT_ERROR, "Unsupport Exchange.");
  }
}
