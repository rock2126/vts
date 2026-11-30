package org.trade.core.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.trade.core.entity.BagOrderEntity;
import org.trade.core.enums.BagOrderStatus;

import java.math.BigDecimal;
import java.sql.Date;
import java.time.LocalDate;

/** The daily ledger and the position accrual commit together. Redis is refreshed after commit. */
@Service
public class InventoryFeeSettlementService {
    private final JdbcTemplate jdbc;

    public InventoryFeeSettlementService(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    @Transactional(rollbackFor = Exception.class)
    public boolean record(BagOrderEntity snapshot, LocalDate date, String currency,
                          BigDecimal nativeFees, BigDecimal usdFees) {
        var rows = jdbc.queryForList("SELECT status, order_volume, start_price FROM trade_bag_order WHERE id=? FOR UPDATE", snapshot.getId());
        if (rows.isEmpty() || !BagOrderStatus.BAG.getCode().equals(rows.get(0).get("status"))) return false;
        if (jdbc.queryForObject("SELECT COUNT(*) FROM trade_inventory_fee_settlement WHERE bag_order_id=? AND settlement_date=?",
                Integer.class, snapshot.getId(), Date.valueOf(date)) > 0) return false;
        var current = rows.get(0);
        if (((BigDecimal) current.get("order_volume")).compareTo(snapshot.getOrderVolume()) != 0 ||
            ((BigDecimal) current.get("start_price")).compareTo(snapshot.getStartPrice()) != 0) {
            throw new IllegalStateException("Position changed during inventory fee calculation; retry required");
        }
        jdbc.update("INSERT INTO trade_inventory_fee_settlement (bag_order_id, settlement_date, currency, native_fees, usd_fees) VALUES (?, ?, ?, ?, ?)",
                snapshot.getId(), Date.valueOf(date), currency, nativeFees, usdFees);
        int updated = jdbc.update("UPDATE trade_bag_order SET interest_fees=COALESCE(interest_fees,0)+? WHERE id=?", usdFees, snapshot.getId());
        if (updated != 1) throw new IllegalStateException("Position accrual failed");
        return true;
    }
}
