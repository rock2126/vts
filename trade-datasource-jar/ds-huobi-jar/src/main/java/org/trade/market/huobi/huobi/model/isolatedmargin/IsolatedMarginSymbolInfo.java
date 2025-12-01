package org.trade.market.huobi.huobi.model.isolatedmargin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.trade.market.huobi.huobi.model.isolatedmargin.IsolatedMarginCurrencyInfo;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class IsolatedMarginSymbolInfo {

  private String symbol;

  private List<IsolatedMarginCurrencyInfo> currencies;

}
