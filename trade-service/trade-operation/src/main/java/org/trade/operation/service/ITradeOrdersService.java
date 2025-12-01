package org.trade.operation.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import org.apache.ibatis.annotations.Param;
import org.trade.operation.entity.TradeBagOrderEntity;
import org.trade.operation.entity.TradeOrdersEntity;
import org.trade.operation.vo.ActiveUsersTableVO;
import org.trade.payment.dto.DwReportReqDTO;

import java.util.List;
import java.util.Map;

public interface ITradeOrdersService extends IService<TradeOrdersEntity> {

	/**
	 * 当前委托
	 * @param page
	 * @param map
	 * @return
	 */
	IPage<TradeOrdersEntity> currentOrder(IPage<TradeOrdersEntity> page, Map map);

	/**
	 * 历史委托
	 * @param page
	 * @param map
	 * @return
	 */
	IPage<TradeOrdersEntity> historyOrder(IPage<TradeOrdersEntity> page, Map map);

	/**
	 * 查询所有委托单
	 * @param page
	 * @param map
	 * @return
	 */
	IPage<TradeOrdersEntity> allOrder(IPage<TradeOrdersEntity> page, Map map);

	List<ActiveUsersTableVO> getActiveUsersTable(DwReportReqDTO dwReportReqDTO);
}
