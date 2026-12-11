package org.trade.market.signal;

import org.junit.jupiter.api.Test;
import org.trade.market.signal.config.TradingSignalProperties;
import org.trade.market.signal.dto.TradingSignalQuery;
import org.trade.market.signal.provider.MockTradingSignalProvider;
import org.trade.market.signal.provider.TradingCentralSignalProvider;
import org.trade.market.signal.service.TradingSignalService;
import org.trade.market.signal.vo.TradingSignalListResponseVO;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TradingSignalAdapterTest {

	@Test
	void signalServiceFallsBackToMockAndFiltersCategoriesAndKeyword() {
		TradingSignalProperties props = new TradingSignalProperties();
		props.setProvider("tradingcentral");
		props.setFallbackToMock(true);

		TradingSignalService service = new TradingSignalService(
			props,
			List.of(new TradingCentralSignalProvider(props), new MockTradingSignalProvider()),
			null
		);

		TradingSignalQuery fxQuery = new TradingSignalQuery();
		fxQuery.setCategory("forex");
		fxQuery.setLang("zh-CN");
		TradingSignalListResponseVO fxResp = service.querySignals(fxQuery);
		assertEquals("mock", fxResp.getProvider());
		assertTrue(Boolean.TRUE.equals(fxResp.getFallback()));
		assertTrue(fxResp.getItems().size() >= 3);
		assertTrue(fxResp.getItems().stream().allMatch(s -> "forex".equals(s.getCategory())));

		TradingSignalQuery idxQuery = new TradingSignalQuery();
		idxQuery.setCategory("indices");
		TradingSignalListResponseVO idxResp = service.querySignals(idxQuery);
		assertTrue(idxResp.getItems().stream().anyMatch(s -> "Dax".equals(s.getSymbol())));

		TradingSignalQuery kwQuery = new TradingSignalQuery();
		kwQuery.setCategory("forex");
		kwQuery.setKeyword("FTSE");
		TradingSignalListResponseVO kwResp = service.querySignals(kwQuery);
		assertEquals(1, kwResp.getItems().size());
		assertEquals("FTSE 100", kwResp.getItems().get(0).getSymbol());
	}
}
