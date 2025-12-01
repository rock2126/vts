package org.trade.market.huobi.huobi.client.req.market;

import org.trade.market.huobi.huobi.enums.CandlestickIntervalEnum;
import lombok.*;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class CandlestickRequest {

  private String symbol;

  private CandlestickIntervalEnum interval;

  private Integer size;

}
