package org.trade.operation.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.apache.ibatis.annotations.Param;
import org.trade.operation.entity.OperationActiveUserReportMonthEntity;
import org.trade.operation.entity.TradeOrdersEntity;

import java.util.List;
import java.util.Map;

public interface TradeOrdersMapper extends BaseMapper<TradeOrdersEntity> {

	/**
	 * 当前委托
	 * @param page
	 * @param map
	 * @return
	 */
	List<TradeOrdersEntity> currentOrder(@Param("page") IPage page, @Param("map") Map map);

	/**
	 * 历史委托
	 * @param page
	 * @param map
	 * @return
	 */
	List<TradeOrdersEntity> historyOrder(@Param("page") IPage page, @Param("map") Map map);

	/**
	 * 所有委托
	 * @param page
	 * @param map
	 * @return
	 */
	List<TradeOrdersEntity> allOrder(@Param("page") IPage page, @Param("map") Map map);


	/**
	 * @param currentMonth
	 * @return
	 */
	List<OperationActiveUserReportMonthEntity> getActiveUserCount(@Param("currentMonth") String currentMonth);

	/**
	 * A-Book 对冲报表
	 * @param page
	 * @param map
	 * @return
	 */
	List<TradeOrdersEntity> hedgeReportPage(@Param("page") IPage page, @Param("map") Map map);

}
