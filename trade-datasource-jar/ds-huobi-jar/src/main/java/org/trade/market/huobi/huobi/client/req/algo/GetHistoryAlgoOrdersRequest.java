package org.trade.market.huobi.huobi.client.req.algo;

import org.trade.market.huobi.huobi.enums.QuerySortEnum;
import org.trade.market.huobi.huobi.enums.algo.AlgoOrderSideEnum;
import org.trade.market.huobi.huobi.enums.algo.AlgoOrderStatusEnum;
import org.trade.market.huobi.huobi.enums.algo.AlgoOrderTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class GetHistoryAlgoOrdersRequest {

  private Long accountId;

  private String symbol;

  private AlgoOrderSideEnum orderSide;

  private AlgoOrderTypeEnum orderType;

  private AlgoOrderStatusEnum orderStatus;

  private Long startTime;

  private Long endTime;

  private QuerySortEnum sort;

  private Integer limit;

  private Long fromId;


}
