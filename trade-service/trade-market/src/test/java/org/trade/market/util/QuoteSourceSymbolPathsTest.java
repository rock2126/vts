package org.trade.market.util;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class QuoteSourceSymbolPathsTest {
    @Test void normalizesLegacyIndexPathsAndDeduplicatesWithoutDroppingOtherSelections() {
        assertEquals("Forex/*,Indices/*,Crypto/*,Indices/US30",QuoteSourceSymbolPaths.normalize(
            " Forex/*,Index/*,Indices/*,Crypto/*,Index/US30,,Forex/* "));
    }
    @Test void preservesPlainSymbolsAndNullPartialUpdates() {
        assertNull(QuoteSourceSymbolPaths.normalize(null));
        assertEquals("EURUSD,BTCUSD,Commodities/*",QuoteSourceSymbolPaths.normalize("EURUSD,BTCUSD,Commodities/*"));
    }
}
