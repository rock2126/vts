package org.trade.market.binance;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.trade.market.binance.conf.BinanceConnectInfo;
import org.trade.market.binance.conf.BinanceConnectStart;
import org.trade.market.binance.cron.BinanceReconnectCron;
import org.trade.market.binance.service.impl.BinanceMarketServiceImpl;
import org.trade.market.service.IQuoteSourceMarketService;
import com.binance.connector.client.WebSocketStreamClient;
import com.binance.connector.client.utils.websocketcallback.WebSocketFailureCallback;
import java.io.EOFException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

class BinanceConnectionRecoveryTest {
    private final String quoteSource="testbinance", key=quoteSource+"-DOGEUSDT";
    @AfterEach void cleanup() {
        BinanceReconnectCron.subscriptionTokens.remove(key);
        BinanceReconnectCron.syncTimeMap.remove(key);
        BinanceConnectStart.connectionMap.remove(key);
        BinanceConnectStart.infoMap.remove(quoteSource);
        BinanceConnectStart.marketMap.remove(quoteSource);
    }
    @Test void failureCallbackMakesOnlyFailedSymbolEligibleForNextCheck() throws Exception {
        WebSocketStreamClient stream=mock(WebSocketStreamClient.class);
        BinanceConnectInfo info=new BinanceConnectInfo(); info.setQuoteSourceCode(quoteSource);
        BinanceConnectStart.infoMap.put(quoteSource,info);BinanceConnectStart.marketMap.put(quoteSource,stream);
        when(stream.partialDepthStream(eq("DOGEUSDT"),anyInt(),anyInt(),any(),any(),any(),any(),any())).thenAnswer(invocation -> {
            com.binance.connector.client.utils.websocketcallback.WebSocketOpenCallback opened=invocation.getArgument(3);
            assertNotNull(opened);opened.onOpen(null);
            assertNotNull(invocation.getArgument(5));assertNotNull(invocation.getArgument(6));
            return 42;
        });
        new BinanceMarketServiceImpl().subSymbol(quoteSource,"DOGEUSDT");
        var callback=org.mockito.ArgumentCaptor.forClass(WebSocketFailureCallback.class);
        verify(stream).partialDepthStream(eq("DOGEUSDT"),anyInt(),anyInt(),any(),any(),any(),any(),callback.capture());
        callback.getValue().onFailure(new EOFException(),null);
        assertEquals(0L,BinanceReconnectCron.syncTimeMap.get(key));
        IQuoteSourceMarketService service=mock(IQuoteSourceMarketService.class);
        BinanceReconnectCron cron=new BinanceReconnectCron();
        var field=BinanceReconnectCron.class.getDeclaredField("quoteSourceMarketService");field.setAccessible(true);field.set(cron,service);
        cron.connectMonitor();
        verify(service).subSymbol(quoteSource,"DOGEUSDT");verifyNoMoreInteractions(service);
    }
    @Test void oldCallbackCannotInvalidateReplacementOrDeliberateUnsubscribe() {
        Object old=new Object(),current=new Object();
        BinanceReconnectCron.subscriptionTokens.put(key,current);
        BinanceReconnectCron.syncTimeMap.put(key,123L);
        BinanceReconnectCron.connectionEnded(key,old);
        assertEquals(123L,BinanceReconnectCron.syncTimeMap.get(key));
        BinanceReconnectCron.subscriptionTokens.remove(key);
        BinanceReconnectCron.connectionEnded(key,current);
        assertEquals(123L,BinanceReconnectCron.syncTimeMap.get(key));
    }
    @Test void closingQuoteSourceClosesItsSymbolConnections() {
        WebSocketStreamClient stream=mock(WebSocketStreamClient.class);
        BinanceConnectStart.marketMap.put(quoteSource,stream);BinanceConnectStart.connectionMap.put(key,42);
        BinanceReconnectCron.subscriptionTokens.put(key,new Object());
        new BinanceMarketServiceImpl().closeConnect(quoteSource);
        verify(stream).closeConnection(42);
        assertFalse(BinanceConnectStart.connectionMap.containsKey(key));
        assertFalse(BinanceReconnectCron.subscriptionTokens.containsKey(key));
    }
}
