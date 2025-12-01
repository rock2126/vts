
package org.trade.agent.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.trade.agent.context.BaseRecord;
import org.trade.agent.context.BaseRecordVO;
import org.trade.agent.entity.AgentTradeRecordsEntity;
import org.trade.agent.vo.TradeRecordsVO;
import org.trade.agent.excel.TradeRecordsExcel;
import org.trade.agent.mapper.TradeRecordsMapper;
import org.trade.agent.service.ITradeRecordsService;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 交易记录表 服务实现类
 *
 * @author BladeX
 * @since 2025-04-09
 */
@Service
@Slf4j
public class TradeRecordsServiceImpl extends ServiceImpl<TradeRecordsMapper, AgentTradeRecordsEntity> implements ITradeRecordsService {

	@Override
	public IPage<TradeRecordsVO> selectTradeRecordsPage(IPage<TradeRecordsVO> page, TradeRecordsVO tradeRecords) {
		return page.setRecords(baseMapper.selectTradeRecordsPage(page, tradeRecords));
	}


	@Override
	public List<TradeRecordsExcel> exportTradeRecords(Wrapper<AgentTradeRecordsEntity> queryWrapper) {
		List<TradeRecordsExcel> tradeRecordsList = baseMapper.exportTradeRecords(queryWrapper);
		//tradeRecordsList.forEach(tradeRecords -> {
		//	tradeRecords.setTypeName(DictCache.getValue(DictEnum.YES_NO, TradeRecords.getType()));
		//});
		return tradeRecordsList;
	}

	@Override
	public BaseRecordVO getUserTradeCount(List<Long> userIds, LocalDateTime startTime, LocalDateTime endTime) {
		return baseMapper.selectTradeRecordsCount(userIds,startTime,endTime);
	}

}
