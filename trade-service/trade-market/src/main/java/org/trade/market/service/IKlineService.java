package org.trade.market.service;

import org.trade.market.vo.SaveKlineVO;
import java.math.BigDecimal;

/**
 * K线处理 服务类
 */
public interface IKlineService {
    void mergeTicks(String symbol, SaveKlineVO ticks);

	/**
	 * 更新全部K线数据
	 * @param symbol
	 * @param timestamp
	 * @param high
	 * @param open
	 * @param low
	 * @param close
	 */
	public void updateAllKline(String symbol, Long timestamp, BigDecimal high, BigDecimal open, BigDecimal low, BigDecimal close);

}
