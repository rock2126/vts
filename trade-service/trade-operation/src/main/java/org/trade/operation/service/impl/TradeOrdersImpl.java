package org.trade.operation.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.core.tool.api.R;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.trade.operation.entity.OperationActiveUserReportMonthEntity;
import org.trade.operation.entity.TradeOrdersEntity;
import org.trade.operation.mapper.OperationActiveUserReportMonthMapper;
import org.trade.operation.mapper.TradeOrdersMapper;
import org.trade.operation.mapper.TradeRecordsMapper;
import org.trade.operation.service.ITradeOrdersService;
import org.trade.operation.vo.ActiveUsersTableVO;
import org.trade.operation.vo.RradingVolumeVO;
import org.trade.payment.dto.DwReportReqDTO;
import org.trade.payment.feign.IPaymentOrderClient;
import org.trade.payment.vo.DwReportVO;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Created by lwb on 2024/8/30.
 */
@Service
public class TradeOrdersImpl extends ServiceImpl<TradeOrdersMapper, TradeOrdersEntity> implements ITradeOrdersService {

	@Autowired
	private IPaymentOrderClient paymentOrderClient;

	@Autowired
	private TradeRecordsMapper recordsMapper;

	@Autowired
	private OperationActiveUserReportMonthMapper operationActiveUserReportMonthMapper;

	@Override
	public IPage<TradeOrdersEntity> currentOrder(IPage<TradeOrdersEntity> page, Map map) {
		return page.setRecords(super.baseMapper.currentOrder(page, map));
	}

	@Override
	public IPage<TradeOrdersEntity> historyOrder(IPage<TradeOrdersEntity> page, Map map) {
		return page.setRecords(super.baseMapper.historyOrder(page, map));
	}

	@Override
	public IPage<TradeOrdersEntity> allOrder(IPage<TradeOrdersEntity> page, Map map) {
		return page.setRecords(super.baseMapper.allOrder(page, map));
	}

	@Override
	public List<ActiveUsersTableVO> getActiveUsersTable(DwReportReqDTO dwReportReqDTO) {
		List<ActiveUsersTableVO> activeUsersTableVOS = new ArrayList<>(10);
		//活跃用户表统计
		List<OperationActiveUserReportMonthEntity> operationActiveUserReportMonthEntities=operationActiveUserReportMonthMapper.getUserTableList(dwReportReqDTO);
		if(!CollectionUtils.isEmpty(operationActiveUserReportMonthEntities)){
			operationActiveUserReportMonthEntities.forEach(operationActiveUserReportMonthEntity -> {
				ActiveUsersTableVO tableVO = new ActiveUsersTableVO();
				BeanUtils.copyProperties(operationActiveUserReportMonthEntity, tableVO);
				activeUsersTableVOS.add(tableVO);
			});
		}
		return activeUsersTableVOS;
	}
}
