package org.trade.market.huobi.huobi.client.req.account;

import lombok.*;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class AccountBalanceRequest {

  private Long accountId;

}
