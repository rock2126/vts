package org.trade.market.signal.provider;

import org.trade.market.signal.dto.TradingSignalQuery;
import org.trade.market.signal.vo.TradingSignalVO;

import java.util.List;

/**
 * Adapter interface for external trading signal providers (e.g. Trading Central, Autochartist).
 */
public interface TradingSignalProvider {

	String getCode();

	boolean isConfigured();

	List<TradingSignalVO> fetchSignals(TradingSignalQuery query);
}
