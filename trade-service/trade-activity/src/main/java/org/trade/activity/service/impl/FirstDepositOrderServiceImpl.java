
package org.trade.activity.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.redis.lock.LockType;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.tool.api.R;
import org.springblade.system.entity.User;
import org.springblade.system.feign.IUserClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.util.Assert;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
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
import org.trade.core.vo.MoneyRecordsVO;

import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Calendar;
import java.util.Comparator;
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

	@Resource
	private TransactionTemplate transactions;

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
		return lambdaUpdate().eq(FirstDepositOrderEntity::getId, firstDepositOrderStopDTO.getId())
			.set(FirstDepositOrderEntity::getStatus, firstDepositOrderStopDTO.getStatus()).update();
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
			if (config != null) myActivityListVO.setActivityName(config.getActivityName());
			if(myActivityListVO.getEndTime().before(new Date())||myActivityListVO.getEndTime().equals(new Date())){
				myActivityListVO.setStatus(Boolean.FALSE);
			}
		});
		return myActivityPage;
	}

	@Override
	@RedisLock(value = KeyConstant.USER_CHECK_LCOK, param = "#depositParamVO.userId", type = LockType.FAIR)
	public Boolean activityOrderHandler(DepositParamVO depositParamVO) {
		FirstDepositConfigVO config = firstDepositConfigService.firstDepositConfigQuery();
		if (config == null || !Boolean.TRUE.equals(config.getActivitySwitch())) return true;

		MoneyRecordsDTO dto = new MoneyRecordsDTO();
		dto.setType(MoneyRecordsType.DEPOSIT);
		dto.setUserId(depositParamVO.getUserId());
		R<List<MoneyRecordsVO>> response = tradeMoneyRecordsClient.getUserMoneyByType(dto);
		Assert.state(response != null && response.isSuccess() && !CollectionUtils.isEmpty(response.getData()),
			"首充入金流水尚未就绪");
		var records = response.getData().stream()
			.sorted(Comparator.comparing(MoneyRecordsVO::getCreateTime).thenComparing(MoneyRecordsVO::getId)).toList();
		var first = records.get(0);
		if (!first.getAccountId().equals(depositParamVO.getTradeAccountId())) return true;
		var deposits = records.stream().filter(r -> first.getAccountId().equals(r.getAccountId()))
			.filter(r -> matchesDeposit(depositParamVO, r)).toList();
		Assert.state(!deposits.isEmpty(), "未找到对应的已入账流水");
		transactions.executeWithoutResult(tx -> {
			var order = firstDepositOrderMapper.lockByUserId(dto.getUserId());
			boolean enrolling = order == null;
			if (enrolling) {
				if (first.getMoney().compareTo(config.getMinRechargeAmount()) < 0) return;
				// A second notification can overtake the first one. Only enrol from a later
				// notification when the first posting belongs to the current configuration.
				if (!deposits.contains(first) && (config.getUpdateTime() == null
					|| first.getCreateTime().before(config.getUpdateTime())
					|| deposits.get(0).getCreateTime().getTime() - first.getCreateTime().getTime() >= TimeUnit.DAYS.toMillis(1))) return;
				order = newOrder(depositParamVO, first, config);
			}
			if (!Boolean.TRUE.equals(order.getStatus()) || !order.getTradeAccountId().equals(first.getAccountId())) return;
			long cutoff = order.getSignupTime().getTime() + TimeUnit.DAYS.toMillis(1);
			BigDecimal increase = BigDecimal.ZERO;
			if (enrolling) increase = claimDeposit(first, order.getActivityOrderNo());
			if (!enrolling && firstDepositOrderMapper.creditExists(first.getId()) == 0) {
				restoreLegacyReceipts(order, records, first, cutoff);
			}
			for (var deposit : deposits) {
				if (deposit.getCreateTime().getTime() < cutoff) {
					increase = increase.add(claimDeposit(deposit, order.getActivityOrderNo()));
				}
			}
			if (increase.signum() <= 0) return;
			BigDecimal reward = increase.multiply(config.getRewardPercentage()).movePointLeft(2)
				.setScale(8, RoundingMode.HALF_UP);
			order.setRemainingRewardAmount(order.getRemainingRewardAmount().add(reward));
			order.setTotalRechargeAmount(order.getTotalRechargeAmount().add(increase));
			int changed = enrolling ? firstDepositOrderMapper.insert(order) : firstDepositOrderMapper.updateById(order);
			Assert.state(changed == 1, "首充额度更新失败");
		});
		return true;
	}

	private void restoreLegacyReceipts(FirstDepositOrderEntity order, List<MoneyRecordsVO> records, MoneyRecordsVO first, long cutoff) {
		// The old schema retained only the credited total. Backfill only when the ledger
		// proves which deposits made up that total. A guessed match could pay twice.
		List<MoneyRecordsVO> credited;
		if (first.getMoney().compareTo(order.getTotalRechargeAmount()) == 0) {
			credited = List.of(first);
		} else {
			var eligible = records.stream().filter(r -> order.getTradeAccountId().equals(r.getAccountId())
				&& r.getMoney().signum() > 0 && r.getCreateTime().getTime() < cutoff).toList();
			credited = eligible;
			if (sumDeposits(eligible).compareTo(order.getTotalRechargeAmount()) != 0) {
				Assert.state(order.getUpdateTime() != null, "历史首充累计金额需对账");
				// MySQL timestamps have second precision. Include the entire last update second.
				long updatedSecond = order.getUpdateTime().getTime() / 1000;
				credited = eligible.stream().filter(r -> r.getCreateTime().getTime() / 1000 <= updatedSecond).toList();
			}
			Assert.state(sumDeposits(credited).compareTo(order.getTotalRechargeAmount()) == 0, "历史首充累计金额需对账");
		}
		for (var row : credited) claimDeposit(row, order.getActivityOrderNo());
	}

	private static BigDecimal sumDeposits(List<MoneyRecordsVO> rows) {
		return rows.stream().map(MoneyRecordsVO::getMoney).reduce(BigDecimal.ZERO, BigDecimal::add);
	}

	private static boolean matchesDeposit(DepositParamVO event, MoneyRecordsVO row) {
		if (row.getMoney().signum() <= 0) return false;
		if (event.getOrderNo() != null) return event.getOrderNo().equals(row.getOrderNo());
		// Older manual deposits have no order number. Reconcile only actual unkeyed
		// postings of this amount; distinct ledger IDs still have distinct receipts.
		return row.getOrderNo() == null && event.getBaseReceiptAmount() != null
			&& row.getMoney().compareTo(event.getBaseReceiptAmount()) == 0;
	}

	private BigDecimal claimDeposit(MoneyRecordsVO deposit, String orderNo) {
		if (firstDepositOrderMapper.creditExists(deposit.getId()) > 0) return BigDecimal.ZERO;
		Assert.state(firstDepositOrderMapper.recordCredit(deposit.getId(), orderNo) == 1, "入金流水登记失败");
		return deposit.getMoney();
	}

	private FirstDepositOrderEntity newOrder(DepositParamVO deposit, MoneyRecordsVO first, FirstDepositConfigVO config) {
		User user = userClient.userInfoById(deposit.getUserId()).getData();
		Calendar end = Calendar.getInstance();
		end.setTime(first.getCreateTime());
		end.add(Calendar.DAY_OF_MONTH, config.getActivityDuration());
		var order = new FirstDepositOrderEntity();
		order.setActivityOrderNo(IdWorker.getIdStr());
		order.setStatus(true);
		order.setCreateTime(new Date());
		order.setSignupTime(first.getCreateTime());
		order.setEndTime(end.getTime());
		order.setCustomerUid(user.getAccount());
		order.setPhone(user.getPhone());
		order.setEmail(user.getEmail());
		order.setTradeAccountId(first.getAccountId());
		order.setUserId(deposit.getUserId());
		order.setTotalRechargeAmount(BigDecimal.ZERO);
		order.setTotalClaimedAmount(BigDecimal.ZERO);
		order.setRemainingRewardAmount(BigDecimal.ZERO);
		order.setTotalTradeVolume(BigDecimal.ZERO);
		return order;
	}

	@Override
	@RedisLock(value = KeyConstant.USER_CHECK_LCOK, param = "#trade.userId", type = LockType.FAIR)
	public Boolean tradeOrderHandler(TradeRecordsMsgDTO trade) {
		FirstDepositConfigVO config = firstDepositConfigService.firstDepositConfigQuery();
		boolean enabled = config != null && Boolean.TRUE.equals(config.getActivitySwitch());
		if (trade.getOrderId() == null) {
			Assert.state(!enabled, "首充结算缺少平仓订单号");
			return true;
		}
		// A redelivery must finish an already reserved credit, even if the campaign was subsequently stopped.
		var pending = firstDepositOrderDetailService.getOne(Wrappers.<FirstDepositOrderDetailEntity>lambdaQuery()
			.eq(FirstDepositOrderDetailEntity::getCloseOrderId, trade.getOrderId()).eq(FirstDepositOrderDetailEntity::getStatus, false));
		if (pending == null && enabled && config.getVarietyRewards() != null) {
			var rate = JSON.parseArray(config.getVarietyRewards(), SymbolGroupVO.class).stream()
				.filter(group -> group.getSymbolGroupId().equals(trade.getSymbolGroupId()))
				.map(SymbolGroupVO::getRewardAmount).findFirst().orElse(BigDecimal.ZERO);
			if (rate.signum() > 0 && trade.getTradeVolume() != null && trade.getTradeVolume().signum() > 0
				&& trade.getOrderVolume() != null && trade.getTradeVolume().compareTo(trade.getOrderVolume()) == 0) {
				pending = transactions.execute(tx -> reserveReward(trade, rate));
			}
		}
		if (pending != null) {
			R<Boolean> result = accountClient.settleFirstDepositReward(pending.getId());
			Assert.state(result != null && result.isSuccess() && Boolean.TRUE.equals(result.getData()), "首充奖励入账未确认");
		}
		return true;
	}

	private FirstDepositOrderDetailEntity reserveReward(TradeRecordsMsgDTO trade, BigDecimal rate) {
		var order = firstDepositOrderMapper.lockByUserId(trade.getUserId());
		if (order == null || !order.getTradeAccountId().equals(trade.getTradeAccountId())) return null;
		var query = Wrappers.<FirstDepositOrderDetailEntity>lambdaQuery()
			.eq(FirstDepositOrderDetailEntity::getActivityOrderNo, order.getActivityOrderNo())
			.eq(FirstDepositOrderDetailEntity::getCloseOrderId, trade.getOrderId());
		var existing = firstDepositOrderDetailService.getOne(query);
		if (existing != null) return Boolean.FALSE.equals(existing.getStatus()) ? existing : null;
		if (!Boolean.TRUE.equals(order.getStatus()) || order.getEndTime() == null || new Date().after(order.getEndTime())) return null;
		// Old settled details used the position ID and cannot be identified by the closing order ID.
		if (trade.getBagOrderId() != null && firstDepositOrderDetailService.count(Wrappers.<FirstDepositOrderDetailEntity>lambdaQuery()
			.eq(FirstDepositOrderDetailEntity::getActivityOrderNo, order.getActivityOrderNo())
			.isNull(FirstDepositOrderDetailEntity::getCloseOrderId)
			.eq(FirstDepositOrderDetailEntity::getTradeOrderNo, trade.getBagOrderId().toString())) > 0) return null;

		BigDecimal available = order.getRemainingRewardAmount();
		BigDecimal volume = order.getRemainingTradeVolume().add(trade.getTradeVolume());
		BigDecimal lots = volume.setScale(0, RoundingMode.DOWN);
		BigDecimal amount = lots.multiply(rate).setScale(8, RoundingMode.DOWN).min(available.max(BigDecimal.ZERO));
		var detail = new FirstDepositOrderDetailEntity();
		detail.setActivityOrderNo(order.getActivityOrderNo());
		detail.setCloseOrderId(trade.getOrderId());
		detail.setTradeOrderNo(trade.getBagOrderId() == null ? null : trade.getBagOrderId().toString());
		detail.setSymbol(trade.getSymbol());
		detail.setSymbolGroupId(trade.getSymbolGroupId());
		detail.setSymbolGroupName(trade.getSymbolGroupName());
		detail.setTradeVolume(trade.getTradeVolume());
		detail.setSettleTradeVolume(lots);
		detail.setClaimedAmount(amount);
		detail.setStatus(amount.signum() == 0);
		detail.setCreateTime(new Date());
		Assert.state(firstDepositOrderDetailService.save(detail), "首充结算明细保存失败");
		order.setRemainingRewardAmount(available.subtract(amount));
		order.setTradeOrderNum(order.getTradeOrderNum() + 1);
		order.setTotalTradeVolume(order.getTotalTradeVolume().add(trade.getTradeVolume()));
		order.setRemainingTradeVolume(volume.subtract(lots));
		Assert.state(firstDepositOrderMapper.updateById(order) == 1, "首充额度预留失败");
		return amount.signum() > 0 ? detail : null;
	}
}
