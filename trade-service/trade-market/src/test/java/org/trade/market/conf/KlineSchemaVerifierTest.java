package org.trade.market.conf;

import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import static org.junit.jupiter.api.Assertions.*;

class KlineSchemaVerifierTest {
    @Test void missingSchemaStopsStartupInsteadOfLosingEveryMinuteWrite() {
        var jdbc = new JdbcTemplate(new DriverManagerDataSource("jdbc:h2:mem:missingKlineSchema", "sa", ""));
        var failure = assertThrows(IllegalStateException.class, () -> new KlineSchemaVerifier(jdbc).verify());
        assertTrue(failure.getMessage().startsWith("KLINE_SCHEMA_NOT_READY"));
    }

    @Test void completeSchemaCanStartWithHistoryIngestionDisabled() {
        var jdbc = new JdbcTemplate(new DriverManagerDataSource("jdbc:h2:mem:completeKlineSchema;DB_CLOSE_DELAY=-1", "sa", ""));
        jdbc.execute("CREATE TABLE market_kline_history_progress(symbol VARCHAR,source_identity VARCHAR,calendar_zone VARCHAR,start_time BIGINT,anchor BIGINT,backward_cursor BIGINT,forward_cursor BIGINT)");
        jdbc.execute("CREATE TABLE market_symbol_kline(symbol VARCHAR,kline_type VARCHAR,kline_time BIGINT,history_source_identity VARCHAR,history_covered_until BIGINT,first_tick_ms BIGINT,last_tick_ms BIGINT,local_derived TINYINT)");
        jdbc.execute("CREATE TABLE market_kline_write_lock(symbol VARCHAR)");
        jdbc.execute("CREATE TABLE market_kline_archive_receipt(symbol VARCHAR,file_hour BIGINT,file_size BIGINT,modified_time BIGINT,closed_until BIGINT,checked_at BIGINT)");
        jdbc.execute("CREATE TABLE market_kline_rebuild_progress(symbol VARCHAR,backward_cursor BIGINT,forward_cursor BIGINT,next_recheck BIGINT)");
        assertDoesNotThrow(() -> new KlineSchemaVerifier(jdbc).verify());
        jdbc.update("INSERT INTO market_symbol_kline(symbol,kline_type,kline_time) VALUES('EURUSD','1week',1795996800000)");
        assertTrue(assertThrows(IllegalStateException.class, () -> new KlineSchemaVerifier(jdbc).verify())
            .getMessage().startsWith("KLINE_CALENDAR_MIGRATION_REQUIRED"));
    }
}
