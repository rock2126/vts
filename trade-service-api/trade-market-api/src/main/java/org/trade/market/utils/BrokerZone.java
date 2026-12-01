package org.trade.market.utils;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.zone.ZoneOffsetTransition;
import java.time.zone.ZoneRules;
import java.time.zone.ZoneRulesProvider;
import java.util.ArrayList;
import java.util.NavigableMap;
import java.util.Set;
import java.util.TreeMap;

/** 纽约收盘制服务器在纽约 17:00 换日，按纽约夏令时切换 UTC+2/+3。普通 IANA 时区直接透传。 */
public final class BrokerZone extends ZoneRulesProvider {
    private static final String NEW_YORK_CLOSE = "Broker/NewYorkClose";
    private final ZoneRules rules;

    private BrokerZone() {
        ZoneRules ny = ZoneId.of("America/New_York").getRules();
        var transitions = new ArrayList<ZoneOffsetTransition>();
        // MT5 日历史的年份字段覆盖 1970 至 2097 年。
        Instant end = Instant.parse("2098-01-01T00:00:00Z");
        for (var t = ny.nextTransition(Instant.EPOCH); t != null && t.getInstant().isBefore(end);
                t = ny.nextTransition(t.getInstant())) {
            ZoneOffset before = serverOffset(t.getOffsetBefore());
            transitions.add(ZoneOffsetTransition.of(LocalDateTime.ofInstant(t.getInstant(), before),
                before, serverOffset(t.getOffsetAfter())));
        }
        ZoneOffset standard = serverOffset(ny.getOffset(Instant.EPOCH));
        rules = ZoneRules.of(standard, standard, java.util.List.of(), transitions, java.util.List.of());
    }

    private static ZoneOffset serverOffset(ZoneOffset eastern) {
        return ZoneOffset.ofTotalSeconds(eastern.getTotalSeconds() + 7 * 3600);
    }

    private static class Registered {
        static final ZoneId ZONE;
        static {
            registerProvider(new BrokerZone());
            ZONE = ZoneId.of(NEW_YORK_CLOSE);
        }
    }

    public static ZoneId resolve(String id) {
        return NEW_YORK_CLOSE.equals(id) ? Registered.ZONE : ZoneId.of(id);
    }

    @Override protected Set<String> provideZoneIds() { return Set.of(NEW_YORK_CLOSE); }
    @Override protected ZoneRules provideRules(String id, boolean forCaching) { return rules; }
    @Override protected NavigableMap<String, ZoneRules> provideVersions(String id) {
        var versions = new TreeMap<String, ZoneRules>();
        versions.put("1", rules);
        return versions;
    }
}
