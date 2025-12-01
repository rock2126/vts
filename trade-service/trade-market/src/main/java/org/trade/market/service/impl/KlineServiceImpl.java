package org.trade.market.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.trade.market.enums.KlineTypeEnum;
import org.trade.market.service.IKlineService;
import org.trade.market.service.ISymbolKlineService;
import org.trade.market.utils.KlineUtil;
import org.trade.market.vo.SaveKlineVO;

import java.math.BigDecimal;

/**
 * K线处理 服务类
 */
@Slf4j
@Service
public class KlineServiceImpl implements IKlineService {

	@Autowired
	private ISymbolKlineService symbolKlineService;

	/**
	 * 更新全部K线数据
	 * @param symbol
	 * @param timestamp
	 * @param high
	 * @param open
	 * @param low
	 * @param close
	 */
	@Override
	public void updateAllKline(String symbol, Long timestamp, BigDecimal high, BigDecimal open, BigDecimal low, BigDecimal close) {
		updateMin1Kline(symbol, timestamp, high, open, low, close);
		updateMin5Kline(symbol, timestamp, high, open, low, close);
		updateMin15Kline(symbol, timestamp, high, open, low, close);
		updateMin30Kline(symbol, timestamp, high, open, low, close);
		updateMin60Kline(symbol, timestamp, high, open, low, close);
		updateHour4Kline(symbol, timestamp, high, open, low, close);
		updateDay1Kline(symbol, timestamp, high, open, low, close);
		updateWeek1Kline(symbol, timestamp, high, open, low, close);
		updateMon1Kline(symbol, timestamp, high, open, low, close);
	}

	/** 更新 MIN1 K线 */
	private void updateMin1Kline(String symbol, Long timestamp, BigDecimal high, BigDecimal open, BigDecimal low, BigDecimal close){
		SaveKlineVO saveKline = new SaveKlineVO(timestamp, open, high, low, close);
		symbolKlineService.saveOrUpdateRecordKline(symbol, KlineTypeEnum.MIN1.getCode(), saveKline);
	}

	/** 更新 MIN5 K线 */
	private void updateMin5Kline(String symbol, Long timestamp, BigDecimal high, BigDecimal open, BigDecimal low, BigDecimal close){
		// 获取当前时间所在的5分钟时间戳
		long timestampMin5 = KlineUtil.convertKlineTypeTime(timestamp, KlineTypeEnum.MIN5.getCode());
		// 更新K线
		SaveKlineVO saveKline = new SaveKlineVO(timestampMin5, open, high, low, close);
		symbolKlineService.saveOrUpdateRecordKline(symbol, KlineTypeEnum.MIN5.getCode(), saveKline);
	}

	/** 更新 MIN15 K线 */
	private void updateMin15Kline(String symbol, Long timestamp, BigDecimal high, BigDecimal open, BigDecimal low, BigDecimal close){
		// 获取当前时间所在的15分钟时间戳
		long timestampMin15 = KlineUtil.convertKlineTypeTime(timestamp, KlineTypeEnum.MIN15.getCode());
		// 更新K线
		SaveKlineVO saveKline = new SaveKlineVO(timestampMin15, open, high, low, close);
		symbolKlineService.saveOrUpdateRecordKline(symbol, KlineTypeEnum.MIN15.getCode(), saveKline);
	}

	/** 更新 MIN30 K线 */
	private void updateMin30Kline(String symbol, Long timestamp, BigDecimal high, BigDecimal open, BigDecimal low, BigDecimal close){
		// 获取当前时间所在的30分钟时间戳
		long timestampMin30 = KlineUtil.convertKlineTypeTime(timestamp, KlineTypeEnum.MIN30.getCode());
		// 更新K线
		SaveKlineVO saveKline = new SaveKlineVO(timestampMin30, open, high, low, close);
		symbolKlineService.saveOrUpdateRecordKline(symbol, KlineTypeEnum.MIN30.getCode(), saveKline);
	}

	/** 更新 MIN60 K线 */
	private void updateMin60Kline(String symbol, Long timestamp, BigDecimal high, BigDecimal open, BigDecimal low, BigDecimal close){
		// 获取当前时间所在的60分钟时间戳
		long timestampMin60 = KlineUtil.convertKlineTypeTime(timestamp, KlineTypeEnum.MIN60.getCode());
		// 更新K线
		SaveKlineVO saveKline = new SaveKlineVO(timestampMin60, open, high, low, close);
		symbolKlineService.saveOrUpdateRecordKline(symbol, KlineTypeEnum.MIN60.getCode(), saveKline);
	}

	/** 更新 HOUR4 K线 */
	private void updateHour4Kline(String symbol, Long timestamp, BigDecimal high, BigDecimal open, BigDecimal low, BigDecimal close){
		// 获取当前时间所在的4小时时间戳
		long timestampHour4 = KlineUtil.convertKlineTypeTime(timestamp, KlineTypeEnum.HOUR4.getCode());
		// 更新K线
		SaveKlineVO saveKline = new SaveKlineVO(timestampHour4, open, high, low, close);
		symbolKlineService.saveOrUpdateRecordKline(symbol, KlineTypeEnum.HOUR4.getCode(), saveKline);
	}

	/** 更新 DAY1 K线 */
	private void updateDay1Kline(String symbol, Long timestamp, BigDecimal high, BigDecimal open, BigDecimal low, BigDecimal close){
		// 获取当前时间所在的1天时间戳
		long timestampDay1 = KlineUtil.convertKlineTypeTime(timestamp, KlineTypeEnum.DAY1.getCode());
		// 更新K线
		SaveKlineVO saveKline = new SaveKlineVO(timestampDay1, open, high, low, close);
		symbolKlineService.saveOrUpdateRecordKline(symbol, KlineTypeEnum.DAY1.getCode(), saveKline);
	}

	/** 更新 WEEK1 K线 */
	private void updateWeek1Kline(String symbol, Long timestamp, BigDecimal high, BigDecimal open, BigDecimal low, BigDecimal close){
		// 获取当前时间所在的1周时间戳
		long timestampWeek1 = KlineUtil.convertKlineTypeTime(timestamp, KlineTypeEnum.WEEK1.getCode());
		// 更新K线
		SaveKlineVO saveKline = new SaveKlineVO(timestampWeek1, open, high, low, close);
		symbolKlineService.saveOrUpdateRecordKline(symbol, KlineTypeEnum.WEEK1.getCode(), saveKline);
	}

	/** 更新 MON1 K线 */
	private void updateMon1Kline(String symbol, Long timestamp, BigDecimal high, BigDecimal open, BigDecimal low, BigDecimal close){
		long timestampMon1 = KlineUtil.convertKlineTypeTime(timestamp, KlineTypeEnum.MON1.getCode());
		// 更新K线
		SaveKlineVO saveKline = new SaveKlineVO(timestampMon1, open, high, low, close);
		symbolKlineService.saveOrUpdateRecordKline(symbol, KlineTypeEnum.MON1.getCode(), saveKline);
	}
}
