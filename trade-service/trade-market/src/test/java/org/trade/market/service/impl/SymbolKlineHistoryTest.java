package org.trade.market.service.impl;

import org.junit.jupiter.api.Test;
import org.apache.commons.lang3.reflect.FieldUtils;
import org.trade.market.history.Mt5HistoryProperties;
import org.trade.market.mapper.SymbolKlineMapper;
import org.trade.market.vo.SymbolKlineSearchVO;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class SymbolKlineHistoryTest {
    @Test
    void closedDailyBarsUseTheSymbolCalendarAndRequireCompleteConfirmation() throws IllegalAccessException {
        var mapper = mock(SymbolKlineMapper.class);
        var history = new Mt5HistoryProperties();
        history.setEnabled(true);
        history.setCalendarZone("UTC");
        var route = new Mt5HistoryProperties.Route();
        route.setSymbol("EURUSD");
        route.setCalendarZone("Europe/Helsinki");
        history.setRoutes(List.of(route));
        var service = new SymbolKlineServiceImpl();
        FieldUtils.writeField(service, "brokerHistory", history, true);
        FieldUtils.writeField(service, "requiredQuoteSource", "broker", true);
        FieldUtils.writeField(service, "baseMapper", mapper, true);
        long start = Instant.parse("2024-01-01T22:00:00Z").toEpochMilli();
        long day = 86_400_000L;
        String complete = start + ",1,3,1,2";
        when(mapper.symbolKlineHistory(any())).thenAnswer(invocation -> {
            SymbolKlineSearchVO query = invocation.getArgument(0);
            assertTrue(query.isBrokerConfirmed());
            assertEquals(2, query.getSize());
            if (query.getKlineTime() == null) {
                return List.of((start + 2 * day) + ",1,3,1,2,0", (start + day) + ",1,3,1,2,0");
            }
            assertEquals(start + day, query.getKlineTime());
            return List.of(complete + "," + (start + day));
        });
        assertEquals(List.of(complete), service.queryKlineHistory("EURUSD", "1day", null, 1, null, null));
    }
}
