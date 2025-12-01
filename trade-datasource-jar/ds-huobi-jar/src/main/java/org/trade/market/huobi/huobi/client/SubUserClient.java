package org.trade.market.huobi.huobi.client;

import org.trade.market.huobi.huobi.client.req.account.TransferSubuserRequest;
import org.trade.market.huobi.huobi.client.req.subuser.*;
import org.trade.market.huobi.huobi.constant.Options;
import org.trade.market.huobi.huobi.enums.ExchangeEnum;
import org.trade.market.huobi.huobi.exception.SDKException;
import org.trade.market.huobi.huobi.model.account.AccountBalance;
import org.trade.market.huobi.huobi.model.account.SubuserAggregateBalance;
import org.trade.market.huobi.huobi.model.subuser.*;
import org.trade.market.huobi.huobi.model.subuser.*;
import org.trade.market.huobi.huobi.model.wallet.DepositAddress;
import org.trade.market.huobi.huobi.huobi.HuobiSubUserService;
import org.trade.market.huobi.huobi.client.req.subuser.*;

import java.util.List;

public interface SubUserClient {


  List<SubUserCreationInfo> subuserCreation(SubUserCreationRequest request);


  GetSubUserListResult getSubUserList(GetSubUserListRequest request);

  SubUserState getSubuserState(Long subUid);

  SubUserManagementResult subuserManagement(SubUserManagementRequest request);

  GetSubUserAccountListResult getSubuserAccountList(GetSubUserAccountListRequest request);

  SubUserTransferabilityResult subuserTransferability(SubUserTransferabilityRequest request);

  SubUserTradableMarketResult subuserTradableMarket(SubUserTradableMarketRequest request);

  SubUserApiKeyGenerationResult subuserApiKeyGeneration(SubUserApiKeyGenerationRequest request);

  SubUserApiKeyModificationResult subuserApiKeyModification(SubUserApiKeyModificationRequest request);

  void subuserApiKeyDeletion(SubUserApiKeyDeletionRequest request);

  GetApiKeyListResult getApiKeyList(GetApiKeyListRequest request);

  List<DepositAddress> getSubUserDepositAddress(Long subUid, String currency);

  GetSubUserDepositResult getSubUserDeposit(GetSubUserDepositRequest request);
  /**
   * Transfer to sub-user
   * @param request
   * @return
   */
  long transferSubuser(TransferSubuserRequest request);

  /**
   * Get sub-user's account balance
   * @param subuserId
   * @return
   */
  List<AccountBalance> getSubuserAccountBalance(Long subuserId);

  /**
   * Get the aggregated balance of all sub-accounts of the current user.
   * @return
   */
  List<SubuserAggregateBalance> getSubuserAggregateBalance();

  static SubUserClient create(Options options) {

    if (options.getExchange().equals(ExchangeEnum.HUOBI)) {
      return new HuobiSubUserService(options);
    }
    throw new SDKException(SDKException.INPUT_ERROR, "Unsupport Exchange.");
  }

  long getUid();
}
