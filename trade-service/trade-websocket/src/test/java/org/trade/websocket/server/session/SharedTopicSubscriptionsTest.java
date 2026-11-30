package org.trade.websocket.server.session;

import org.junit.jupiter.api.Test;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.jupiter.api.Assertions.*;

class SharedTopicSubscriptionsTest {
    @Test void simultaneousConnectionsShareOneSubscriptionUntilLastDisconnect() throws Exception {
        AtomicInteger adds=new AtomicInteger(),removes=new AtomicInteger();
        var subscriptions=new SharedTopicSubscriptions(t->adds.incrementAndGet(),t->removes.incrementAndGet());
        try(var ignored=new TestPool()) {
            CompletableFuture<?>[] futures=new CompletableFuture[20];
            for(int i=0;i<20;i++){String id="session-"+i;futures[i]=CompletableFuture.runAsync(()->subscriptions.acquire("tenant/user",id),ignored.pool);}
            CompletableFuture.allOf(futures).get(5,TimeUnit.SECONDS);
            assertEquals(1,adds.get());
            for(int i=0;i<19;i++)subscriptions.release("tenant/user","session-"+i);
            assertEquals(0,removes.get());
            subscriptions.release("tenant/user","session-19");subscriptions.release("tenant/user","session-19");
            assertEquals(1,removes.get());
        }
    }

    @Test void tenantsAreIsolatedAndFailedSubscribeCanRetry() {
        AtomicInteger adds=new AtomicInteger(),removes=new AtomicInteger();
        var subscriptions=new SharedTopicSubscriptions(t->{if(adds.incrementAndGet()==1)throw new IllegalStateException("synthetic");},t->removes.incrementAndGet());
        assertThrows(IllegalStateException.class,()->subscriptions.acquire("tenant-a/user","a"));
        subscriptions.acquire("tenant-a/user","a");subscriptions.acquire("tenant-b/user","b");
        subscriptions.release("tenant-a/user","a");assertEquals(1,removes.get());
        subscriptions.release("tenant-b/user","b");assertEquals(2,removes.get());
    }
    private static class TestPool implements AutoCloseable {
        final ExecutorService pool=Executors.newFixedThreadPool(4);
        public void close(){pool.shutdownNow();}
    }
}
