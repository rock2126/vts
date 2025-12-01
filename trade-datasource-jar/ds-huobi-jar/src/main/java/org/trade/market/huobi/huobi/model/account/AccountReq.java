package org.trade.market.huobi.huobi.model.account;

import lombok.*;
import org.trade.market.huobi.huobi.model.account.AccountBalance;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class AccountReq {

  private String topic;

  private Long ts;

  private String cid;

  private List<AccountBalance> balanceList;

}
