package org.trade.core.job;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.trade.core.service.ITradeRecordsService;
import org.trade.core.vo.CollectTradeAmountVO;

import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;

/**
 * 每天晚上0点 统计月交易额
 */
@Slf4j
@Component
public class CollectMonthTradeAmountCron {

	@Autowired
	private ITradeRecordsService tradeRecordsService;

	/**
	 * 统计月交易额
	 */
	// TODO 注释关闭License授权
//	@Scheduled(cron = "1 0 0 * * ? ")	// 每天晚上0点
//	public void collectMonthTradeAmount(){
//		// 获取当前月开始时间
//		LocalDateTime firstMonth = LocalDateTime.now().with(TemporalAdjusters.firstDayOfMonth());
//		CollectTradeAmountVO collectTradeAmountVO = tradeRecordsService.collectTradeAmount(firstMonth, LocalDateTime.now());
//		if (collectTradeAmountVO != null) PlatformTradeAmountAop.platformMonthTradeAmount = collectTradeAmountVO.getTradeAmount();
//		log.info("月交易额: {}", collectTradeAmountVO.getTradeAmount().toPlainString());
//	}
}
