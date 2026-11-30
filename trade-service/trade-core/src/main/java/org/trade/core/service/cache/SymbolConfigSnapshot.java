package org.trade.core.service.cache;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import org.springframework.util.Assert;
import org.trade.core.vo.page.SymbolsPageVO;

import java.math.BigDecimal;
import java.util.*;

/** Fully validate and assemble a snapshot before touching the live quotation caches. */
public record SymbolConfigSnapshot(Map<String, String> symbols, Map<String, String> groups) {
    public SymbolConfigSnapshot {
        symbols = Map.copyOf(symbols);
        groups = Map.copyOf(groups);
    }

    public static SymbolConfigSnapshot from(List<SymbolsPageVO> rows) {
        Assert.notNull(rows, "交易品种配置查询未返回结果");
        Map<String, JSONObject> symbols = new LinkedHashMap<>();
        Map<String, Set<Long>> memberships = new LinkedHashMap<>();
        Map<String, String> groups = new LinkedHashMap<>();
        for (SymbolsPageVO row : rows) {
            Assert.hasText(row.getSymbol(), "交易品种名称为空");
            Assert.notNull(row.getAccountGroupId(), "交易品种账户组为空: " + row.getSymbol());
            Assert.notNull(row.getSymbolConf(), "交易品种配置缺失: " + row.getSymbol());
            Assert.isTrue(row.getSymbolDecimal() != null && row.getSymbolDecimal() >= 0 && row.getSymbolDecimal() <= 18,
                "交易品种价格精度无效: " + row.getSymbol());
            String field = row.getSymbol() + "-" + row.getAccountGroupId();
            String value = JSON.toJSONString(row.getSymbolConf());
            String previous = groups.putIfAbsent(field, value);
            Assert.isTrue(previous == null || previous.equals(value), "同一账户组存在冲突的品种配置: " + field);
            JSONObject symbol = new JSONObject();
            symbol.put("id", row.getId());
            symbol.put("alias", row.getAlias());
            symbol.put("symbolDecimal", BigDecimal.ONE.scaleByPowerOfTen(-row.getSymbolDecimal()));
            symbol.put("tradeTimeConf", row.getSymbolConf().getTradeTimeConf());
            symbol.put("quotationDelay", row.getSymbolConf().getQuotationDelay());
            symbol.put("quotationConf", row.getSymbolConf().getQuotationConf());
            symbols.put(row.getSymbol(), symbol);
            memberships.computeIfAbsent(row.getSymbol(), ignored -> new TreeSet<>()).add(row.getAccountGroupId());
        }
        Map<String, String> serialized = new LinkedHashMap<>();
        symbols.forEach((name, symbol) -> {
            symbol.put("accountGroupIds", memberships.get(name));
            serialized.put(name, symbol.toJSONString());
        });
        return new SymbolConfigSnapshot(serialized, groups);
    }
}
