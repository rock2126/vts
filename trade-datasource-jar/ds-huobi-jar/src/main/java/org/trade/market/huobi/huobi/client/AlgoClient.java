package org.trade.market.huobi.huobi.client;

import org.trade.market.huobi.huobi.client.req.algo.CancelAlgoOrderRequest;
import org.trade.market.huobi.huobi.client.req.algo.CreateAlgoOrderRequest;
import org.trade.market.huobi.huobi.client.req.algo.GetHistoryAlgoOrdersRequest;
import org.trade.market.huobi.huobi.client.req.algo.GetOpenAlgoOrdersRequest;
import org.trade.market.huobi.huobi.constant.Options;
import org.trade.market.huobi.huobi.enums.ExchangeEnum;
import org.trade.market.huobi.huobi.exception.SDKException;
import org.trade.market.huobi.huobi.model.algo.*;
import org.trade.market.huobi.huobi.huobi.HuobiAlgoService;
import org.trade.market.huobi.huobi.model.algo.*;

public interface AlgoClient {

  CreateAlgoOrderResult createAlgoOrder(CreateAlgoOrderRequest request);

  CancelAlgoOrderResult cancelAlgoOrder(CancelAlgoOrderRequest request);

  GetOpenAlgoOrdersResult getOpenAlgoOrders(GetOpenAlgoOrdersRequest request);

  GetHistoryAlgoOrdersResult getHistoryAlgoOrders(GetHistoryAlgoOrdersRequest request);

  AlgoOrder getAlgoOrdersSpecific(String clientOrderId);


  static AlgoClient create(Options options) {

    if (options.getExchange().equals(ExchangeEnum.HUOBI)) {
      return new HuobiAlgoService(options);
    }
    throw new SDKException(SDKException.INPUT_ERROR, "Unsupport Exchange.");
  }
}
