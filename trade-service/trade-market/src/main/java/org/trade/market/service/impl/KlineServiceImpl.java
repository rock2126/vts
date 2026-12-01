package org.trade.market.service.impl;

import org.springframework.stereotype.Service;
import org.trade.market.service.IKlineService;
import org.trade.market.vo.SaveKlineVO;
import java.math.BigDecimal;
import java.util.List;

/** 实时分钟柱与历史修复共用同一事务写入口。 */
@Service
public class KlineServiceImpl implements IKlineService {
    private final KlineWriter writer;

    public KlineServiceImpl(KlineWriter writer) { this.writer = writer; }

    @Override
    public void mergeTicks(String symbol, SaveKlineVO ticks) {
        writer.mergeTicks(symbol, ticks);
    }

    @Override
    public void updateAllKline(String symbol, Long timestamp, BigDecimal high, BigDecimal open,
                               BigDecimal low, BigDecimal close) {
        writer.write(symbol, List.of(new SaveKlineVO(timestamp, open, high, low, close)), false);
    }
}
