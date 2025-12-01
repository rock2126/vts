package org.trade.market.huobi.huobi.client.req.trade;

import org.trade.market.huobi.huobi.enums.OrderSideEnum;
import lombok.*;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class BatchCancelOpenOrdersRequest {

  private Long accountId;

  private String symbol;

  private OrderSideEnum side;

  private Integer size;

}
