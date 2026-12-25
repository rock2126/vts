package org.trade.operation.service.impl;

import com.alibaba.csp.sentinel.util.StringUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.trade.operation.entity.OperationActiveUserReportMonthEntity;
import org.trade.operation.entity.StatUserEntity;
import org.trade.operation.mapper.*;
import org.trade.operation.service.IOperationChannelService;
import org.trade.operation.service.ITradingService;
import org.trade.operation.util.DateUtil;
import org.trade.operation.vo.*;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class TradingServiceImpl implements ITradingService {

	@Autowired
	private TradingMapper tradingMapper;

	@Autowired
	private StatUserMapper statUserMapper;

	@Autowired
	private TradeRecordsMapper tadeRecordsMapper;

	@Autowired
	private TradeOrdersMapper tradeOrdersMapper;

	@Autowired
	private IOperationChannelService operationChannelService;

	@Autowired
	private OperationActiveUserReportMonthMapper operationActiveUserReportMonthMapper;

	SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd");

	public List<StatSymbolVO> findTrading(Map map) {
		return tradingMapper.findTrading(map);
	}


	@Override
	public List<StatProfitVO> findProfit(Map map) {
		return tradingMapper.findProfit(map);
	}

	@Override
	public List<StatProfitVO> findLoss(Map map) {
		return tradingMapper.findLoss(map);
	}

	@Override
	public IPage<StatUserTradingVO> findUserTradingByPage(IPage<StatUserTradingVO> page, Map map) {
		List<StatUserTradingVO> statUserTradingVOList=tradingMapper.findUserTradingByPage(page, map);
		if(!CollectionUtils.isEmpty(statUserTradingVOList)){
			statUserTradingVOList.forEach(statUserTradingVO -> {
				statUserTradingVO.setWithdrawal(statUserTradingVO.getWithdrawal().subtract(statUserTradingVO.getWithdrawalBack()));
			});
		}
		return page.setRecords(statUserTradingVOList);
	}

	@Override
	public List<StatUserTradingVO> findAllUserTrading(Map map) {
		return tradingMapper.findUserTradingByPage(null, map);
	}


	@Override
	public IPage<Map> findUserRetentionByPage(IPage<Map> page, Map map) {
		Map queryMap = map;
		if (map != null && map.get("listDays") instanceof Collection<?> days) {
			List<Integer> sanitizedDays = new ArrayList<>(days.size());
			for (Object item : days) {
				int day = Integer.parseInt(String.valueOf(item).trim());
				if (day < 1 || day > 366) {
					throw new IllegalArgumentException("Invalid retention day: " + day);
				}
				sanitizedDays.add(day);
			}
			queryMap = new HashMap<>(map);
			queryMap.put("listDays", sanitizedDays);
		}
		return page.setRecords(tradingMapper.findUserRetentionByPage(page, queryMap));
	}

	public IPage<Map> findUserRetentionByPageMonth(IPage<Map> page, Map map) {
		return page.setRecords(tradingMapper.findUserRetentionByPageMonth(page, map));
	}

	@Override
	public IPage<StatChannelVO> findChannelByPage(IPage<StatChannelVO> page, Map map) {
		List<StatChannelVO> statChannelVOS=tradingMapper.findChannelByPage(page, map);
		if(!CollectionUtils.isEmpty(statChannelVOS)){
			statChannelVOS.forEach(statChannelVO -> {
				statChannelVO.setActive("New");
				statChannelVO.setGroup("Real");
				statChannelVO.setChannelId(statChannelVO.getChannelName());
			});
		}
		return page.setRecords(statChannelVOS);
	}

	@Override
	public List<StatMoneyPositionVO> findMoneyPosition(String symbol) {
		return tradingMapper.findMoneyPosition(symbol);
	}

	@Override
	public IPage<StatAccountVO> findStatAccount(IPage<StatAccountVO> page, Map map) {
		List<StatAccountVO> statAccountVOList=tradingMapper.findStatAccount(page, map);
		if(!CollectionUtils.isEmpty(statAccountVOList)){
			statAccountVOList.forEach(statAccountVO -> {
				statAccountVO.setWithdrawal(statAccountVO.getWithdrawal().subtract(statAccountVO.getWithdrawalBack()));
				statAccountVO.setNetIncome(statAccountVO.getDeposit().subtract(statAccountVO.getWithdrawal()));
			});
		}
		return page.setRecords(statAccountVOList);
	}

	@Override
	public IPage<StatFristAUserVO> findFristAUser(IPage<StatFristAUserVO> page, Map map) {
		return page.setRecords(tradingMapper.fristAUser(page, map));
	}

	@Override
	public StatCrmMoneyVO findCrmMoney(Map map) {
		return tradingMapper.findCrmMoney(map);
	}

	@Override
	public List<Map> findGMV(Map map) {
		return tradingMapper.findGMV(map);
	}

	@Override
	public List<StatCloseMoneyVO> findCloseMoney(Date startTime, int size) {
		Calendar calendar = Calendar.getInstance();
		calendar.setTime(startTime);

		Date startDate = startTime;
		calendar.add(Calendar.DATE, size * -1 + 1);
		Date endDate = calendar.getTime();

		String lastDayStr = simpleDateFormat.format(startDate);
		String fristDayStr = simpleDateFormat.format(endDate);


		Map map = new HashMap();
		DateUtil.formatDate(fristDayStr, lastDayStr, map);
		List<StatCloseMoneyVO> list = tradingMapper.findCloseMoney(map);
		List<StatCloseMoneyVO> resultList = new ArrayList<>();
		// 开始循环天数，将空白补齐。
		calendar.setTime(startTime);
		for (int i = 0; i < size; i++) {
			String formDay = simpleDateFormat.format(calendar.getTime());
			boolean isNull = true;
			for (StatCloseMoneyVO statCloseMoneyVO : list) {
				if (formDay.equals(statCloseMoneyVO.getShowDateStr())) {
					isNull = false;
					resultList.add(statCloseMoneyVO);
				}
			}
			if (isNull) {
				StatCloseMoneyVO statCloseMoneyVO = new StatCloseMoneyVO();
				statCloseMoneyVO.setShowDateStr(formDay);
				statCloseMoneyVO.setHandlingFees(new BigDecimal(0));
				statCloseMoneyVO.setInterestFees(new BigDecimal(0));
				statCloseMoneyVO.setProfit(new BigDecimal(0));
				resultList.add(statCloseMoneyVO);
			}
			calendar.add(Calendar.DATE, -1);
		}
		return resultList;
	}

	@Override
	public List<StatCrmTradingVO> findCrmTrading(Date startTime, int size) {


		Calendar calendar = Calendar.getInstance();
		calendar.setTime(startTime);

		Date startDate = startTime;
		calendar.add(Calendar.DATE, size * -1 + 1);
		Date endDate = calendar.getTime();

		String lastDayStr = simpleDateFormat.format(startDate);
		String fristDayStr = simpleDateFormat.format(endDate);
		Map map = new HashMap();
		DateUtil.formatDate(fristDayStr, lastDayStr, map);
		map.put("inOut", "10"); // 平仓
		List<Map> openVolumeList = tradingMapper.findTotalOpenCloseVolme(map);

		map.put("inOut", "20"); // 开仓
		List<Map> closeVolumeList = tradingMapper.findTotalOpenCloseVolme(map);

		List<Map> volumeList = tradingMapper.findTotalVolume(map);

		List<StatCrmTradingVO> resultList = new ArrayList<>();
		// 开始循环天数，将空白补齐。
		calendar.setTime(startTime);
		for (int i = 0; i < size; i++) {
			String formDay = simpleDateFormat.format(calendar.getTime());
			boolean isNull = true;
			StatCrmTradingVO statCrmTradingVO = new StatCrmTradingVO();
			statCrmTradingVO.setShowDateStr(formDay);

			for (Map map2 : openVolumeList) {
				if (map2.get("show_date_str").toString().equals(formDay)) {
					isNull = false;
					String tradingVolumeStr = map2.get("tradingVolume").toString();
					statCrmTradingVO.setOpenVolume(new BigDecimal(tradingVolumeStr));
					break;
				}
			}
			if (isNull) {
				statCrmTradingVO.setOpenVolume(new BigDecimal(0));
			}
			isNull = true;
			for (Map map2 : closeVolumeList) {
				if (map2.get("show_date_str").toString().equals(formDay)) {
					isNull = false;
					String tradingVolumeStr = map2.get("tradingVolume").toString();
					statCrmTradingVO.setCloseVolume(new BigDecimal(tradingVolumeStr));
					break;
				}
			}
			if (isNull) {
				statCrmTradingVO.setCloseVolume(new BigDecimal(0));
			}

			isNull = true;
			for (Map map2 : volumeList) {
				if (map2.get("show_date_str").toString().equals(formDay)) {
					isNull = false;
					String volumeStr = map2.get("orderVolume").toString();
					statCrmTradingVO.setVolume(new BigDecimal(volumeStr));
					break;
				}
			}
			if (isNull) {
				statCrmTradingVO.setVolume(new BigDecimal(0));
			}
			resultList.add(statCrmTradingVO);
			calendar.add(Calendar.DATE, -1);
		}
		return resultList;
	}

	public List<StatCrmMoneyLineVO> findCrmMoneyLineVO(Date startTime, int size) {
		Calendar calendar = Calendar.getInstance();
		calendar.setTime(startTime);

		Date startDate = startTime;
		calendar.add(Calendar.DATE, size * -1 + 1);
		Date endDate = calendar.getTime();

		String lastDayStr = simpleDateFormat.format(startDate);
		String fristDayStr = simpleDateFormat.format(endDate);
		Map map = new HashMap();
		DateUtil.formatDate(fristDayStr, lastDayStr, map);
		map.put("type", 10);

		List<StatUserEntity> list = statUserMapper.findStatUserByPage(null, map);
		List<StatCrmMoneyLineVO> resultList = new ArrayList<>();
		for (StatUserEntity statUserEntity : list) {
			StatCrmMoneyLineVO statCrmMoneyLineVO = new StatCrmMoneyLineVO();
			statCrmMoneyLineVO.setShowDateStr(statUserEntity.getShowDateStr());
			statCrmMoneyLineVO.setDepositUserCount(statUserEntity.getAUserCount());
			statCrmMoneyLineVO.setRegUserCount(statUserEntity.getNewUser());
			statCrmMoneyLineVO.setLoginUserCount(statUserEntity.getActiveUser());
			statCrmMoneyLineVO.setActiveUserCount(statUserEntity.getOperationUser());
			resultList.add(statCrmMoneyLineVO);
		}
		return resultList;

//		Calendar calendar = Calendar.getInstance();
//		calendar.setTime(startTime);
//
//		Date startDate = startTime;
//		calendar.add(Calendar.DATE, size * -1 + 1);
//		Date endDate = calendar.getTime();
//
//		String lastDayStr = simpleDateFormat.format(startDate);
//		String fristDayStr = simpleDateFormat.format(endDate);
//		Map map = new HashMap();
//		DateUtil.formatDate(fristDayStr,lastDayStr,map);
//
//		// 按天查询注册用户
//		List<Map> totalRegUseList = tradingMapper.findTotalRegUser(map);
//
//		// 按天查询交易活跃用户
//		List<Map> totalActiveUserList = tradingMapper.findTotalActiveUser(map);
//
//		// 按日查询平台入金人数
//		List<Map> totalDepsitUserList = tradingMapper.findTotalDepositUserCount(map);
//
//
//		List<StatCrmMoneyLineVO> resultList = new ArrayList<>();
//		// 开始循环天数，将空白补齐。
//		calendar.setTime(startTime);
//		for(int i = 0;i < size; i++) {
//			String formDay = simpleDateFormat.format(calendar.getTime());
//			boolean isNull = true;
//			StatCrmMoneyLineVO statCrmMoneyLineVO = new StatCrmMoneyLineVO();
//			statCrmMoneyLineVO.setShowDateStr(formDay);
//
//			for(Map map2 : totalRegUseList){
//				if(map2.get("show_date_str").toString().equals(formDay)){
//					isNull = false;
//					String rowCount = map2.get("row_count").toString();
//					statCrmMoneyLineVO.setRegUserCount(new Integer(rowCount));
//					break;
//				}
//			}
//			if(isNull){
//				statCrmMoneyLineVO.setRegUserCount(0);
//			}
//
//			isNull = true;
//			for(Map map2 : totalActiveUserList){
//				if(map2.get("show_date_str").toString().equals(formDay)){
//					isNull = false;
//					String rowCount = map2.get("row_count").toString();
//					statCrmMoneyLineVO.setActiveUserCount(new Integer(rowCount));
//					break;
//				}
//			}
//			if(isNull){
//				statCrmMoneyLineVO.setActiveUserCount(0);
//			}
//
//			isNull = true;
//			for(Map map2 : totalDepsitUserList){
//				if(map2.get("show_date_str").toString().equals(formDay)){
//					isNull = false;
//					String rowCount = map2.get("row_count").toString();
//					statCrmMoneyLineVO.setDepositUserCount(new Integer(rowCount));
//					break;
//				}
//			}
//			if(isNull){
//				statCrmMoneyLineVO.setDepositUserCount(0);
//			}
//			resultList.add(statCrmMoneyLineVO);
//
//			calendar.add(Calendar.DATE, -1);
//		}
//		return resultList;
	}

	@Override
	public IPage<ChannelUserVO> findChannelUser(IPage<ChannelUserVO> page, Map map) {
		List<ChannelUserVO> rList = tradingMapper.findChannelUser(page, map);
		return page.setRecords(rList);
	}

	@Override
	public BigDecimal findStatAllMoney() {
		return tradingMapper.findStatAllMoney();
	}

	@Override
	public BigDecimal findStatAllOrderMargin() {
		return tradingMapper.findStatAllOrderMargin();
	}

	@Override
	public List<StatCrmClientGroup> findAllClientGroup() {
		return tradingMapper.findAllClientGroup();
	}

	@Override
	public void activeUserReportJob(String param) {
		if (StringUtil.isEmpty(param)) {
			param = DateUtil.getCurrentMonth();
		}
		Map<String, Object> columnMap = new HashMap<>();
		columnMap.put("statistics_date", param);
		operationActiveUserReportMonthMapper.deleteByMap(columnMap);
		List<OperationChannelRelayionVO> operationChannelRelayionVOS = operationChannelService.getChannelList();
		if (!CollectionUtils.isEmpty(operationChannelRelayionVOS)) {
			String finalParam = param;
			operationChannelRelayionVOS.forEach(operationChannelRelayionVO -> {
				OperationActiveUserReportMonthEntity isertMonthEntity = new OperationActiveUserReportMonthEntity();
				isertMonthEntity.setStatisticsDate(finalParam);
				isertMonthEntity.setChannelId(operationChannelRelayionVO.getChannelId());
				operationActiveUserReportMonthMapper.insert(isertMonthEntity);
			});
		}
		//默认插一条空渠道数据
		OperationActiveUserReportMonthEntity isertMonthEntity = new OperationActiveUserReportMonthEntity();
		isertMonthEntity.setStatisticsDate(param);
		isertMonthEntity.setChannelId(0l);
		operationActiveUserReportMonthMapper.insert(isertMonthEntity);
		//更新用户活跃数，占总人数比例,出入金总数，总手数
		List<OperationActiveUserReportMonthEntity> activeUserCountList = tradeOrdersMapper.getActiveUserCount(param);
		if (!CollectionUtils.isEmpty(activeUserCountList)) {
			activeUserCountList.forEach(activeUserCount -> {
				QueryWrapper<OperationActiveUserReportMonthEntity> queryWrapper = new QueryWrapper<>();
				queryWrapper.eq("channel_id", null == activeUserCount.getChannelId() ? 0l : activeUserCount.getChannelId());
				queryWrapper.eq("statistics_date", activeUserCount.getStatisticsDate());
				OperationActiveUserReportMonthEntity updateEntity = operationActiveUserReportMonthMapper.selectOne(queryWrapper);
				//日期存在更新时间
				updateEntity.setStatisticsDate(activeUserCount.getStatisticsDate());
				updateEntity.setActiveUserCount(activeUserCount.getActiveUserCount());
				updateEntity.setActiveUserPercentage(activeUserCount.getActiveUserPercentage());
				updateEntity.setActiveUserTotalSize(activeUserCount.getActiveUserTotalSize());
				updateEntity.setActiveUserWithdrawalAmount(activeUserCount.getActiveUserWithdrawalAmount());
				updateEntity.setActiveUserDepositAmount(activeUserCount.getActiveUserDepositAmount());
				operationActiveUserReportMonthMapper.updateById(updateEntity);
			});
		}
		//更新统计月首A用户数,交易总手数，总出入金
		List<OperationActiveUserReportMonthEntity> firstAuserList = tadeRecordsMapper.getFirstAUser(param);
		if (!CollectionUtils.isEmpty(firstAuserList)) {
			firstAuserList.forEach(fisrtAUser -> {
				QueryWrapper<OperationActiveUserReportMonthEntity> queryWrapper = new QueryWrapper<>();
				queryWrapper.eq("channel_id", null == fisrtAUser.getChannelId() ? 0l : fisrtAUser.getChannelId());
				queryWrapper.eq("statistics_date", fisrtAUser.getStatisticsDate());
				OperationActiveUserReportMonthEntity updateEntity = operationActiveUserReportMonthMapper.selectOne(queryWrapper);
				updateEntity.setFirstAUserCount(fisrtAUser.getFirstAUserCount());
				updateEntity.setStatisticsDate(fisrtAUser.getStatisticsDate());
				updateEntity.setFirstAUserDepositAmount(fisrtAUser.getFirstAUserDepositAmount());
				updateEntity.setFirstAUserWithdrawalAmount(fisrtAUser.getFirstAUserWithdrawalAmount());
				updateEntity.setFirstAUserTotalSize(fisrtAUser.getFirstAUserTotalSize());
				operationActiveUserReportMonthMapper.updateById(updateEntity);
			});
		}
		//更新回流用户数,交易手数,出入金总数
		List<OperationActiveUserReportMonthEntity> returningUserList = tadeRecordsMapper.getReturningUser(param);
		if (!CollectionUtils.isEmpty(returningUserList)) {
			returningUserList.forEach(returningUser -> {
				QueryWrapper<OperationActiveUserReportMonthEntity> queryWrapper = new QueryWrapper<>();
				queryWrapper.eq("channel_id", null == returningUser.getChannelId() ? 0l : returningUser.getChannelId());
				queryWrapper.eq("statistics_date", returningUser.getStatisticsDate());
				OperationActiveUserReportMonthEntity updateEntity = operationActiveUserReportMonthMapper.selectOne(queryWrapper);
				updateEntity.setReturningUserCount(returningUser.getReturningUserCount());
				updateEntity.setStatisticsDate(returningUser.getStatisticsDate());
				updateEntity.setReturningUserTotalSize(returningUser.getReturningUserTotalSize());
				updateEntity.setReturningUserWithdrawalAmount(returningUser.getReturningUserWithdrawalAmount());
				updateEntity.setReturningUserDepositAmount(returningUser.getReturningUserDepositAmount());
				operationActiveUserReportMonthMapper.updateById(updateEntity);
			});
		}
		//更新正常用户数,交易手数,出入金总数
		List<OperationActiveUserReportMonthEntity> normalUserList = tadeRecordsMapper.getNormalUser(param);
		if (!CollectionUtils.isEmpty(normalUserList)) {
			normalUserList.forEach(normalUser -> {
				QueryWrapper<OperationActiveUserReportMonthEntity> queryWrapper = new QueryWrapper<>();
				queryWrapper.eq("channel_id", null == normalUser.getChannelId() ? 0l : normalUser.getChannelId());
				queryWrapper.eq("statistics_date", normalUser.getStatisticsDate());
				OperationActiveUserReportMonthEntity updateEntity = operationActiveUserReportMonthMapper.selectOne(queryWrapper);
				updateEntity.setNormalUser(normalUser.getNormalUser());
				updateEntity.setStatisticsDate(normalUser.getStatisticsDate());
				updateEntity.setNormalUserTotalSize(normalUser.getNormalUserTotalSize());
				updateEntity.setNormalUserWithdrawalAmount(normalUser.getNormalUserWithdrawalAmount());
				updateEntity.setNormalUserDepositAmount(normalUser.getNormalUserDepositAmount());
				operationActiveUserReportMonthMapper.updateById(updateEntity);
			});
		}
		//更新流失首A用户数，交易手数，出入金总数
		param = DateUtil.getLashMonth(param);
		List<OperationActiveUserReportMonthEntity> lossFirstAUserList = tadeRecordsMapper.getLossFirstAUserCount(param);
		if (!CollectionUtils.isEmpty(lossFirstAUserList)) {
			lossFirstAUserList.forEach(lossFirstAUser -> {
				QueryWrapper<OperationActiveUserReportMonthEntity> queryWrapper = new QueryWrapper<>();
				queryWrapper.eq("channel_id", null == lossFirstAUser.getChannelId() ? 0l : lossFirstAUser.getChannelId());
				queryWrapper.eq("statistics_date", lossFirstAUser.getStatisticsDate());
				OperationActiveUserReportMonthEntity updateEntity = operationActiveUserReportMonthMapper.selectOne(queryWrapper);
				updateEntity.setLossFirstAUserCount(lossFirstAUser.getLossFirstAUserCount());
				updateEntity.setStatisticsDate(lossFirstAUser.getStatisticsDate());
				updateEntity.setLossFirstAUserTotalSize(lossFirstAUser.getLossFirstAUserTotalSize());
				updateEntity.setLossFirstAUserWithdrawalAmount(lossFirstAUser.getLossFirstAUserWithdrawalAmount());
				updateEntity.setReturningUserDepositAmount(lossFirstAUser.getLossFirstAUserDepositAmount());
				operationActiveUserReportMonthMapper.updateById(updateEntity);
			});
		}
		//更新流失回流用户数，交易手数，出入金总数
		List<OperationActiveUserReportMonthEntity> lossReturningUserList = tadeRecordsMapper.getLossReturningUserCcount(param);
		if (!CollectionUtils.isEmpty(lossReturningUserList)) {
			lossReturningUserList.forEach(lossReturningUser -> {
				QueryWrapper<OperationActiveUserReportMonthEntity> queryWrapper = new QueryWrapper<>();
				queryWrapper.eq("channel_id", null==lossReturningUser.getChannelId()?0l:lossReturningUser.getChannelId());
				queryWrapper.eq("statistics_date", lossReturningUser.getStatisticsDate());
				OperationActiveUserReportMonthEntity updateEntity = operationActiveUserReportMonthMapper.selectOne(queryWrapper);
				updateEntity.setLossReturningUserCount(lossReturningUser.getLossReturningUserCount());
				updateEntity.setStatisticsDate(lossReturningUser.getStatisticsDate());
				updateEntity.setLossReturningUserTotalSize(lossReturningUser.getLossReturningUserTotalSize());
				updateEntity.setLossReturningUserWithdrawalAmount(lossReturningUser.getLossReturningUserWithdrawalAmount());
				updateEntity.setLossReturningUserDepositAmount(lossReturningUser.getLossReturningUserDepositAmount());
				operationActiveUserReportMonthMapper.updateById(updateEntity);
			});
		}
		//更新流失正常用户数，交易手数，出入金总数
		List<OperationActiveUserReportMonthEntity> lossNormalUserList = tadeRecordsMapper.getLossNormalUserCount(param);
		if (!CollectionUtils.isEmpty(lossNormalUserList)) {
			lossNormalUserList.forEach(lossNormalUser -> {
				QueryWrapper<OperationActiveUserReportMonthEntity> queryWrapper = new QueryWrapper<>();
				queryWrapper.eq("channel_id", null==lossNormalUser.getChannelId()?0l:lossNormalUser.getChannelId());
				queryWrapper.eq("statistics_date", lossNormalUser.getStatisticsDate());
				OperationActiveUserReportMonthEntity updateEntity = operationActiveUserReportMonthMapper.selectOne(queryWrapper);
				updateEntity.setLossNormalUserCount(lossNormalUser.getLossNormalUserCount());
				updateEntity.setStatisticsDate(lossNormalUser.getStatisticsDate());
				updateEntity.setLossNormalUserTotalSize(lossNormalUser.getLossNormalUserTotalSize());
				updateEntity.setLossNormalUserWithdrawalAmount(lossNormalUser.getLossNormalUserWithdrawalAmount());
				updateEntity.setLossNormalUserDepositAmount(lossNormalUser.getLossNormalUserDepositAmount());
				operationActiveUserReportMonthMapper.updateById(updateEntity);
			});
		}
	}

}
