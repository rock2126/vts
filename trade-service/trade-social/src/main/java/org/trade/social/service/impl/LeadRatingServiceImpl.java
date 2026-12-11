package org.trade.social.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.trade.social.entity.LeadEntity;
import org.trade.social.entity.LeadOrdersEntity;
import org.trade.social.entity.LeadRatingEntity;
import org.trade.social.entity.TradeAccountEarningEntity;
import org.trade.social.mapper.LeadRatingMapper;
import org.trade.social.service.ILeadOrdersService;
import org.trade.social.service.ILeadRatingService;
import org.trade.social.service.ILeadService;
import org.trade.social.service.ITradeAccountEarningService;
import org.trade.social.vo.detail.LeadKeyMetricsVO;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

/**
 * 带单人评级统计 服务实现
 * 从 follow_trade_account_earning 的每日净值数据计算：
 *   - 分期收益率 (近一周/月/季度/半年/年)
 *   - 夏普比率、恢复系数、收益波动率、最大回撤
 */
@Slf4j
@Service
public class LeadRatingServiceImpl extends ServiceImpl<LeadRatingMapper, LeadRatingEntity> implements ILeadRatingService {

    private static final int SCALE = 4;

    @Autowired
    private ILeadService leadService;

    @Autowired
    private ITradeAccountEarningService tradeAccountEarningService;

    @Autowired
    private ILeadOrdersService leadOrdersService;

    @Override
    public LeadKeyMetricsVO getKeyMetrics(Long leadId) {
        QueryWrapper<LeadRatingEntity> qw = new QueryWrapper<>();
        qw.eq("lead_id", leadId).orderByDesc("rating_date").last("LIMIT 1");
        LeadRatingEntity entity = getOne(qw);
        if (entity == null) {
            LeadKeyMetricsVO zero = new LeadKeyMetricsVO();
            zero.setTotalReturn(BigDecimal.ZERO);
            zero.setReturnWeek(BigDecimal.ZERO);
            zero.setReturnMonth(BigDecimal.ZERO);
            zero.setReturnQuarter(BigDecimal.ZERO);
            zero.setReturnHalfYear(BigDecimal.ZERO);
            zero.setReturnYear(BigDecimal.ZERO);
            zero.setMaxDrawdown(BigDecimal.ZERO);
            zero.setSharpeRatio(BigDecimal.ZERO);
            zero.setRecoveryFactor(BigDecimal.ZERO);
            zero.setVolatility(BigDecimal.ZERO);
            zero.setWinRate(BigDecimal.ZERO);
            return zero;
        }
        LeadKeyMetricsVO vo = new LeadKeyMetricsVO();
        vo.setTotalReturn(entity.getTotalReturn() != null ? entity.getTotalReturn() : BigDecimal.ZERO);
        vo.setReturnWeek(entity.getReturnWeek() != null ? entity.getReturnWeek() : BigDecimal.ZERO);
        vo.setReturnMonth(entity.getReturnMonth() != null ? entity.getReturnMonth() : BigDecimal.ZERO);
        vo.setReturnQuarter(entity.getReturnQuarter() != null ? entity.getReturnQuarter() : BigDecimal.ZERO);
        vo.setReturnHalfYear(entity.getReturnHalfYear() != null ? entity.getReturnHalfYear() : BigDecimal.ZERO);
        vo.setReturnYear(entity.getReturnYear() != null ? entity.getReturnYear() : BigDecimal.ZERO);
        vo.setMaxDrawdown(entity.getMaxDrawdown() != null ? entity.getMaxDrawdown() : BigDecimal.ZERO);
        vo.setSharpeRatio(entity.getSharpeRatio() != null ? entity.getSharpeRatio() : BigDecimal.ZERO);
        vo.setRecoveryFactor(entity.getRecoveryFactor() != null ? entity.getRecoveryFactor() : BigDecimal.ZERO);
        vo.setVolatility(entity.getVolatility() != null ? entity.getVolatility() : BigDecimal.ZERO);
        vo.setWinRate(entity.getWinRate() != null ? entity.getWinRate() : BigDecimal.ZERO);
        return vo;
    }

    @Override
    public void computeAndSaveAllRatings() {
        List<LeadEntity> leads = leadService.list();
        for (LeadEntity lead : leads) {
            try {
                computeAndSaveRating(lead);
            } catch (Exception e) {
                log.error("[LeadRating] compute failed for leadId={}, tradeAccountId={}", lead.getId(), lead.getTradeAccountId(), e);
            }
        }
    }

    // ──────────────────────────────────────────────
    //  Core computation for a single lead
    // ──────────────────────────────────────────────
    private void computeAndSaveRating(LeadEntity lead) {
        Long leadId = lead.getId();
        Long tradeAccountId = lead.getTradeAccountId();

        // 1. 获取全部每日净值记录，按日期升序
        List<TradeAccountEarningEntity> dailyRecords = tradeAccountEarningService.list(
            new QueryWrapper<TradeAccountEarningEntity>()
                .eq("trade_account_id", tradeAccountId)
                .orderByAsc("date")
        );
        if (CollectionUtils.isEmpty(dailyRecords)) {
            return;
        }

        // netValues: 每日净值（累计，从1.0开始）
        double[] netValues = dailyRecords.stream()
            .mapToDouble(r -> r.getNetValue() != null ? r.getNetValue().doubleValue() : 1.0)
            .toArray();
        int n = netValues.length;

        // 2. 总收益率 = (最新净值 - 1) × 100
        double lastNetValue = netValues[n - 1];
        BigDecimal totalReturn = bd((lastNetValue - 1.0) * 100);

        // 3. 分期收益率：net_value[today] / net_value[today-N] - 1
        LocalDate today = dailyRecords.get(n - 1).getDate();
        BigDecimal returnWeek     = calcPeriodReturn(dailyRecords, today, 7);
        BigDecimal returnMonth    = calcPeriodReturn(dailyRecords, today, 30);
        BigDecimal returnQuarter  = calcPeriodReturn(dailyRecords, today, 90);
        BigDecimal returnHalfYear = calcPeriodReturn(dailyRecords, today, 180);
        BigDecimal returnYear     = calcPeriodReturn(dailyRecords, today, 365);

        // 4. 最大回撤（从净值曲线 peak-to-trough）
        double maxDD = 0.0;
        double maxDDAmount = 0.0;
        double peak = netValues[0];
        for (double v : netValues) {
            if (v > peak) peak = v;
            if (peak > 0) {
                double dd = (peak - v) / peak * 100;
                if (dd > maxDD) {
                    maxDD = dd;
                    maxDDAmount = peak - v;
                }
            }
        }
        BigDecimal maxDrawdown = bd(maxDD);

        // 5. 日收益率数组 r[i] = netValue[i] / netValue[i-1] - 1
        double[] dailyReturns = new double[n - 1];
        for (int i = 1; i < n; i++) {
            dailyReturns[i - 1] = netValues[i - 1] > 0 ? (netValues[i] / netValues[i - 1] - 1.0) : 0.0;
        }

        // 6. 夏普比率 & 波动率
        BigDecimal sharpe = BigDecimal.ZERO;
        BigDecimal volatility = BigDecimal.ZERO;
        if (dailyReturns.length > 1) {
            double mean = mean(dailyReturns);
            double stdDev = stdDev(dailyReturns, mean);
            volatility = bd(stdDev * Math.sqrt(252) * 100);
            if (stdDev > 0) {
                sharpe = bd(mean / stdDev * Math.sqrt(252));
            }
        }

        // 7. 恢复系数 = 总利润 / 最大回撤绝对金额
        BigDecimal recoveryFactor = BigDecimal.ZERO;
        if (maxDDAmount > 0 && n > 0) {
            double totalProfit = netValues[n - 1] - netValues[0];
            if (totalProfit > 0) {
                recoveryFactor = bd(totalProfit / maxDDAmount);
            }
        }

        // 8. 胜率（从 follow_lead_orders 历史订单计算）
        BigDecimal winRate = calcWinRate(leadId);

        // 9. Upsert
        QueryWrapper<LeadRatingEntity> qw = new QueryWrapper<LeadRatingEntity>()
            .eq("lead_id", leadId).eq("rating_date", today);
        LeadRatingEntity entity = getOne(qw);
        if (entity == null) {
            entity = new LeadRatingEntity();
            entity.setLeadId(leadId);
            entity.setTradeAccountId(tradeAccountId);
            entity.setRatingDate(today);
            entity.setCreateTime(LocalDateTime.now());
        }
        entity.setTotalReturn(totalReturn);
        entity.setReturnWeek(returnWeek);
        entity.setReturnMonth(returnMonth);
        entity.setReturnQuarter(returnQuarter);
        entity.setReturnHalfYear(returnHalfYear);
        entity.setReturnYear(returnYear);
        entity.setMaxDrawdown(maxDrawdown);
        entity.setSharpeRatio(sharpe);
        entity.setRecoveryFactor(recoveryFactor);
        entity.setVolatility(volatility);
        entity.setWinRate(winRate);
        entity.setUpdateTime(LocalDateTime.now());
        saveOrUpdate(entity);

        log.info("[LeadRating] leadId={} totalReturn={}% sharpe={} maxDD={}% volatility={}%",
            leadId, totalReturn, sharpe, maxDrawdown, volatility);
    }

    /**
     * 计算近 N 天收益率：(endNetValue / startNetValue - 1) × 100
     */
    private BigDecimal calcPeriodReturn(List<TradeAccountEarningEntity> records, LocalDate today, int days) {
        LocalDate cutoff = today.minusDays(days);
        // 找切分点前最近一条记录
        TradeAccountEarningEntity startRecord = records.stream()
            .filter(r -> !r.getDate().isAfter(cutoff))
            .max(Comparator.comparing(TradeAccountEarningEntity::getDate))
            .orElse(null);
        TradeAccountEarningEntity endRecord = records.stream()
            .max(Comparator.comparing(TradeAccountEarningEntity::getDate))
            .orElse(null);
        if (startRecord == null || endRecord == null) {
            return BigDecimal.ZERO;
        }
        double startNV = startRecord.getNetValue() != null ? startRecord.getNetValue().doubleValue() : 1.0;
        double endNV = endRecord.getNetValue() != null ? endRecord.getNetValue().doubleValue() : 1.0;
        if (startNV <= 0) return BigDecimal.ZERO;
        return bd((endNV / startNV - 1.0) * 100);
    }

    /**
     * 计算带单人历史胜率（全时段）
     */
    private BigDecimal calcWinRate(Long leadId) {
        List<LeadOrdersEntity> orders = leadOrdersService.listProfit(leadId, null, null);
        if (CollectionUtils.isEmpty(orders)) return BigDecimal.ZERO;
        long win = orders.stream().filter(o -> o.getProfit() != null && o.getProfit().compareTo(BigDecimal.ZERO) > 0).count();
        return bd((double) win / orders.size() * 100);
    }

    private static double mean(double[] arr) {
        double sum = 0;
        for (double v : arr) sum += v;
        return sum / arr.length;
    }

    private static double stdDev(double[] arr, double mean) {
        double variance = 0;
        for (double v : arr) variance += (v - mean) * (v - mean);
        return Math.sqrt(variance / arr.length);
    }

    private static BigDecimal bd(double v) {
        return BigDecimal.valueOf(v).setScale(SCALE, RoundingMode.HALF_UP);
    }
}
