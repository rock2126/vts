package org.trade.core.service.cache;

import lombok.extern.slf4j.Slf4j;
import org.springblade.core.redis.lock.RedisLock;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.trade.core.service.IAccountService;

@Service
@Slf4j
public class SymbolConfigRefreshService {
    private final IAccountService accounts;
    private final SymbolConfigCache cache;

    public SymbolConfigRefreshService(@Lazy IAccountService accounts, SymbolConfigCache cache) {
        this.accounts = accounts; this.cache = cache;
    }

    @RedisLock(value = "core:symbol-config:refresh")
    @Transactional(readOnly = true)
    public void refresh() {
        var snapshot = SymbolConfigSnapshot.from(accounts.accountTradeSymbolList(null, null, null, null));
        cache.publish(snapshot);
        log.info("已原子发布交易品种配置，symbols={}, accountGroupSymbols={}", snapshot.symbols().size(), snapshot.groups().size());
    }
}
