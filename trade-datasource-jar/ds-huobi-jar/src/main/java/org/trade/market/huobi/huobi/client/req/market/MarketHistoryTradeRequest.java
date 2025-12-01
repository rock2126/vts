package org.trade.market.huobi.huobi.client.req.market;

import lombok.*;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class MarketHistoryTradeRequest {

  private String symbol;

  private Integer size;

}
