package org.trade.operation.job;

import com.alibaba.csp.sentinel.util.StringUtil;
import com.xxl.job.core.biz.model.ReturnT;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.trade.operation.entity.StatUserEntity;
import org.trade.operation.service.IOperationUserDaymoneyService;
import org.trade.operation.service.IProfitService;
import org.trade.operation.service.IStatUserService;
import org.trade.operation.util.DateUtil;

import java.util.Date;


/**
 * 更新过期的订单钱包地址
 */
@Slf4j
@Component
public class OperationJobHandler {
	@Autowired
	private IStatUserService statUserService;

	@Autowired
	private IOperationUserDaymoneyService operationUserDaymoneyService;

	@Autowired
	private IProfitService iProfitService;


	/**
	 * 定时获取天的数据统计
	 *
	 * @param param
	 * @return
	 * @throws Exception
	 * @Scheduled(cron = "57 * * * * ?")
	 */
	@XxlJob("getOperationByDay")
	public ReturnT<String> getOperationByDay(String param) throws Exception {
		param = XxlJobHelper.getJobParam();
		if (StringUtil.isEmpty(param)) {
			param = DateUtil.getCurrentDate();
		}
		StatUserEntity statUserEntity = statUserService.findStatUserDay(param);
		StatUserEntity dataEntity = statUserService.findByDateStr(statUserEntity.getShowDateStr());
		if (dataEntity != null) {
			statUserEntity.setId(dataEntity.getId());
		}
		statUserEntity.setType(10);
		statUserEntity.setCreateTime(new Date());
		statUserEntity.setPlatformProfit(iProfitService.platformProfit()); //从 radis 中获取平台浮动盈亏
		statUserService.saveOrUpdate(statUserEntity);
		return ReturnT.SUCCESS;
	}


	/**
	 * 定时获取月的数据统计
	 *
	 * @Scheduled(cron = "57 * * * * ?")
	 */
	@XxlJob("getOperationByMonth")
	public ReturnT<String> getOperationByMonth(String param) {
		StatUserEntity statUserEntity = statUserService.findStatUserMonth();
		StatUserEntity dataEntity = statUserService.findByDateStr(statUserEntity.getShowDateStr());
		if (dataEntity != null) {
			statUserEntity.setId(dataEntity.getId());
		}
		statUserEntity.setType(20);
		statUserEntity.setCreateTime(new Date());
		statUserEntity.setPlatformProfit(iProfitService.platformProfit()); //从 radis 中获取平台浮动盈亏
		statUserService.saveOrUpdate(statUserEntity);
		return ReturnT.SUCCESS;
	}

	/**
	 * @Scheduled(cron = "53 59 23 * * ?")
	 */
	@XxlJob("inserDayUserMoney")
	public ReturnT<String> inserDayUserMoney(String param) {
		operationUserDaymoneyService.insertByDay();
		return ReturnT.SUCCESS;
	}


}
