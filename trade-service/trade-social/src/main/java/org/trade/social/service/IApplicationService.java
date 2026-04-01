package org.trade.social.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import org.trade.core.entity.OrdersEntity;
import org.trade.social.vo.detail.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public interface IApplicationService {

	LeadDetailVO leadDetail(Long leadId);

	LeadStatisticsVO getLeadStatistics(Long leadId, LocalDateTime startDatetime, LocalDateTime endDatetime);

	LeadProfitStatisticsVO getLeadProfitStatistics(Long leadId, LocalDateTime startDatetime, LocalDateTime endDatetime);

	List<SymbolStatisticsVO> getLeadSymbolStatistics(Long leadId, LocalDateTime startDatetime, LocalDateTime endDatetime);

	/**
	 * 带单人管理
	 *
	 * @param clientId
	 * @return
	 */
	List<LeadManagementVO> listLeadManagement(IPage page,Long clientId);

	/**
	 * 跟单人管理
	 *
	 * @param clientId
	 * @return
	 */
	List<FollowerManagementVO> listFollowerManagement(IPage page,Long clientId);


	/**
	 * 带单广场
	 *
	 * @param tradeAccountId 当前交易账户
	 * @param startTime      开始时间
	 * @param endTime        结束时间
	 * @return
	 */
	List<LeadPlazaVO> getLeadPlaza(IPage page,Long tradeAccountId, LocalDate startTime, LocalDate endTime, String groupName);

	void earningRateTask();


	List<FollowerInProgressBagVO> listInProgressBag(IPage page,Long followerTradeAccountId, Long clientId, Long accountGroupId);

	FollowerManagementDetailVO getFollowerManagement(Long followerTradeAccountId, Long clientId, Long accountGroupId);

	List<FollowerEndVO> listEnd(Long followerTradeAccountId, Long clientId, Long accountGroupId);

	/**
	 * 持仓订单
	 *
	 * @param ordersEntity
	 */
	void bagOrderHandler(OrdersEntity ordersEntity);

	/**
	 * 平仓订单
	 *
	 * @param ordersEntity
	 */
	void outOrderHandler(OrdersEntity ordersEntity);

	/**
	 * 查询分润
	 *
	 * @param leadId
	 * @return
	 */
	List<ProfitSharingVO> listProfitSharing(IPage page,Long leadId);

	List<ProfitSharingDetailVO> listProfitSharingDetail(IPage page,Long leadId, LocalDate date);

	void closeLeadOrder( Long leadId);


}
