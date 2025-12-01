package org.trade.market.huobi.huobi.model.etf;

import org.trade.market.huobi.huobi.enums.EtfStatusEnum;
import lombok.*;
import org.trade.market.huobi.huobi.model.etf.ETFUnitPrice;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class ETFConfig {

  private int purchaseMinAmount;
  private int purchaseMaxAmount;
  private int redemptionMinAmount;
  private int redemptionMaxAmount;
  private BigDecimal purchaseFeeRate;
  private BigDecimal redemptionFeeRate;
  private EtfStatusEnum status;
  private List<ETFUnitPrice> unitPriceList;

}
