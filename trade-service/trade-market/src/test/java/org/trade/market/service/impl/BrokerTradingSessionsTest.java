package org.trade.market.service.impl;

import com.alibaba.fastjson.JSONObject;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.trade.core.utils.TradeValidateUtils;
import static org.junit.jupiter.api.Assertions.*;

class BrokerTradingSessionsTest {
    @Test
    void stockOpeningFollowsNewYorkAndTradingCanStartAfterQuotes() {
        JSONObject conf = JSONObject.parseObject("{\"MONDAY\":{\"timeZone\":\"America/New_York\",\"isAlone\":true,"
            + "\"price\":[{\"start\":570,\"end\":960}],\"trade\":[{\"start\":571,\"end\":960}]}}");
        for (String start : new String[]{"2026-07-06T13:30:00Z", "2026-11-30T14:30:00Z"}) {
            Instant open = Instant.parse(start);
            assertFalse(TradeValidateUtils.sessionOpen(conf, true, open.minusSeconds(1)));
            assertTrue(TradeValidateUtils.sessionOpen(conf, true, open));
            assertFalse(TradeValidateUtils.sessionOpen(conf, false, open));
            assertTrue(TradeValidateUtils.sessionOpen(conf, false, open.plusSeconds(60)));
            assertFalse(TradeValidateUtils.sessionOpen(conf, true, open.plusSeconds(390 * 60)));
        }
    }
}
