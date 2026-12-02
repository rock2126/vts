package org.trade.core.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.trade.market.feign.IHedgeClient;
import org.trade.market.vo.HedgeLegId;

@Service
@Slf4j
@RequiredArgsConstructor
public class HedgeDispatchService {
    private final HedgeFillLedger ledger;
    private final IHedgeClient client;

    @Scheduled(fixedDelay = 250)
    public void dispatch() {
        for (long id : ledger.ready()) {
            var order = ledger.claim(id);
            if (order == null) continue;
            // Claim is committed before I/O. A timeout or crash requires reconciliation by ClOrdID.
            try {
                var result = client.submitHedge(order);
                if (result != null && result.isSuccess() && HedgeLegId.encode(id).equals(result.getData())) {
                    ledger.sent(id,order.getOrderId());
                } else {
                    log.error("LP hedge {} lacks a matching receipt, reconcile before retry",id);
                }
            } catch (RuntimeException ex) {
                log.error("LP hedge {} transport result unknown",id,ex);
            }
        }
    }
}
