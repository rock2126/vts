package org.trade.market.huobi.huobi.client.req.market;

import org.trade.market.huobi.huobi.enums.DepthStepEnum;
import lombok.*;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class ReqMarketDepthRequest {

  private String symbol;

  private DepthStepEnum step;

}
