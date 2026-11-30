package org.trade.listener.service.impl;

import org.junit.jupiter.api.Test;
import org.springblade.core.redis.cache.BladeRedis;
import org.springblade.core.tool.api.R;
import org.trade.core.entity.SymbolsEntity;
import org.trade.core.feign.ISymbolsClient;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ExchangeSettlementServiceTest {
    @Test void sameCurrencyPreservesMoneyWithoutLookingUpUsdUsd() {
        assertEquals(new BigDecimal("-3.2100"),new ExchangeSettlementServiceImpl().exchangeSettlement("usd",new BigDecimal("-3.2100"),"USD"));
    }

    @Test void reciprocalPairIgnoresEmptySymbolResponseAndUsesLivePrice() throws Exception {
        ExchangeSettlementServiceImpl service=new ExchangeSettlementServiceImpl();
        ISymbolsClient client=mock(ISymbolsClient.class);BladeRedis redis=mock(BladeRedis.class,RETURNS_DEEP_STUBS);
        field(service,"symbolsClient",client);field(service,"bladeRedis",redis);
        SymbolsEntity symbol=new SymbolsEntity();symbol.setSymbol("GBPUSD");
        when(client.getSymbol("USDGBP")).thenReturn(R.data(new SymbolsEntity()));
        when(client.getSymbol("GBPUSD")).thenReturn(R.data(symbol));
        when(redis.getHashOps().get(anyString(),eq("GBPUSD"))).thenReturn("{\"priceData\":{\"sell\":1.25}}");
        assertEquals(0,new BigDecimal("8").compareTo(service.exchangeSettlement("USD",new BigDecimal("10"),"GBP")));
        verify(client).getSymbol("USDGBP");verify(client).getSymbol("GBPUSD");
    }
    private void field(Object o,String name,Object value) throws Exception {var f=o.getClass().getDeclaredField(name);f.setAccessible(true);f.set(o,value);}
}
