package org.trade.market.vo;

/** Stable FIX correlation for durable hedge legs, including reports replayed after restart. */
public final class HedgeLegId {
    private HedgeLegId() {}

    public static String encode(long id) { return "VH" + id; }

    public static Long decode(String value) {
        if (value == null || !value.startsWith("VH")) return null;
        try {
            long id = Long.parseLong(value.substring(2));
            return id > 0 && encode(id).equals(value) ? id : null;
        } catch (NumberFormatException ignored) {
            return null;
        }
    }
}
