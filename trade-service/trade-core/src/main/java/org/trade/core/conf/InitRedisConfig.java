package org.trade.core.conf;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.EventListener;
import org.trade.core.entity.BagOrderEntity;
import org.trade.core.entity.OrdersEntity;
import org.trade.core.enums.BagOrderStatus;
import org.trade.core.enums.OrderStatus;
import org.trade.core.job.CollectMonthTradeAmountCron;
import org.trade.core.service.*;

import java.util.List;

/**
 * Redis 初始化信息
 */
@Slf4j
@Configuration
public class InitRedisConfig {

	@Autowired
	private IAccountService accountService;
	@Autowired
	private IAccountGroupSymbolsService accountGroupSymbolsService;
	@Autowired
	private IHolidayService holidayService;
	@Autowired
	private IOrdersService ordersService;
	@Autowired
	private IBagOrderService bagOrderService;
	@Autowired
	private IDelayUserService delayUserService;
	@Autowired
	private ITradeRecordsService tradeRecordsService;

	@Value("${vts.license.enabled:false}")
	private boolean licenseEnabled;

	/**
	 * 缓存 Redis 初始化
	 * 最好用@EventListener，如果用@PostConstruct，首先会很被动，因为这个注解是自动识别执行方法的，如果你方法中的某些bean还未被注入的话会报空指针异常
	 */
	@EventListener(ApplicationReadyEvent.class)
	public void initRedisCache() {
		// 初始化月交易额（受 vts.license.enabled 开关控制，默认关闭）
		if (licenseEnabled) {
			CollectMonthTradeAmountCron.refreshMonthTradeAmount(tradeRecordsService);
		} else {
			log.debug("License月交易额统计已关闭 (vts.license.enabled=false)，跳过初始化");
		}

		// 初始化假期
		holidayService.clearOrUpdateRedisSymbolHoliday();
		// 初始化交易品种配置
		accountGroupSymbolsService.clearOrUpdateRedisSymbolConf();
		// 初始化延迟用户数据
		delayUserService.updateRedisDelayUser();

		// 初始化委托单数据（updateRedisOrder 在账户锁内校验状态，避免覆盖已成交/已撤单订单）
		QueryWrapper<OrdersEntity> orderQW = new QueryWrapper<>();
		orderQW.select("id", "trade_account_id");
		orderQW.eq("status", OrderStatus.ENTRUST.getCode());
		List<OrdersEntity> entrustList = ordersService.list(orderQW);
		for (OrdersEntity orders : entrustList) {
			ordersService.updateRedisOrder(orders.getId(), orders.getTradeAccountId());
		}
		log.info("更新Redis委托单数据完成！");

		// 初始化持仓单数据
		QueryWrapper<BagOrderEntity> bagOrderQW = new QueryWrapper<>();
		bagOrderQW.select("id", "trade_account_id");
		bagOrderQW.eq("status", BagOrderStatus.BAG.getCode());
		List<BagOrderEntity> bagList = bagOrderService.list(bagOrderQW);
		for (BagOrderEntity bagOrder : bagList) {
			bagOrderService.updateRedisBagOrder(bagOrder.getId(), bagOrder.getTradeAccountId());
		}
		log.info("更新Redis持仓单数据完成！");
	}

}
