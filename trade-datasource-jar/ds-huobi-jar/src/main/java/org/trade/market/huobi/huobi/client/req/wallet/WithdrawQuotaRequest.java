package org.trade.market.huobi.huobi.client.req.wallet;

import lombok.*;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class WithdrawQuotaRequest {

  private String currency;
}
