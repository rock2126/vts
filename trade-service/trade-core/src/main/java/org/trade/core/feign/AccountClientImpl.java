package org.trade.core.feign;

import org.trade.core.serviceUtils.ICommonService;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import io.jsonwebtoken.lang.Assert;
import io.undertow.security.idm.Account;
import lombok.AllArgsConstructor;
import org.springblade.common.constant.RedisLockConstant;
import org.springblade.common.utils.I18nUtil;
import org.springblade.core.redis.cache.BladeRedis;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.api.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springblade.common.constant.RedisKey;
import org.trade.core.entity.AccountEntity;
import org.trade.core.entity.MoneyRecordsEntity;
import org.trade.core.enums.AccountStatus;
import org.trade.core.service.IAccountService;
import org.trade.core.service.IMoneyRecordsService;
import org.trade.core.service.FirstDepositRewardPostingService;
import org.trade.core.service.PaymentPostingService;
import org.trade.core.serviceUtils.ICacheService;
import org.trade.core.vo.AccountUnsealSocialVO;
import org.trade.core.vo.SocialProfitVO;
import org.trade.core.vo.HandRechargeVO;
import org.trade.core.vo.PayAccountChangeVO;
import org.trade.core.vo.detail.AccountCountVO;
import org.trade.core.vo.page.AccountPageVO;
import org.trade.core.vo.save.AccountCreateVO;
import org.trade.core.vo.save.AccountUpdateVO;

import java.util.List;

@RestController
@AllArgsConstructor
public class AccountClientImpl implements IAccountClient {

	@Autowired
	private ICacheService cacheService;
	@Autowired
	private IAccountService accountService;
	@Autowired
	private IMoneyRecordsService moneyRecordsService;
	@Autowired
	private BladeRedis bladeRedis;
	@Autowired
	private PaymentPostingService paymentPostingService;

	@Autowired
	private FirstDepositRewardPostingService firstDepositRewards;

	@Override
	public R<Boolean> settleFirstDepositReward(Long detailId) {
		firstDepositRewards.post(detailId);
		return R.data(true);
	}

	@Autowired
	private ICommonService accountPermissions;

	@Override
	public R<Boolean> canViewAccount(Long accountId, String authorization) {
		return R.data(accountPermissions.operateAccountAuth(accountId));
	}

	/**
	 * 支付账户金额
	 * @param payAccountChangeVO
	 * @return
	 */
	@Override
	@PostMapping(API_PREFIX + "/payAccountChange")
	public R<AccountEntity> payAccountChange(@RequestBody PayAccountChangeVO payAccountChangeVO) {
		AccountEntity accountEntity = paymentPostingService.post(payAccountChangeVO);
		return R.data(accountEntity);
	}


	/**
	 * 创建交易账户
	 * @param accountCreate
	 * @return
	 */
	@Override
	@PostMapping(API_PREFIX + "/addAccount")
	public R<AccountEntity> addAccount(@RequestBody AccountCreateVO accountCreate) {
		return R.data(accountService.addAccount(accountCreate));
	}

	/**
	 * 查询交易账户信息
	 * @param accountId
	 * @return
	 */
	@Override
	@GetMapping(API_PREFIX + "/getAccount")
	public R<AccountEntity> getAccount(@RequestParam("accountId") Long accountId) {
		return R.data(accountService.getAccount(accountId));
	}

	/**
	 * 查询交易账户详情信息
	 * @param accountId
	 * @return
	 */
	@Override
	@GetMapping(API_PREFIX + "/getAccountDetail")
	public R<AccountPageVO> getAccountDetail(@RequestParam("accountId") Long accountId) {
		return R.data(accountService.getAccountDetail(accountId));
	}

	/**
	 * 客户交易账户
	 * @param clientId
	 * @return
	 */
	@Override
	@GetMapping(API_PREFIX + "/getClientAccount")
	public R<List<AccountEntity>> getClientAccount(Long clientId) {
		QueryWrapper<AccountEntity> queryWrapper = new QueryWrapper();
		queryWrapper.eq("client_id", clientId);
		queryWrapper.eq("is_deleted", 0);
		List<AccountEntity> list = accountService.list(queryWrapper);
		return R.data(list);
	}

	/**
	 * 交易账户统计
	 * @param clientId
	 * @return
	 */
	@Override
	@GetMapping(API_PREFIX + "/accountCount")
	public R<List<AccountCountVO>> accountCount(@RequestParam("clientId") Long clientId) {
		return R.data(accountService.accountCount(null, clientId));
	}

	/**
	 * 开启跟单
	 * @param accountUnsealFollow
	 * @return
	 */
	@Override
	@PostMapping(API_PREFIX + "/unsealFollow")
	public R unsealFollow(@RequestBody AccountUnsealSocialVO accountUnsealFollow) {
		AccountEntity account = accountService.getAccount(accountUnsealFollow.getAccountId());
		Assert.isTrue(account.getStatus() == AccountStatus.ENABLE, I18nUtil.language("core.account_cannot_open_follow"));
		// 存储redis跟单信息
		JSONObject followAccountJson = new JSONObject();
		followAccountJson.put("profit", accountUnsealFollow.getProfit());
		followAccountJson.put("stopLoss", accountUnsealFollow.getStopLoss());
		followAccountJson.put("takeProfit", accountUnsealFollow.getTakeProfit());
		bladeRedis.getHashOps().put(RedisKey.FOLLOW_ACCOUNT_INFO, String.valueOf(accountUnsealFollow.getAccountId()), JSON.toJSONString(followAccountJson));
		// 修改交易账号状态
		AccountUpdateVO accountUpdate = new AccountUpdateVO();
		accountUpdate.setId(accountUnsealFollow.getAccountId());
		accountUpdate.setStatus(AccountStatus.FOLLOW);
		return R.status(accountService.accountUpdateLock(accountUpdate));
	}

	/**
	 * 关闭跟单
	 * @param accountId
	 * @return
	 */
	@Override
	@PostMapping(API_PREFIX + "/closeFollow")
	public R closeFollow(@RequestParam("accountId") Long accountId) {
		AccountEntity account = accountService.getAccount(accountId);
		Assert.isTrue(account.getStatus() == AccountStatus.FOLLOW, I18nUtil.language("core.account_cannot_close_follow"));
		// 删除redis跟单信息
		bladeRedis.getHashOps().delete(RedisKey.FOLLOW_ACCOUNT_INFO, String.valueOf(accountId));
		// 修改交易账号状态
		AccountUpdateVO accountUpdate = new AccountUpdateVO();
		accountUpdate.setId(accountId);
		accountUpdate.setStatus(AccountStatus.ENABLE);
		return R.status(accountService.accountUpdateLock(accountUpdate));
	}

	/**
	 * 跟单分润
	 * @param followProfitVO
	 * @return
	 */
	@Override
	@PostMapping(API_PREFIX + "/followProfit")
	public R followProfit(@RequestBody SocialProfitVO followProfitVO) {
		return R.status(accountService.followProfit(followProfitVO));
	}

	@Override
	public R recharge(HandRechargeVO handRechargeVO) {
		if (handRechargeVO.getOrderNo() != null && !handRechargeVO.getOrderNo().isBlank()) {
			long existing = moneyRecordsService.count(new QueryWrapper<MoneyRecordsEntity>()
				.eq("account_id", handRechargeVO.getAccountId())
				.eq("type", handRechargeVO.getType().getCode())
				.eq("order_no", handRechargeVO.getOrderNo()));
			if (existing > 0) {
				return R.status(true);
			}
		}
		AccountEntity accountEntity = accountService.accountChangeLock(
			handRechargeVO.getAccountId(),
			handRechargeVO.getType(),
			handRechargeVO.getMoney(),
			handRechargeVO.getRemark(),
			AuthUtil.getUserAccount(),
			handRechargeVO.getOrderNo()
		);
		boolean recharge = accountEntity != null;
		return R.status(recharge);
	}

}
