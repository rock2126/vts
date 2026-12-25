package org.trade.operation.api;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springblade.common.utils.I18nUtil;
import org.springblade.common.utils.OrderByUtil;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.tool.api.R;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.Assert;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.trade.operation.enums.UserTradingOrderByField;
import org.trade.operation.service.ITradeOrdersService;
import org.trade.operation.service.ITradingService;
import org.trade.operation.util.DateUtil;
import org.trade.operation.vo.ActiveUsersTableVO;
import org.trade.operation.vo.StatAccountVO;
import org.trade.operation.vo.StatChannelVO;
import org.trade.operation.vo.StatUserTradingVO;
import org.trade.payment.dto.DwReportReqDTO;
import org.trade.payment.feign.IPaymentOrderClient;
import org.trade.payment.vo.DwReportVO;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@AllArgsConstructor
@RequestMapping("operationApi/trading")
@Tag(name = "交易数据统计")
public class TradeDataCountApiController {

	@Autowired
	private ITradingService tradingService;

	@Autowired
	private ITradeOrdersService tradeOrdersService;

	@GetMapping("/getActiveUsersTable")
	@ApiOperationSupport(order = 1)
	@Operation(summary = "活跃用户表数据统计")
	public R<List<ActiveUsersTableVO>> getActiveUsersTable(DwReportReqDTO dwReportReqDTO) {
		List<ActiveUsersTableVO> activeUsersTableVOList = tradeOrdersService.getActiveUsersTable(dwReportReqDTO);
		if (!CollectionUtils.isEmpty(activeUsersTableVOList) && dwReportReqDTO.getChannelId() == null) {
			// 合并相同日期的数据
			activeUsersTableVOList = activeUsersTableVOList.stream()
				.collect(Collectors.groupingBy(
					ActiveUsersTableVO::getStatisticsDate,
					Collectors.reducing(new ActiveUsersTableVO(), (vo1, vo2) -> {
						ActiveUsersTableVO merged = new ActiveUsersTableVO();
						String statisticsDate = vo1.getStatisticsDate();
						merged.setStatisticsDate(statisticsDate != null ? statisticsDate : vo2.getStatisticsDate());
						merged.setActiveUserCount(vo1.getActiveUserCount() + vo2.getActiveUserCount());
						merged.setActiveUserPercentage(vo1.getActiveUserPercentage().add(vo2.getActiveUserPercentage()));
						merged.setActiveUserTotalSize(vo1.getActiveUserTotalSize().add(vo2.getActiveUserTotalSize()));
						merged.setActiveUserDepositAmount(vo1.getActiveUserDepositAmount().add(vo2.getActiveUserDepositAmount()));
						merged.setActiveUserWithdrawalAmount(vo1.getActiveUserWithdrawalAmount().add(vo2.getActiveUserWithdrawalAmount()));
						merged.setFirstAUserCount(vo1.getFirstAUserCount() + vo2.getFirstAUserCount());
						merged.setFirstAUserDepositAmount(vo1.getFirstAUserDepositAmount().add(vo2.getFirstAUserDepositAmount()));
						merged.setFirstAUserTotalSize(vo1.getFirstAUserTotalSize().add(vo2.getFirstAUserTotalSize()));
						merged.setFirstAUserWithdrawalAmount(vo1.getFirstAUserWithdrawalAmount().add(vo2.getFirstAUserWithdrawalAmount()));
						merged.setLossFirstAUserCount(vo1.getLossFirstAUserCount() + (vo2.getLossFirstAUserCount()));
						merged.setLossNormalUserCount(vo1.getLossNormalUserCount() + vo2.getLossNormalUserCount());
						merged.setLossNormalUserDepositAmount(vo1.getLossNormalUserDepositAmount().add(vo2.getLossNormalUserDepositAmount()));
						merged.setLossNormalUserTotalSize(vo1.getLossNormalUserTotalSize().add(vo2.getLossNormalUserTotalSize()));
						merged.setLossNormalUserWithdrawalAmount(vo1.getLossNormalUserWithdrawalAmount().add(vo2.getLossNormalUserWithdrawalAmount()));
						merged.setReturningUserCount(vo1.getReturningUserCount() + vo2.getReturningUserCount());
						merged.setReturningUserTotalSize(vo1.getReturningUserTotalSize().add(vo2.getReturningUserTotalSize()));
						merged.setReturningUserDepositAmount(vo1.getReturningUserDepositAmount().add(vo2.getReturningUserDepositAmount()));
						merged.setReturningUserWithdrawalAmount(vo1.getReturningUserWithdrawalAmount().add(vo2.getReturningUserWithdrawalAmount()));
						merged.setLossReturningUserCount(vo1.getLossReturningUserCount() + vo2.getLossReturningUserCount());
						merged.setLossReturningUserDepositAmount(vo1.getLossReturningUserDepositAmount().add(vo2.getLossReturningUserDepositAmount()));
						merged.setLossReturningUserWithdrawalAmount(vo1.getLossReturningUserWithdrawalAmount().add(vo2.getLossReturningUserWithdrawalAmount()));
						merged.setLossReturningUserTotalSize(vo1.getLossReturningUserTotalSize().add(vo2.getLossReturningUserTotalSize()));
						return merged;
					})
				))
				.values()
				.stream()
				.filter(vo -> vo != null) // 过滤掉空值
				.collect(Collectors.toList());
		}
		if (!CollectionUtils.isEmpty(activeUsersTableVOList)) {
			activeUsersTableVOList.forEach(activeUsersTableVO -> {
				activeUsersTableVO.setActiveUserPercentage(activeUsersTableVO.getActiveUserPercentage().multiply(BigDecimal.valueOf(100)).setScale(2, RoundingMode.DOWN));
				//用户净入金=总入金-总出金
				activeUsersTableVO.setActiveUserNetDepositAmount(activeUsersTableVO.getActiveUserDepositAmount().subtract(activeUsersTableVO.getActiveUserWithdrawalAmount()).setScale(2, RoundingMode.DOWN));
				activeUsersTableVO.setFirstAUserNetDepositAmount(activeUsersTableVO.getFirstAUserDepositAmount().subtract(activeUsersTableVO.getFirstAUserWithdrawalAmount()).setScale(2, RoundingMode.DOWN));
				activeUsersTableVO.setLossFirstAUserNetDepositAmount(activeUsersTableVO.getLossFirstAUserDepositAmount().subtract(activeUsersTableVO.getLossFirstAUserWithdrawalAmount()).setScale(2, RoundingMode.DOWN));
				activeUsersTableVO.setLossNormalUserNetDepositAmount(activeUsersTableVO.getLossNormalUserNetDepositAmount().subtract(activeUsersTableVO.getLossNormalUserWithdrawalAmount()).setScale(2, RoundingMode.DOWN));
				//算正常用户（除了首A用户、回流用户之外的活跃用户）
				//正常用户数量=活跃-首A-回流用户数量
				activeUsersTableVO.setNormalUserCount(activeUsersTableVO.getActiveUserCount() - activeUsersTableVO.getFirstAUserCount() - activeUsersTableVO.getReturningUserCount());
				//正常用户总入金=活跃-回流-首A总入金
				activeUsersTableVO.setNormalUserDepositAmount(activeUsersTableVO.getActiveUserDepositAmount().subtract(activeUsersTableVO.getFirstAUserDepositAmount().subtract(activeUsersTableVO.getReturningUserDepositAmount())).setScale(2, RoundingMode.DOWN));
				//正常用户总出金=活跃-回流-首A总出金
				activeUsersTableVO.setNormalUserWithdrawalAmount(activeUsersTableVO.getActiveUserWithdrawalAmount().subtract(activeUsersTableVO.getFirstAUserWithdrawalAmount().subtract(activeUsersTableVO.getReturningUserWithdrawalAmount())).setScale(2, RoundingMode.DOWN));
				activeUsersTableVO.setNormalUserNetDepositAmount(activeUsersTableVO.getNormalUserDepositAmount().subtract(activeUsersTableVO.getNormalUserWithdrawalAmount()).setScale(2, RoundingMode.DOWN));
				//正常用户总手数
				activeUsersTableVO.setNormalUserTotalSize(activeUsersTableVO.getActiveUserTotalSize().subtract(activeUsersTableVO.getFirstAUserTotalSize().subtract(activeUsersTableVO.getReturningUserTotalSize())).setScale(2, RoundingMode.DOWN));
			});
		}
		return R.data(activeUsersTableVOList);
	}

	@GetMapping("/statAccount")
	@ApiOperationSupport(order = 8)
	@Operation(summary = "客户管理数据统计")
	public R<IPage<StatAccountVO>> statAccount(@Parameter(description = "注册开始时间:yyyy-MM-dd", required = false) String startTime,
											   @Parameter(description = "注册结束时间:yyyy-MM-dd", required = false) String endTime,
											   @Parameter(description = "最后登录开始时间:yyyy-MM-dd", required = false) String lastLoginStartTime,
											   @Parameter(description = "最后登录结束时间:yyyy-MM-dd", required = false) String lastLoginEndTime,
											   @Parameter(description = "首入开始时间:yyyy-MM-dd", required = false) String fastAStartTime,
											   @Parameter(description = "首入结束时间:yyyy-MM-dd", required = false) String fastAEndTime,
											   @Parameter(description = "最后交易开始时间:yyyy-MM-dd", required = false) String lastTradeStartTime,
											   @Parameter(description = "最后交易结束时间:yyyy-MM-dd", required = false) String lastTradeEndTime,
											   @Parameter(description = "渠道ID", required = false) String channelId,
											   @Parameter(description = "用户UID", required = false) String userUid,
											   @Parameter(description = "用户ID", required = false) String clientId,
											   Query query) {
		Map map = new HashMap();
		DateUtil.formatDate(startTime, endTime, map);
		try {
			if (StringUtils.isNotEmpty(lastLoginStartTime)) {
				map.put("lastLoginStartTime", DateUtil.getDate("yyyy-MM-dd HH:mm:ss", lastLoginStartTime + " 00:00:00"));
			}
			if (StringUtils.isNotEmpty(lastLoginEndTime)) {
				map.put("lastLoginEndTime", DateUtil.getDate("yyyy-MM-dd HH:mm:ss", lastLoginEndTime + " 23:59:59"));
			}

			if (StringUtils.isNotEmpty(fastAStartTime)) {
				map.put("fastAStartTime", DateUtil.getDate("yyyy-MM-dd HH:mm:ss", fastAStartTime + " 00:00:00"));
			}
			if (StringUtils.isNotEmpty(fastAEndTime)) {
				map.put("fastAEndTime", DateUtil.getDate("yyyy-MM-dd HH:mm:ss", fastAEndTime + " 23:59:59"));
			}
			if (StringUtils.isNotEmpty(lastTradeStartTime)) {
				map.put("lastTradeStartTime", DateUtil.getDate("yyyy-MM-dd HH:mm:ss", lastTradeStartTime + " 00:00:00"));
			}
			if (StringUtils.isNotEmpty(lastTradeEndTime)) {
				map.put("lastTradeEndTime", DateUtil.getDate("yyyy-MM-dd HH:mm:ss", lastTradeEndTime + " 23:59:59"));
			}
		} catch (Exception e) {
			Assert.isTrue(false, "日期格式化错误。");
		}
		if (StringUtils.isNotEmpty(channelId)) map.put("channelId", channelId);
		if (StringUtils.isNotEmpty(clientId)) map.put("clientId", clientId);
		if (StringUtils.isNotEmpty(userUid)) map.put("userUid", userUid);
		IPage<StatAccountVO> pages = tradingService.findStatAccount(Condition.getPage(query), map);
		return R.data(pages);
	}


	@GetMapping("/user")
	@ApiOperationSupport(order = 4)
	@Operation(summary = "用户交易排名")
	public R<IPage<StatUserTradingVO>> user(@Parameter(description = "开户开始时间:yyyy-MM-dd", required = false) String regStartTime,
											@Parameter(description = "开户结束时间:yyyy-MM-dd", required = false) String regEndTime,
											@Parameter(description = "首入开始时间:yyyy-MM-dd", required = false) String fastAStartTime,
											@Parameter(description = "首入结束时间:yyyy-MM-dd", required = false) String fastAEndTime,
											@Parameter(description = "最后交易开始时间:yyyy-MM-dd", required = false) String lastTradeStartTime,
											@Parameter(description = "最后交易结束时间:yyyy-MM-dd", required = false) String lastTradeEndTime,
											@Parameter(description = "开户渠道ID", required = false) Long channelId,
											@Parameter(description = "用户ID", required = false) Long clientId,
											@Parameter(description = "用户Uid", required = false) String userUid,
											@Parameter(description = "排序字段", required = false) String orderByField,
											@Parameter(description = "排序方式", required = false) String orderBy,

											Query query) {

		Map map = new HashMap();
		if (channelId != null) map.put("channelId", channelId);
		if (clientId != null) map.put("clientId", clientId);
		if (StringUtils.isNotEmpty(userUid)) map.put("userUid", userUid);
		try {
			if (StringUtils.isNotEmpty(regStartTime)) {
				map.put("regStartTime", DateUtil.getDate("yyyy-MM-dd HH:mm:ss", regStartTime + " 00:00:00"));
			}
			if (StringUtils.isNotEmpty(regEndTime)) {
				map.put("regEndTime", DateUtil.getDate("yyyy-MM-dd HH:mm:ss", regEndTime + " 23:59:59"));
			}
			if (StringUtils.isNotEmpty(fastAStartTime)) {
				map.put("fastAStartTime", DateUtil.getDate("yyyy-MM-dd HH:mm:ss", fastAStartTime + " 00:00:00"));
			}
			if (StringUtils.isNotEmpty(fastAEndTime)) {
				map.put("fastAEndTime", DateUtil.getDate("yyyy-MM-dd HH:mm:ss", fastAEndTime + " 23:59:59"));
			}
			if (StringUtils.isNotEmpty(lastTradeStartTime)) {
				map.put("lastTradeStartTime", DateUtil.getDate("yyyy-MM-dd HH:mm:ss", lastTradeStartTime + " 00:00:00"));
			}
			if (StringUtils.isNotEmpty(lastTradeEndTime)) {
				map.put("lastTradeEndTime", DateUtil.getDate("yyyy-MM-dd HH:mm:ss", lastTradeEndTime + " 23:59:59"));
			}
		} catch (Exception e) {
			Assert.isTrue(false, "日期格式化错误。");
		}

		// 增加排序字段（严格白名单映射）
		if (StringUtils.isNotBlank(orderByField)) {
			UserTradingOrderByField allowedField = UserTradingOrderByField.resolve(orderByField);
			Assert.notNull(allowedField, "Invalid orderByField");

			OrderByUtil.OrderBy parsedOrderBy = OrderByUtil.OrderBy.parse(orderBy);
			map.put("orderByField", allowedField.getColumnAlias());
			map.put("orderBy", parsedOrderBy != null ? parsedOrderBy : OrderByUtil.OrderBy.DESC);
		}

		IPage<StatUserTradingVO> pages = tradingService.findUserTradingByPage(Condition.getPage(query), map);
		return R.data(pages);
	}


	@GetMapping("/channel")
	@ApiOperationSupport(order = 8)
	@Operation(summary = "统计渠道报表")
	public R<IPage<StatChannelVO>> channel(@Parameter(description = "开始时间:yyyy-MM-dd", required = false) String startTime,
										   @Parameter(description = "结束时间:yyyy-MM-dd", required = false) String endTime,
										   @Parameter(description = "渠道ID", required = false) String channelId,
										   Query query) {
		Map map = new HashMap();
		if (StringUtils.isNotEmpty(startTime)) map.put("startDate", startTime);
		if (StringUtils.isNotEmpty(endTime)) map.put("endDate", endTime);
		if (StringUtils.isNotEmpty(channelId)) map.put("channelId", channelId);
		IPage<StatChannelVO> pages = tradingService.findChannelByPage(Condition.getPage(query), map);
		return R.data(pages);
	}


}
