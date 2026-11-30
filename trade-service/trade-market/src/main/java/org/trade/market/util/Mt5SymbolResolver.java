package org.trade.market.util;

import java.util.*;
import java.util.regex.Pattern;

/** 按当前MT5服务器的合约目录匹配平台名称；不依赖券商品牌或行情源编码。 */
public final class Mt5SymbolResolver {
    private static final Map<String, List<String>> ALIASES = Map.ofEntries(
        Map.entry("BTC", List.of("BTCUSD")), Map.entry("ETH", List.of("ETHUSD")),
        Map.entry("SOL", List.of("SOLUSD")), Map.entry("LTC", List.of("LTCUSD")),
        Map.entry("DOGE", List.of("DOGEUSD", "DOGUSD")),
        Map.entry("USOIL", List.of("USOUSD", "WTI", "WTIUSD")),
        Map.entry("UKOIL", List.of("UKOUSD", "BRENT", "BRENTUSD")),
        Map.entry("US30", List.of("DJ30")), Map.entry("US500", List.of("SP500")),
        Map.entry("JPN225", List.of("Nikkei225")), Map.entry("CHA50", List.of("CHINA50")));

    private Mt5SymbolResolver() {}

    /**
     * 显式配置优先，未配置时才匹配常见别名和已知账户后缀；多个候选时返回null，交由手动配置。
     * 只返回服务器目录中存在的完整名称，避免将BTCUSD误订阅到BTCUSDT等不同合约。
     */
    public static String resolve(String platform, String configured, boolean explicit, Collection<String> catalog) {
        if (catalog == null || catalog.isEmpty()) return configured; // 合约目录尚未同步时保留配置，连接完成后重新匹配。
        Set<String> exact = matches(configured, catalog, false);
        if (exact.size() == 1) return exact.iterator().next();
        if (explicit || exact.size() > 1) return null;
        Set<String> bases = new LinkedHashSet<>();
        bases.add(configured);
        bases.add(platform);
        bases.addAll(ALIASES.getOrDefault(platform.toUpperCase(Locale.ROOT), List.of()));
        Set<String> alternatives = new LinkedHashSet<>();
        for (String base : bases) alternatives.addAll(matches(base, catalog, false));
        if (!alternatives.isEmpty()) return alternatives.size() == 1 ? alternatives.iterator().next() : null;
        for (String base : bases) alternatives.addAll(matches(base, catalog, true));
        return alternatives.size() == 1 ? alternatives.iterator().next() : null;
    }

    private static Set<String> matches(String base, Collection<String> catalog, boolean suffix) {
        Set<String> result = new LinkedHashSet<>();
        if (base == null || base.isBlank()) return result;
        Pattern pattern = suffix ? Pattern.compile("^" + Pattern.quote(base) + "(?:[._-](?:a|b|m|c|r|raw|pro|ecn|stp|std|micro|cent)|#|m)$", Pattern.CASE_INSENSITIVE) : null;
        for (String name : catalog) {
            if (name != null && (suffix ? pattern.matcher(name).matches() : name.equalsIgnoreCase(base))) result.add(name);
        }
        return result;
    }
}
