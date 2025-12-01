package org.trade.operation.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.apache.ibatis.annotations.Param;
import org.trade.core.entity.TradeRecordsEntity;
import org.trade.operation.entity.OperationActiveUserReportMonthEntity;
import org.trade.operation.vo.RradingVolumeVO;
import org.trade.operation.vo.TradeRecordsVO;

import java.util.List;
import java.util.Map;

public interface TradeRecordsMapper extends BaseMapper<TradeRecordsVO> {

	List<TradeRecordsVO> findRecordsByPage(@Param("page") IPage page, @Param("map") Map map);



	/**
	 * 回流用户
	 * @param currentMonth
	 * @return
	 */
	List<OperationActiveUserReportMonthEntity> getReturningUser(@Param("currentMonth") String currentMonth);

	/**
	 * 首A用户
	 * @param currentMonth
	 * @return
	 */

	List<OperationActiveUserReportMonthEntity> getFirstAUser(@Param("currentMonth") String currentMonth);



	List<OperationActiveUserReportMonthEntity> getLossFirstAUserCount(@Param("currentMonth") String currentMonth);

	List<OperationActiveUserReportMonthEntity> getLossReturningUserCcount(@Param("currentMonth") String currentMonth);

	List<OperationActiveUserReportMonthEntity> getLossNormalUserCount(@Param("currentMonth") String currentMonth);

	List<OperationActiveUserReportMonthEntity> getNormalUser(@Param("currentMonth") String currentMonthm);
}
