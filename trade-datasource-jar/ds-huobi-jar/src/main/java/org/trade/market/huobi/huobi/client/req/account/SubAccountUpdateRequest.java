package org.trade.market.huobi.huobi.client.req.account;

import org.trade.market.huobi.huobi.enums.AccountUpdateModeEnum;
import lombok.*;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class SubAccountUpdateRequest {

  private AccountUpdateModeEnum accountUpdateMode;

}
