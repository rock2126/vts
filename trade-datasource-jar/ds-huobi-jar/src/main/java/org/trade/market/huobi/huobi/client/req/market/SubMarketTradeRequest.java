package org.trade.market.huobi.huobi.client.req.market;

import lombok.*;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class SubMarketTradeRequest {

  private String symbol;

}
