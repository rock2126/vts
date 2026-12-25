package org.trade.payment.job;

import com.xxl.job.core.biz.model.ReturnT;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.redis.lock.LockType;
import org.springblade.core.redis.lock.RedisLock;
import org.springframework.stereotype.Component;
import org.trade.payment.dto.ReceiveResouceDTO;
import org.trade.payment.enums.ReceiveEnum;
import org.trade.payment.service.IDepositOrderService;

import jakarta.annotation.Resource;
import java.math.BigDecimal;


/**
 * 更新过期的订单钱包地址
 */
@Slf4j
@Component
public class DepositOrderJobHandler {

	public static final String LOCK_UPDATE_ORDER_STATUS = "lock:payment:job:update-order-status";
	public static final String LOCK_UPDATE_OTC_ORDER_STATUS = "lock:payment:job:update-otc-order-status";
	public static final String LOCK_UPDATE_RESOURCE_STATUS = "lock:payment:job:update-resource-status";

	@Resource
	private IDepositOrderService depositOrderService;


	/**
	 * 更新入金订单状态为失败(后面迭代为延时队列)
	 * @param param
	 * @return
	 * @throws Exception
	 */
	@XxlJob("updateOrdertatus")
	@RedisLock(value = LOCK_UPDATE_ORDER_STATUS, waitTime = 0, leaseTime = -1, type = LockType.REENTRANT)
	public ReturnT<String> updateOrdertatus(String param) throws Exception {
		depositOrderService.updateOrdertatus(param);
		return ReturnT.SUCCESS;
	}

	/**
	 * 24小时还没提交凭证，置为失败
	 * @param param
	 * @return
	 * @throws Exception
	 */
	@XxlJob("updateOtcOrdertatus")
	@RedisLock(value = LOCK_UPDATE_OTC_ORDER_STATUS, waitTime = 0, leaseTime = -1, type = LockType.REENTRANT)
	public ReturnT<String> updateOtcOrdertatus(String param) throws Exception {
		depositOrderService.updateOtcOrdertatus(param);
		return ReturnT.SUCCESS;
	}


	@XxlJob("updateResourceStatus")
	@RedisLock(value = LOCK_UPDATE_RESOURCE_STATUS, waitTime = 0, leaseTime = -1, type = LockType.REENTRANT)
	public ReturnT<String> updateResourceStatus(String param) throws Exception {
		depositOrderService.updateResourceStatus(param);
		return ReturnT.SUCCESS;
	}





}
