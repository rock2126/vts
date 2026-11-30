package org.trade.market.util;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class Mt5SymbolResolverTest {
    @Test void differentServersResolveTheirOwnNamesWithoutBrokerConditions() {
        assertEquals("BTCUSD", Mt5SymbolResolver.resolve("BTC", "BTC", false, List.of("BTCUSD", "ETHUSD")));
        assertEquals("BTCUSD.a", Mt5SymbolResolver.resolve("BTC", "BTC", false, List.of("BTCUSD.a", "ETHUSD.a")));
        assertEquals("ETHUSDm", Mt5SymbolResolver.resolve("ETH", "ETH", false, List.of("ETHUSDm")));
        assertEquals("DOGEUSD", Mt5SymbolResolver.resolve("DOGE", "DOGE", false, List.of("DOGEUSD")));
        assertEquals("DOGUSD", Mt5SymbolResolver.resolve("DOGE", "DOGE", false, List.of("DOGUSD")));
    }

    @Test void exactNamesAndExplicitConfigurationTakePriority() {
        assertEquals("BTC", Mt5SymbolResolver.resolve("BTC", "BTC", false, List.of("BTC", "BTCUSD")));
        assertEquals("BTCUSD.pro", Mt5SymbolResolver.resolve("BTC", "BTCUSD.pro", true, List.of("BTCUSD", "BTCUSD.pro")));
        assertNull(Mt5SymbolResolver.resolve("BTC", "missing", true, List.of("BTCUSD")));
    }

    @Test void ambiguousOrDifferentContractsAreNotGuessed() {
        assertNull(Mt5SymbolResolver.resolve("BTC", "BTC", false, List.of("BTCUSD.a", "BTCUSD.b")));
        assertNull(Mt5SymbolResolver.resolve("DOGE", "DOGE", false, List.of("DOGUSD", "DOGEUSD")));
        assertNull(Mt5SymbolResolver.resolve("BTC", "BTC", false, List.of("BTCUSDT", "BTCEUR")));
        assertNull(Mt5SymbolResolver.resolve("US30", "US30", false, List.of("US30.Z26")));
        assertNull(Mt5SymbolResolver.resolve("GER30", "GER30", false, List.of("GER40")));
    }

    @Test void initialConfigurationSurvivesUntilCatalogArrives() {
        assertEquals("BTC", Mt5SymbolResolver.resolve("BTC", "BTC", false, List.of()));
        assertEquals("EURUSD", Mt5SymbolResolver.resolve("EURUSD", "EURUSD", false, List.of("EURUSD")));
        assertEquals("Nikkei225", Mt5SymbolResolver.resolve("JPN225", "JPN225", false, List.of("Nikkei225")));
    }
}
