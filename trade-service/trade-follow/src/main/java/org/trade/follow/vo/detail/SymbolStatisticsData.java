package org.trade.follow.vo.detail;

import java.math.BigDecimal;

public class SymbolStatisticsData {
	int accountCount;
	BigDecimal profit;

	public SymbolStatisticsData() {
		this.accountCount = 0;
		this.profit = BigDecimal.ZERO;
	}

	public SymbolStatisticsData(BigDecimal initialProfit) {
		this.accountCount = 1;
		this.profit = initialProfit;
	}

	public void add(SymbolStatisticsData other) {
		this.accountCount += other.accountCount;
		this.profit = this.profit.add(other.profit);
	}

}
