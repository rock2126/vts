package org.trade.market.huobi.huobi.client.req.market;

import org.trade.market.huobi.huobi.enums.DepthSizeEnum;
import org.trade.market.huobi.huobi.enums.DepthStepEnum;
import lombok.*;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class MarketDepthRequest {

  private String symbol;

  private DepthSizeEnum depth;

  private DepthStepEnum step;

}
