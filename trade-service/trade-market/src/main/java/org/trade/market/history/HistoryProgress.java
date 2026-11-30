package org.trade.market.history;
import lombok.Data;
@Data
public class HistoryProgress {
    private String symbol;
    private String sourceIdentity;
    private String calendarZone;
    private long anchor;
    private long startTime;
    private long backwardCursor;
    private long forwardCursor;
}
