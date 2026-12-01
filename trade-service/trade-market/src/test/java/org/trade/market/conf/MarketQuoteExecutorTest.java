package org.trade.market.conf;

import org.junit.jupiter.api.Test;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;

class MarketQuoteExecutorTest {
    @Test void bootDefaultExecutorRemainsSeparateFromQuoteExecutor() {
        try (var context=new org.springframework.context.annotation.AnnotationConfigApplicationContext()) {
            context.getEnvironment().getPropertySources().addFirst(new org.springframework.core.env.MapPropertySource(
                "local-test",java.util.Map.of("spring.task.execution.mode","force")));
            context.register(MarketQuoteExecutorConfiguration.class,
                org.springframework.boot.autoconfigure.task.TaskExecutionAutoConfiguration.class);
            context.refresh();
            assertNotSame(context.getBean("applicationTaskExecutor"),context.getBean("marketQuoteExecutor"));
        }
    }

    @Test void saturationAppliesBackpressureWithoutRejectingOrDroppingTask() throws Exception {
        var executor=new MarketQuoteExecutorConfiguration().marketQuoteExecutor();
        executor.setCorePoolSize(1);executor.setMaxPoolSize(1);executor.setQueueCapacity(1);executor.initialize();
        CountDownLatch started=new CountDownLatch(1),release=new CountDownLatch(1);
        try {
            executor.submit(()->{started.countDown();try {release.await();} catch(InterruptedException e){Thread.currentThread().interrupt();}});
            assertTrue(started.await(5,TimeUnit.SECONDS));
            Future<Integer> queued=executor.submit(()->7);
            String caller=Thread.currentThread().getName();
            assertEquals(caller,executor.submit(()->Thread.currentThread().getName()).get(5,TimeUnit.SECONDS));
            release.countDown();assertEquals(7,queued.get(5,TimeUnit.SECONDS));
        } finally {release.countDown();executor.shutdown();}
    }
}
