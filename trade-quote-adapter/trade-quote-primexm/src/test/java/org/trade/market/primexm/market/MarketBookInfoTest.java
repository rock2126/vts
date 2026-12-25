package org.trade.market.primexm.market;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springblade.common.dto.DepthDataDTO;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;

class MarketBookInfoTest {

	@AfterEach
	void tearDown() {
		MarketBookInfo.symbolMap.clear();
		MarketBookInfo.marketMap.clear();
		MarketBookInfo.marketMapOld.clear();
		MarketBookInfo.holcMap.clear();
	}

	@Test
	void updateAndRemoveReplaceEntriesWithoutMutatingSnapshotOrThrowingOutOfBounds() {
		DepthDataDTO bid0 = new DepthDataDTO();
		bid0.setPrice(new BigDecimal("1.1000"));
		bid0.setAmount(new BigDecimal("10"));
		DepthDataDTO ask0 = new DepthDataDTO();
		ask0.setPrice(new BigDecimal("1.1005"));
		ask0.setAmount(new BigDecimal("20"));

		MarketBookInfo.initMarketBook("req-1", Arrays.asList(bid0), Arrays.asList(ask0));
		DepthDataDTO before = MarketBookInfo.marketMap.get("req-1-0").get(0);

		MarketBookInfo.updateMarketBook("req-1-0", 0, new BigDecimal("1.1010"), null);
		DepthDataDTO after = MarketBookInfo.marketMap.get("req-1-0").get(0);
		assertNotSame(before, after);
		assertEquals(new BigDecimal("1.1000"), before.getPrice());
		assertEquals(new BigDecimal("1.1010"), after.getPrice());
		assertEquals(new BigDecimal("10"), after.getAmount());

		assertDoesNotThrow(() -> MarketBookInfo.updateMarketBook("req-1-0", 99, new BigDecimal("1.2"), BigDecimal.ONE));
		assertDoesNotThrow(() -> MarketBookInfo.removeMarketBook("req-1-0", -1));

		MarketBookInfo.removeMarketBook("req-1-0", 0);
		DepthDataDTO removed = MarketBookInfo.marketMap.get("req-1-0").get(0);
		assertEquals(BigDecimal.ZERO, removed.getPrice());
		assertEquals(BigDecimal.ZERO, removed.getAmount());
	}

	@Test
	void updateHolcMapCarriesPreviousMinuteCloseSafely() {
		MarketBookInfo.updateHolcMap("XAUUSD", new BigDecimal("2500.5"), 120L);
		MarketBookInfo.updateHolcMap("XAUUSD", new BigDecimal("2502.0"), 120L);
		MarketBookInfo.updateHolcMap("XAUUSD", new BigDecimal("2503.5"), 180L);

		LinkedList<BigDecimal> bucket = MarketBookInfo.holcMap.get("XAUUSD-180");
		assertEquals(List.of(new BigDecimal("2502.0"), new BigDecimal("2503.5")), bucket);

		MarketBookInfo.updateHolcMap("XAUUSD", new BigDecimal("2505.0"), 420L);
		org.junit.jupiter.api.Assertions.assertNull(MarketBookInfo.holcMap.get("XAUUSD-120"));
	}
}
