package org.trade.core.service.cache;

import com.alibaba.fastjson2.JSON;
import org.junit.jupiter.api.Test;
import org.trade.core.entity.SymbolConfEntity;
import org.trade.core.vo.page.SymbolsPageVO;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SymbolConfigSnapshotTest {
    static SymbolsPageVO row(String symbol, long group) {
        var row = new SymbolsPageVO(); row.setId(10L); row.setSymbol(symbol); row.setAlias(symbol);
        row.setAccountGroupId(group); row.setSymbolDecimal(5);
        var conf = new SymbolConfEntity(); conf.setId(20L);
        conf.setSpreadConf("{\"type\":\"fixed\",\"fixed\":{\"buy\":10,\"sell\":10}}");
        row.setSymbolConf(conf); return row;
    }

    @Test void includesAllFourAccountGroupsRatherThanOnlyLazilyReadSymbols() {
        var rows = new ArrayList<SymbolsPageVO>();
        for (int i=0; i<36; i++) for (long group : List.of(1L,3L,4L,6L)) rows.add(row("symbol"+i,group));
        var snapshot = SymbolConfigSnapshot.from(rows);
        assertEquals(36, snapshot.symbols().size()); assertEquals(144, snapshot.groups().size());
        assertEquals(List.of(1L,3L,4L,6L), JSON.parseObject(snapshot.symbols().get("symbol0")).getList("accountGroupIds",Long.class));
        assertEquals(0, new BigDecimal("0.00001").compareTo(JSON.parseObject(snapshot.symbols().get("symbol0")).getBigDecimal("symbolDecimal")));
        assertTrue(snapshot.groups().containsKey("symbol0-1")); assertTrue(snapshot.groups().containsKey("symbol0-6"));
    }

    @Test void invalidLateRowCannotProducePartialSnapshot() {
        var bad = row("bad",6); bad.setSymbolConf(null);
        assertThrows(IllegalArgumentException.class, () -> SymbolConfigSnapshot.from(List.of(row("EURUSD",1),bad)));
        bad.setSymbolConf(new SymbolConfEntity()); bad.setSymbolDecimal(null);
        assertThrows(IllegalArgumentException.class, () -> SymbolConfigSnapshot.from(List.of(bad)));
    }

    @Test void collapsesEquivalentOverlappingRulesButRejectsConflictingRules() {
        var first=row("EURUSD",1); var second=row("EURUSD",1);
        assertEquals(1,SymbolConfigSnapshot.from(List.of(first,second)).groups().size());
        second.getSymbolConf().setSpreadConf("{\"type\":\"fixed\",\"fixed\":{\"buy\":20,\"sell\":20}}");
        assertThrows(IllegalArgumentException.class, () -> SymbolConfigSnapshot.from(List.of(first,second)));
    }
}
