package org.springblade.common.constant;

/** RabbitMQ contract for transient market data broadcast to every WS instance. */
public final class MarketQuoteMq {
    public static final String EXCHANGE = "${trade.market.rabbit.exchange:${spring.profiles.active:default}.market.quotes}";
    public static final String PRICE = "symbol";
    public static final String DEPTH = "depth";
    public static final int TTL_MS = 5000;
    public static final int MAX_QUEUE_LENGTH = 10000;

    private MarketQuoteMq() { }
}
