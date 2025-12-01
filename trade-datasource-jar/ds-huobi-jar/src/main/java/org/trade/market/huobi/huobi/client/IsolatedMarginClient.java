package org.trade.market.huobi.huobi.client;

import org.trade.market.huobi.huobi.client.req.margin.*;
import org.trade.market.huobi.huobi.client.req.margin.*;
import org.trade.market.huobi.huobi.constant.Options;
import org.trade.market.huobi.huobi.enums.ExchangeEnum;
import org.trade.market.huobi.huobi.exception.SDKException;
import org.trade.market.huobi.huobi.model.isolatedmargin.IsolatedMarginAccount;
import org.trade.market.huobi.huobi.model.isolatedmargin.IsolatedMarginLoadOrder;
import org.trade.market.huobi.huobi.model.isolatedmargin.IsolatedMarginSymbolInfo;
import org.trade.market.huobi.huobi.huobi.HuobiIsolatedMarginService;

import java.util.List;

public interface IsolatedMarginClient {

  Long transfer(IsolatedMarginTransferRequest request);

  Long applyLoan(IsolatedMarginApplyLoanRequest request);

  Long repayLoan(IsolatedMarginRepayLoanRequest request);

  List<IsolatedMarginLoadOrder> getLoanOrders(IsolatedMarginLoanOrdersRequest request);

  List<IsolatedMarginAccount> getLoanBalance(IsolatedMarginAccountRequest request);

  List<IsolatedMarginSymbolInfo> getLoanInfo(IsolatedMarginLoanInfoRequest request);

  static IsolatedMarginClient create(Options options) {

    if (options.getExchange().equals(ExchangeEnum.HUOBI)) {
      return new HuobiIsolatedMarginService(options);
    }
    throw new SDKException(SDKException.INPUT_ERROR, "Unsupport Exchange.");
  }
}
