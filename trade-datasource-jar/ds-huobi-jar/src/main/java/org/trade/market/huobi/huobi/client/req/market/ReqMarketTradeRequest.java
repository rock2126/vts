package org.trade.market.huobi.huobi.client.req.market;

import lombok.*;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class ReqMarketTradeRequest {

  private String symbol;

}
