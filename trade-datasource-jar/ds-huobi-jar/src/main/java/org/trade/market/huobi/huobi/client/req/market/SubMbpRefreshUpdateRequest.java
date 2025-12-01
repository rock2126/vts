package org.trade.market.huobi.huobi.client.req.market;

import org.trade.market.huobi.huobi.enums.DepthLevels;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SubMbpRefreshUpdateRequest {

  private String symbols;

  private DepthLevels levels;

}
