package org.trade.operation.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.trade.operation.dto.HedgeReportQueryDTO;
import org.trade.operation.entity.TradeOrdersEntity;
import org.trade.operation.mapper.TradeOrdersMapper;
import org.trade.operation.service.IHedgeReportService;
import org.trade.operation.vo.HedgeReportVO;

import java.util.HashMap;
import java.util.Map;

/**
 * A-Book 对冲报表服务实现
 */
@Service
public class HedgeReportServiceImpl implements IHedgeReportService {

	@Autowired
	private TradeOrdersMapper tradeOrdersMapper;

	@Override
	public IPage<HedgeReportVO> hedgeReportPage(IPage<HedgeReportVO> page, HedgeReportQueryDTO dto) {
		Map<String, Object> map = new HashMap<>();
		map.put("symbol", dto.getSymbol());
		map.put("lpName", dto.getLpName());
		map.put("hedgeStatus", dto.getHedgeStatus());
		map.put("startDate", dto.getStartDate());
		map.put("endDate", dto.getEndDate());

		IPage<TradeOrdersEntity> entityPage = new Page<>(page.getCurrent(), page.getSize());
		entityPage.setRecords(tradeOrdersMapper.hedgeReportPage(entityPage, map));

		return entityPage.convert(entity -> {
			HedgeReportVO vo = new HedgeReportVO();
			vo.setId(entity.getId());
			vo.setClientId(entity.getClientId());
			vo.setName(entity.getName());
			vo.setGroupName(entity.getGroupName());
			vo.setSymbol(entity.getSymbol());
			vo.setBuySell(entity.getBuySell());
			vo.setType(entity.getType());
			vo.setOrderVolume(entity.getOrderVolume());
			vo.setTradePrice(entity.getTradePrice());
			vo.setLpOrderId(entity.getLpOrderId());
			vo.setLpName(entity.getLpName());
			vo.setHedgeStatus(entity.getHedgeStatus());
			vo.setLpExecPrice(entity.getLpExecPrice());
			vo.setLpResponse(entity.getLpResponse());
			vo.setCreateTime(entity.getCreateTime());
			return vo;
		});
	}
}
