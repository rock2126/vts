package org.trade.market.huobi.huobi.client.req.wallet;

import org.trade.market.huobi.huobi.enums.DepositWithdrawTypeEnum;
import org.trade.market.huobi.huobi.enums.QueryDirectionEnum;
import lombok.*;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class DepositWithdrawRequest {

  private DepositWithdrawTypeEnum type;

  private String currency;

  private Long from;

  private Integer size;

  private QueryDirectionEnum direction;

}
