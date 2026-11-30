package org.trade.core.job;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.trade.core.service.cache.SymbolConfigCache;
import org.trade.core.service.cache.SymbolConfigRefreshService;

@Component
@RequiredArgsConstructor
@Slf4j
public class SymbolConfigRepairJob {
    private final SymbolConfigCache cache;
    private final SymbolConfigRefreshService refresh;

    @Scheduled(fixedDelayString = "${trade.symbol-cache.reconcile-ms:30000}", initialDelay = 30000)
    public void reconcile() {
        try {
            if (!cache.complete()) {
                log.warn("交易品种报价配置缓存不完整，开始从数据库重建");
                refresh.refresh();
            }
        } catch (RuntimeException e) {
            log.error("交易品种报价配置缓存重建失败，保留原缓存", e);
        }
    }
}
