
package org.trade.activity.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.redis.lock.LockType;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.api.R;
import org.springblade.system.entity.User;
import org.springblade.system.feign.IUserClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.trade.activity.constant.KeyConstant;
import org.trade.activity.dto.FirstDepositOrderDTO;
import org.trade.activity.dto.FirstDepositOrderStopDTO;
import org.trade.activity.dto.MyActivityListDTO;
import org.trade.activity.entity.FirstDepositOrderDetailEntity;
import org.trade.activity.entity.FirstDepositOrderEntity;
import org.trade.activity.mapper.FirstDepositOrderMapper;
import org.trade.activity.service.IFirstDepositConfigService;
import org.trade.activity.service.IFirstDepositOrderDetailService;
import org.trade.activity.service.IFirstDepositOrderService;
import org.trade.activity.vo.*;
import org.trade.core.dto.MoneyRecordsDTO;
import org.trade.core.enums.MoneyRecordsType;
import org.trade.core.feign.IAccountClient;
import org.trade.core.feign.ITradeMoneyRecordsClient;
import org.trade.core.vo.HandRechargeVO;
import org.trade.core.vo.MoneyRecordsVO;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
@Slf4j
public class FirstDepositOrderServiceImpl extends ServiceImpl<FirstDepositOrderMapper, FirstDepositOrderEntity> implements IFirstDepositOrderService {


	@Resource
	private FirstDepositOrderMapper firstDepositOrderMapper;

	@Resource
	private ITradeMoneyRecordsClient tradeMoneyRecordsClient;

	@Resource
	private IFirstDepositConfigService firstDepositConfigService;

	@Resource
	private IUserClient userClient;
	@Resource
	private IFirstDepositOrderDetailService firstDepositOrderDetailService;


	@Autowired
	private IAccountClient accountClient;

	@Override
	public IPage<FirstDepositOrderVO> selectOrderPage(IPage<FirstDepositOrderVO> page, FirstDepositOrderDTO firstDepositOrderDTO) {
		IPage<FirstDepositOrderVO> firstDepositOrderVOIPage = firstDepositOrderMapper.selectOrderPage(page, firstDepositOrderDTO);
		List<FirstDepositOrderVO> firstDepositOrderVOList = firstDepositOrderVOIPage.getRecords();
		if(CollectionUtils.isEmpty(firstDepositOrderVOList)){
			return new Page<FirstDepositOrderVO>();
		}
		List<Long> userIdList = firstDepositOrderVOList.stream().map(FirstDepositOrderVO::getUserId).distinct().collect(Collectors.toList());
		List<User> userList = userClient.userInfoByIdList(userIdList).getData();
		Map<Long, List<User>> userMap = userList.stream().collect(Collectors.groupingBy(User::getId));
		firstDepositOrderVOList.forEach(firstDepositOrderVO -> {
			try {
				User user = (User) userMap.get(firstDepositOrderVO.getUserId());
				firstDepositOrderVO.setEmail(user.getEmail());
				firstDepositOrderVO.setPhone(user.getPhone());
			} catch (Exception e) {
				log.info(e.getMessage());
			}
		});
		return firstDepositOrderVOIPage;
	}

	@Override
	public Boolean stopActivity(FirstDepositOrderStopDTO firstDepositOrderStopDTO) {
		FirstDepositOrderEntity firstDepositOrderEntity = super.getById(firstDepositOrderStopDTO.getId());
		firstDepositOrderEntity.setStatus(firstDepositOrderStopDTO.getStatus());
		return firstDepositOrderMapper.updateById(firstDepositOrderEntity) > 0;
	}

	@Override
	public IPage<MyActivityListVO> myActivityPage(IPage<MyActivityListVO> page, MyActivityListDTO myActivityListDTO) {
		myActivityListDTO.setUserId(1919561012556390401l);
		myActivityListDTO.setEndTime(new Date());
		IPage<MyActivityListVO> myActivityPage = firstDepositOrderMapper.myActivityPage(page, myActivityListDTO);
		List<MyActivityListVO> myActivityListVOList = myActivityPage.getRecords();
		if(CollectionUtils.isEmpty(myActivityListVOList)){
			return new Page<MyActivityListVO>();
		}
		FirstDepositConfigVO config = firstDepositConfigService.firstDepositConfigQuery();
		myActivityListVOList.forEach(myActivityListVO -> {
			myActivityListVO.setActivityName(config.getActivityName());
			if(myActivityListVO.getEndTime().before(new Date())||myActivityListVO.getEndTime().equals(new Date())){
				myActivityListVO.setStatus(Boolean.FALSE);
			}
		});
		return myActivityPage;
	}

	@Override
	@RedisLock(value = KeyConstant.USER_CHECK_LCOK, param = "#depositParamVO.userId", type = LockType.FAIR)
	public Boolean activityOrderHandler(DepositParamVO depositParamVO) {
		// 暂停2秒以处理充值事务延迟
		sleepForDelay();
		// 1.前置条件检查
		FirstDepositConfigVO config = firstDepositConfigService.firstDepositConfigQuery();
		if (!config.getActivitySwitch()) return Boolean.TRUE;
		MoneyRecordsDTO dto = new MoneyRecordsDTO();
		dto.setUserId(depositParamVO.getUserId());
		dto.setType(MoneyRecordsType.DEPOSIT);
		List<MoneyRecordsVO> records = tradeMoneyRecordsClient.getUserMoneyByType(dto).getData();
		if (CollectionUtils.isEmpty(records)) return Boolean.TRUE;
		MoneyRecordsVO record = records.get(0);
		BigDecimal rewardRate = config.getRewardPercentage().divide(BigDecimal.valueOf(100), 8, RoundingMode.HALF_DOWN);
		BigDecimal currentReward = depositParamVO.getBaseReceiptAmount().multiply(rewardRate);
		// 2.核心业务逻辑
		FirstDepositOrderEntity order = super.getBaseMapper().selectByUserId(depositParamVO.getUserId());
		if (order == null && shouldCreateOrder(records, record, config)) {
			createFirstDepositOrder(depositParamVO, record, config, currentReward);
		} else if (order != null) {
			// 获取当前时间
			Date now = new Date();
			// 判断订单报名时间与当前时间的差异
			long timeDiff = now.getTime() - order.getSignupTime().getTime();
			long hoursDiff = TimeUnit.MILLISECONDS.toHours(timeDiff);
			//首充时间24小时内累加，超过不累加
			if (hoursDiff < 24) {
				updateExistingOrder(order, record, currentReward, depositParamVO);
			}
		}
		return Boolean.TRUE;
	}

	@SneakyThrows
	@Override
	@RedisLock(value = KeyConstant.USER_ORDER_CHECK_LCOK, param = "#tradeRecordsMsgDTO.userId", type = LockType.FAIR)
	public Boolean tradeOrderHandler(TradeRecordsMsgDTO tradeRecordsMsgDTO) {
		// 暂停2秒以处理交易事务延迟
		sleepForDelay();
		// 查询活动配置
		FirstDepositConfigVO config = firstDepositConfigService.firstDepositConfigQuery();
		List<SymbolGroupVO> symbolGroupVOList = JSON.parseArray(config.getVarietyRewards(), SymbolGroupVO.class);
		// 检查交易账户组是否符合条件
		if (!isGroupIncluded(symbolGroupVOList, tradeRecordsMsgDTO.getSymbolGroupId())) {
			return Boolean.TRUE;
		}
		// 获取每手金额
		BigDecimal handValue = getHandValue(symbolGroupVOList, tradeRecordsMsgDTO.getSymbolGroupId());
		FirstDepositOrderEntity orderEntity = firstDepositOrderMapper.selectByUserId(tradeRecordsMsgDTO.getUserId());
		// 检查交易条件
		if (!tradeRecordsMsgDTO.getTradeAccountId().equals(orderEntity.getTradeAccountId()) || orderEntity.getStatus().equals(Boolean.FALSE)) {
			return Boolean.TRUE;
		}
		Date now = new Date();
		// 当时时间大于活动结束时间，返回 true
		if (now.after(orderEntity.getEndTime())) {
			return Boolean.TRUE;
		}
		// 检查交易条件
		if (isTradeConditionMet(tradeRecordsMsgDTO)) {
			handleTradeVolume(tradeRecordsMsgDTO, handValue);
			// 调用处理剩余交易量的方法
			processRemainingTradeVolume(tradeRecordsMsgDTO, handValue);
		}
		return Boolean.TRUE;
	}

	// 处理剩余交易量的累加和发放
	private void processRemainingTradeVolume(TradeRecordsMsgDTO tradeRecordsMsgDTO, BigDecimal handValue) {
		FirstDepositOrderEntity orderEntity = firstDepositOrderMapper.selectByUserId(tradeRecordsMsgDTO.getUserId());
		if (orderEntity != null) {
			BigDecimal remainingVolume = orderEntity.getRemainingTradeVolume();
			// 检查是否可以发放奖励
			if (remainingVolume.compareTo(BigDecimal.ONE) >= 0) {
				// 计算可发放的整手数量
				BigDecimal fullLots = remainingVolume.divide(BigDecimal.ONE, 0, RoundingMode.DOWN);
				//实际发放手数
				BigDecimal rewardAmount = fullLots.multiply(handValue);
				// 发放奖励
				saveRewardToDatabase(tradeRecordsMsgDTO.getUserId(), tradeRecordsMsgDTO.getTradeVolume(), fullLots, tradeRecordsMsgDTO, remainingVolume);
			}
		}
	}

	private BigDecimal getHandValue(List<SymbolGroupVO> symbolGroupVOList, Long symbolGroupId) {
		return symbolGroupVOList.stream()
			.filter(group -> group.getSymbolGroupId().equals(symbolGroupId))
			.map(SymbolGroupVO::getRewardAmount)
			.findFirst()
			.orElse(BigDecimal.ZERO);
	}

	private void sleepForDelay() {
		try {
			Thread.sleep(3000);
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			log.error(e.getMessage());
		}
	}

	private boolean isGroupIncluded(List<SymbolGroupVO> symbolGroupVOList, Long symbolGroupId) {
		return symbolGroupVOList.stream()
			.anyMatch(group -> group.getSymbolGroupId().equals(symbolGroupId));
	}

	private boolean isTradeConditionMet(TradeRecordsMsgDTO tradeRecordsMsgDTO) {
		return tradeRecordsMsgDTO.getTradeVolume().equals(tradeRecordsMsgDTO.getOrderVolume());
	}

	private void handleTradeVolume(TradeRecordsMsgDTO tradeRecordsMsgDTO, BigDecimal handValue) {
		BigDecimal totalTradeVolume = tradeRecordsMsgDTO.getTradeVolume();
		BigDecimal remainingTradeVolume = getRemainingTradeVolume(tradeRecordsMsgDTO.getUserId());
		BigDecimal totalToProcess = totalTradeVolume.add(remainingTradeVolume);
		// 计算整手数量
		BigDecimal fullLots = totalToProcess.divide(BigDecimal.ONE, 0, RoundingMode.DOWN); //整手数量
		BigDecimal rewardAmount = fullLots.multiply(handValue); // 使用 handValue 计算奖励
		if (fullLots.compareTo(BigDecimal.ZERO) > 0) {
			// 发放整手奖励
			saveRewardToDatabase(tradeRecordsMsgDTO.getUserId(), rewardAmount, fullLots, tradeRecordsMsgDTO, totalToProcess);
		} else {
			// 不满一手，更新剩余交易量
			updateRemainingTradeVolume(tradeRecordsMsgDTO, totalTradeVolume);
		}
	}

	private BigDecimal getRemainingTradeVolume(Long userId) {
		FirstDepositOrderEntity orderEntity = firstDepositOrderMapper.selectByUserId(userId);
		return (orderEntity != null) ? orderEntity.getRemainingTradeVolume() : BigDecimal.ZERO;
	}

	@Transactional(rollbackFor = Exception.class)
	private void updateRemainingTradeVolume(TradeRecordsMsgDTO tradeRecordsMsgDTO, BigDecimal remainingVolume) {
		FirstDepositOrderEntity orderEntity = firstDepositOrderMapper.selectByUserId(tradeRecordsMsgDTO.getUserId());
		if (orderEntity != null) {
			orderEntity.setRemainingTradeVolume(orderEntity.getRemainingTradeVolume().add(remainingVolume));
			orderEntity.setTradeOrderNum(orderEntity.getTradeOrderNum() + 1);
			orderEntity.setTotalTradeVolume(orderEntity.getTotalTradeVolume().add(remainingVolume));
			super.updateById(orderEntity);
		}
		FirstDepositOrderDetailEntity detail = new FirstDepositOrderDetailEntity();
		detail.setActivityOrderNo(orderEntity.getActivityOrderNo());
		detail.setTradeVolume(remainingVolume);
		detail.setSettleTradeVolume(BigDecimal.ZERO);
		detail.setClaimedAmount(BigDecimal.ZERO);
		detail.setSymbol(tradeRecordsMsgDTO.getSymbol());
		detail.setSymbolGroupId(tradeRecordsMsgDTO.getSymbolGroupId());
		detail.setStatus(Boolean.TRUE);
		detail.setTradeOrderNo(String.valueOf(tradeRecordsMsgDTO.getBagOrderId()));
		detail.setSymbolGroupName(tradeRecordsMsgDTO.getSymbolGroupName());
		detail.setCreateTime(new Date());
		firstDepositOrderDetailService.saveOrUpdate(detail);
	}

	@Transactional(rollbackFor = Exception.class)
	private void saveRewardToDatabase(Long userId, BigDecimal rewardAmount, BigDecimal settleTradeVolume, TradeRecordsMsgDTO tradeRecordsMsgDTO, BigDecimal totalVolume) {
		FirstDepositOrderEntity orderEntity = firstDepositOrderMapper.selectByUserId(userId);
		if (orderEntity != null) {
			FirstDepositOrderDetailEntity detail = new FirstDepositOrderDetailEntity();
			detail.setActivityOrderNo(orderEntity.getActivityOrderNo());
			detail.setTradeVolume(tradeRecordsMsgDTO.getTradeVolume());
			detail.setSettleTradeVolume(settleTradeVolume);
			detail.setClaimedAmount(rewardAmount);
			detail.setSymbol(tradeRecordsMsgDTO.getSymbol());
			detail.setSymbolGroupId(tradeRecordsMsgDTO.getSymbolGroupId());
			detail.setStatus(Boolean.TRUE);
			detail.setTradeOrderNo(String.valueOf(tradeRecordsMsgDTO.getBagOrderId()));
			detail.setSymbolGroupName(tradeRecordsMsgDTO.getSymbolGroupName());
			detail.setCreateTime(new Date());
			firstDepositOrderDetailService.saveOrUpdate(detail);
			orderEntity.setTotalTradeVolume(orderEntity.getTotalTradeVolume().add(tradeRecordsMsgDTO.getTradeVolume()));
			orderEntity.setRemainingRewardAmount(orderEntity.getRemainingRewardAmount().subtract(rewardAmount));
			// 更新剩余交易量
			BigDecimal newRemainingVolume = totalVolume.subtract(settleTradeVolume);
			orderEntity.setRemainingTradeVolume(newRemainingVolume);
			orderEntity.setTotalClaimedAmount(orderEntity.getTotalClaimedAmount().add(rewardAmount));
			orderEntity.setTradeOrderNum(orderEntity.getTradeOrderNum() + 1);
			super.updateById(orderEntity);
			//自动审核提三方平台结余接口
			HandRechargeVO handRechargeVO = new HandRechargeVO();
			handRechargeVO.setType(MoneyRecordsType.ACTIVITY);
			handRechargeVO.setRemark("首充活动");
			handRechargeVO.setAccountId(orderEntity.getTradeAccountId());
			handRechargeVO.setMoney(rewardAmount);
			log.info("结余请求入参={}", com.alibaba.fastjson2.JSON.toJSON(handRechargeVO));
			R result = accountClient.recharge(handRechargeVO);
			log.info("结余请求结果={}", com.alibaba.fastjson2.JSON.toJSON(result));
			if (!result.isSuccess()) {
				throw new IllegalArgumentException("结余失败,请稍候再试");
			}

		}
	}


	// 辅助方法定义
	private boolean shouldCreateOrder(List<MoneyRecordsVO> records, MoneyRecordsVO record, FirstDepositConfigVO config) {
		return !CollectionUtils.isEmpty(records) && records.size() == 1 && record.getMoney().compareTo(config.getMinRechargeAmount()) >= 0;
	}

	private void createFirstDepositOrder(DepositParamVO param, MoneyRecordsVO record, FirstDepositConfigVO config, BigDecimal reward) {
		User user = userClient.userInfoById(param.getUserId()).getData();
		Date now = new Date();
		// 计算结束时间
		Calendar calendar = Calendar.getInstance();
		calendar.setTime(now);
		calendar.add(Calendar.DAY_OF_MONTH, config.getActivityDuration());
		Date endTime = calendar.getTime();
		FirstDepositOrderEntity order = new FirstDepositOrderEntity();
		order.setActivityOrderNo(IdWorker.getIdStr());
		order.setStatus(Boolean.TRUE);
		order.setCreateTime(now);
		order.setEndTime(calculateEndTime(now, config.getActivityDuration()));
		order.setCustomerUid(param.getAccount());
		order.setPhone(user.getPhone());
		order.setEmail(user.getEmail());
		order.setSignupTime(now);
		order.setEndTime(endTime);
		order.setTradeAccountId(param.getTradeAccountId());
		order.setUserId(param.getUserId());
		order.setTotalRechargeAmount(record.getMoney());
		order.setTotalClaimedAmount(BigDecimal.ZERO);
		order.setRemainingRewardAmount(reward);
		order.setTotalTradeVolume(BigDecimal.ZERO);
		order.setCustomerUid(user.getAccount());
		super.saveOrUpdate(order);
	}

	private Date calculateEndTime(Date start, int durationDays) {
		Calendar calendar = Calendar.getInstance();
		calendar.setTime(start);
		calendar.add(Calendar.DAY_OF_MONTH, durationDays);
		return calendar.getTime();
	}

	private void updateExistingOrder(FirstDepositOrderEntity order, MoneyRecordsVO record, BigDecimal reward, DepositParamVO depositParamVO) {
		if (!order.getTradeAccountId().equals(depositParamVO.getTradeAccountId())) {
			//第二次充值交易账户不是首充，不处理
			return;
		}
		//第二次还是首充，累加充值金额和赠送金额
		order.setTotalRechargeAmount(order.getTotalRechargeAmount().add(depositParamVO.getBaseReceiptAmount()));
		order.setRemainingRewardAmount(order.getRemainingRewardAmount().add(reward));
		super.saveOrUpdate(order);
	}
}
