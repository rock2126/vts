package org.trade.market.binance;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.trade.market.binance.conf.BinanceConnectInfo;
import org.trade.market.binance.conf.BinanceConnectStart;
import org.trade.market.binance.cron.BinanceReconnectCron;
import org.trade.market.binance.service.impl.BinanceMarketServiceImpl;
import org.trade.market.service.IDsMarketService;
import com.binance.connector.client.WebSocketStreamClient;
import com.binance.connector.client.utils.websocketcallback.WebSocketFailureCallback;
import java.io.EOFException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

class BinanceConnectionRecoveryTest {
    private final String ds="testbinance", key=ds+"-DOGEUSDT";
    @AfterEach void cleanup() {
        BinanceReconnectCron.subscriptionTokens.remove(key);
        BinanceReconnectCron.syncTimeMap.remove(key);
        BinanceConnectStart.connectionMap.remove(key);
        BinanceConnectStart.infoMap.remove(ds);
        BinanceConnectStart.marketMap.remove(ds);
    }
    @Test void failureCallbackMakesOnlyFailedSymbolEligibleForNextCheck() throws Exception {
        WebSocketStreamClient stream=mock(WebSocketStreamClient.class);
        BinanceConnectInfo info=new BinanceConnectInfo(); info.setDatasource(ds);
        BinanceConnectStart.infoMap.put(ds,info);BinanceConnectStart.marketMap.put(ds,stream);
        when(stream.partialDepthStream(eq("DOGEUSDT"),anyInt(),anyInt(),any(),any(),any(),any(),any())).thenAnswer(invocation -> {
            com.binance.connector.client.utils.websocketcallback.WebSocketOpenCallback opened=invocation.getArgument(3);
            assertNotNull(opened);opened.onOpen(null);
            assertNotNull(invocation.getArgument(5));assertNotNull(invocation.getArgument(6));
            return 42;
        });
        new BinanceMarketServiceImpl().subSymbol(ds,"DOGEUSDT");
        var callback=org.mockito.ArgumentCaptor.forClass(WebSocketFailureCallback.class);
        verify(stream).partialDepthStream(eq("DOGEUSDT"),anyInt(),anyInt(),any(),any(),any(),any(),callback.capture());
        callback.getValue().onFailure(new EOFException(),null);
        assertEquals(0L,BinanceReconnectCron.syncTimeMap.get(key));
        IDsMarketService service=mock(IDsMarketService.class);
        BinanceReconnectCron cron=new BinanceReconnectCron();
        var field=BinanceReconnectCron.class.getDeclaredField("dsMarketService");field.setAccessible(true);field.set(cron,service);
        cron.connectMonitor();
        verify(service).subSymbol(ds,"DOGEUSDT");verifyNoMoreInteractions(service);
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
    @Test void closingDatasourceClosesItsSymbolConnections() {
        WebSocketStreamClient stream=mock(WebSocketStreamClient.class);
        BinanceConnectStart.marketMap.put(ds,stream);BinanceConnectStart.connectionMap.put(key,42);
        BinanceReconnectCron.subscriptionTokens.put(key,new Object());
        new BinanceMarketServiceImpl().closeConnect(ds);
        verify(stream).closeConnection(42);
        assertFalse(BinanceConnectStart.connectionMap.containsKey(key));
        assertFalse(BinanceReconnectCron.subscriptionTokens.containsKey(key));
    }
}
