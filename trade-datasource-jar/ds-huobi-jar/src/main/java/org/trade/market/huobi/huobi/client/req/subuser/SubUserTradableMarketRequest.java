package org.trade.market.huobi.huobi.client.req.subuser;

import org.trade.market.huobi.huobi.enums.TradableMarketAccountTypeEnum;
import org.trade.market.huobi.huobi.enums.TradableMarketActivationEnums;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SubUserTradableMarketRequest {

  private String subUids;

  private TradableMarketAccountTypeEnum accountType;

  private TradableMarketActivationEnums activation;

}
