package org.trade.core.feign;

import org.springblade.core.launch.constant.TokenConstant;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springblade.common.constant.AppNameConstant;
import org.springblade.core.tool.api.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.trade.core.entity.AccountEntity;
import org.trade.core.vo.AccountUnsealSocialVO;
import org.trade.core.vo.SocialProfitVO;
import org.trade.core.vo.HandRechargeVO;
import org.trade.core.vo.PayAccountChangeVO;
import org.trade.core.vo.detail.AccountCountVO;
import org.trade.core.vo.page.AccountPageVO;
import org.trade.core.vo.save.AccountCreateVO;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

/**
 * 交易账户 Feign接口类
 */
@FeignClient(
	value = AppNameConstant.TRADE_CORE
)
public interface IAccountClient {

	/**
	 * 接口前缀
	 */
	String API_PREFIX = "/coreFeign/account";

	/** 使用连接所属用户的凭据，复用交易服务的账户访问权限。 */
	@GetMapping(API_PREFIX + "/canViewAccount")
	R<Boolean> canViewAccount(@RequestParam("accountId") Long accountId,
		@RequestHeader(TokenConstant.AUTH_HEADER) String authorization);

	/**
	 * 支付账户金额
	 * @param payAccountChangeVO
	 * @return
	 */
	@PostMapping(API_PREFIX + "/payAccountChange")
	R<AccountEntity> payAccountChange(@RequestBody PayAccountChangeVO payAccountChangeVO);

	/**
	 * 创建交易账户
	 * @param accountCreate
	 * @return
	 */
	@PostMapping(API_PREFIX + "/addAccount")
	R<AccountEntity> addAccount(@RequestBody AccountCreateVO accountCreate);

	/**
	 * 查询交易账户信息
	 * @param accountId
	 * @return
	 */
	@GetMapping(API_PREFIX + "/getAccount")
	R<AccountEntity> getAccount(@RequestParam("accountId") Long accountId);

	/**
	 * 查询交易账户详情信息
	 * @param accountId
	 * @return
	 */
	@GetMapping(API_PREFIX + "/getAccountDetail")
	R<AccountPageVO> getAccountDetail(@RequestParam("accountId") Long accountId);

	/**
	 * 客户交易账户
	 * @param clientId
	 * @return
	 */
	@GetMapping(API_PREFIX + "/getClientAccount")
	R<List<AccountEntity>> getClientAccount(@RequestParam("clientId") Long clientId);

	/**
	 * 交易账户统计
	 * @param clientId
	 * @return
	 */
	@GetMapping(API_PREFIX + "/accountCount")
	R<List<AccountCountVO>> accountCount(@RequestParam("clientId") Long clientId);

	/**
	 * 开启跟单
	 * @param accountUnsealFollowVO
	 * @return
	 */
	@PostMapping(API_PREFIX + "/unsealFollow")
	R unsealFollow(@RequestBody AccountUnsealSocialVO accountUnsealFollowVO);

	/**
	 * 关闭跟单
	 * @param accountId
	 * @return
	 */
	@PostMapping(API_PREFIX + "/closeFollow")
	R closeFollow(@RequestParam("accountId") Long accountId);

	/**
	 * 跟单分润
	 * @param followProfitVO
	 * @return
	 */
	@PostMapping(API_PREFIX + "/followProfit")
	R followProfit(@RequestBody SocialProfitVO followProfitVO);

	@PostMapping(API_PREFIX + "/settleFirstDepositReward")
	R<Boolean> settleFirstDepositReward(@RequestParam("detailId") Long detailId);

	@PostMapping(API_PREFIX + "/recharge")
	public R recharge(@Valid @RequestBody HandRechargeVO handRechargeVO);
}
