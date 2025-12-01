package org.trade.operation.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import org.trade.core.entity.TradeRecordsEntity;
import org.trade.operation.mapper.TradeRecordsMapper;
import org.trade.operation.service.ITradeRecordsService;
import org.trade.operation.vo.TradeRecordsVO;

import java.util.Map;

/**
 * Created by lwb on 2024/11/12.
 */
@Service
public class TradeRecordsServiceImpl extends ServiceImpl<TradeRecordsMapper, TradeRecordsVO> implements ITradeRecordsService {

	@Override
	public IPage<TradeRecordsVO> findRecordsByPage(IPage<TradeRecordsVO> page, Map map) {
		return page.setRecords(super.baseMapper.findRecordsByPage(page,map));
	}
}
