package org.trade.market.huobi.huobi.client.req.account;

import org.trade.market.huobi.huobi.enums.BalanceModeEnum;
import lombok.*;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class SubAccountChangeRequest {

  private BalanceModeEnum balanceMode;

}
