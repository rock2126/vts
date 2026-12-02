package org.trade.market.util;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.stream.Collectors;

public final class QuoteSourceSymbolPaths {
    private QuoteSourceSymbolPaths() { }

    public static String normalize(String paths) {
        if (paths == null) return null;
        return Arrays.stream(paths.split(",")).map(String::trim).filter(path -> !path.isEmpty())
            .map(path -> path.startsWith("Index/") ? "Indices/" + path.substring("Index/".length()) : path)
            .collect(Collectors.toCollection(LinkedHashSet::new)).stream().collect(Collectors.joining(","));
    }
}
