package org.trade.market.huobi.huobi.model.wallet;

import lombok.*;
import org.trade.market.huobi.huobi.model.wallet.WithdrawChainQuota;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class WithdrawQuota {

  private String currency;

  private List<WithdrawChainQuota> chains;

}
