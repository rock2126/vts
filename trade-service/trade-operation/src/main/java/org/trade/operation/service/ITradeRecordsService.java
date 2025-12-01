package org.trade.operation.service;


import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import org.trade.operation.vo.TradeRecordsVO;

import java.util.Map;

public interface ITradeRecordsService extends IService<TradeRecordsVO> {

	/**
	 * 当前委托
	 * @param page
	 * @param map
	 * @return
	 */
	IPage<TradeRecordsVO> findRecordsByPage(IPage<TradeRecordsVO> page, Map map);
}
