package org.trade.market.util;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DatasourceSymbolPathsTest {
    @Test void normalizesLegacyIndexPathsAndDeduplicatesWithoutDroppingOtherSelections() {
        assertEquals("Forex/*,Indices/*,Crypto/*,Indices/US30",DatasourceSymbolPaths.normalize(
            " Forex/*,Index/*,Indices/*,Crypto/*,Index/US30,,Forex/* "));
    }
    @Test void preservesPlainSymbolsAndNullPartialUpdates() {
        assertNull(DatasourceSymbolPaths.normalize(null));
        assertEquals("EURUSD,BTCUSD,Commodities/*",DatasourceSymbolPaths.normalize("EURUSD,BTCUSD,Commodities/*"));
    }
}
