package org.trade.core.job;

import com.xxl.job.core.biz.model.ReturnT;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.redis.lock.LockType;
import org.springblade.core.redis.lock.RedisLock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.trade.core.service.IHolidayService;

/**
 * 假期更新
 */
@Slf4j
@Component
public class HolidayJobHandler {

	public static final String LOCK_KEY = "lock:core:job:holiday-update";

	@Autowired
	private IHolidayService holidayService;

	/**
	 * 每天凌晨0点更新假期
	 */
	@XxlJob("holidayUpdate")
	@RedisLock(value = LOCK_KEY, waitTime = 0, leaseTime = -1, type = LockType.REENTRANT)
	public ReturnT<String> holidayUpdate(String param) {
		// 清理并更新交易品种假期
		holidayService.clearOrUpdateRedisSymbolHoliday();
		return ReturnT.SUCCESS;
	}

}
