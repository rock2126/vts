package org.trade.core.service.cache;

import org.junit.jupiter.api.Test;
import org.trade.core.job.SymbolConfigRepairJob;
import static org.mockito.Mockito.*;

class SymbolConfigRepairJobTest {
    @Test void repairsMissingCacheWithoutRequiringCoreRestart() {
        var cache=mock(SymbolConfigCache.class);var refresh=mock(SymbolConfigRefreshService.class);
        var job=new SymbolConfigRepairJob(cache,refresh);
        when(cache.complete()).thenReturn(false,true);
        job.reconcile();job.reconcile();verify(refresh,times(1)).refresh();
    }
}
