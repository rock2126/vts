package org.trade.market.huobi.huobi.client;

import org.trade.market.huobi.huobi.client.req.wallet.*;
import org.trade.market.huobi.huobi.constant.Options;
import org.trade.market.huobi.huobi.enums.ExchangeEnum;
import org.trade.market.huobi.huobi.exception.SDKException;
import org.trade.market.huobi.huobi.model.wallet.DepositAddress;
import org.trade.market.huobi.huobi.model.wallet.DepositWithdraw;
import org.trade.market.huobi.huobi.model.wallet.WithdrawAddressResult;
import org.trade.market.huobi.huobi.model.wallet.WithdrawQuota;
import org.trade.market.huobi.huobi.huobi.HuobiWalletService;
import org.trade.market.huobi.huobi.client.req.wallet.*;

import java.util.List;

public interface WalletClient {

  List<DepositAddress> getDepositAddress(DepositAddressRequest request);

  WithdrawQuota getWithdrawQuota(WithdrawQuotaRequest request);

  WithdrawAddressResult getWithdrawAddress(WithdrawAddressRequest request);

  Long createWithdraw(CreateWithdrawRequest request);

  Long cancelWithdraw(Long withdrawId);

  List<DepositWithdraw> getDepositWithdraw(DepositWithdrawRequest request);

  static WalletClient create(Options options) {

    if (options.getExchange().equals(ExchangeEnum.HUOBI)) {
      return new HuobiWalletService(options);
    }
    throw new SDKException(SDKException.INPUT_ERROR, "Unsupport Exchange.");
  }
}
