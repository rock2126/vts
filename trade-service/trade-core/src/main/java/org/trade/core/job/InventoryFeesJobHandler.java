package org.trade.core.job;


import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.xxl.job.core.biz.model.ReturnT;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.trade.core.entity.BagOrderEntity;
import org.trade.core.enums.BagOrderStatus;
import org.trade.core.service.IBagOrderService;

import java.util.List;

/**
 * 库存费定时任务
 */
@Slf4j
@Component
public class InventoryFeesJobHandler {

	@Autowired
	private IBagOrderService bagOrderService;

	/**
	 * 定时计算库存费 [每天凌晨1点]
	 */
	@XxlJob("computeInventoryFees")
	public ReturnT<String> computeInventoryFees(String param) throws Exception {
		// 查询所有持仓中订单
		QueryWrapper<BagOrderEntity> qwBagOrder = new QueryWrapper<>();
		qwBagOrder.select("id", "trade_account_id");
		qwBagOrder.eq("status", BagOrderStatus.BAG.getCode());
		List<BagOrderEntity> bagOrderList = bagOrderService.list(qwBagOrder);

		List<Long> failed = new java.util.ArrayList<>();
		for (BagOrderEntity bagOrder : bagOrderList) {
			try {
				bagOrderService.recordInventoryFeesLock(bagOrder.getId(), bagOrder.getTradeAccountId());
			} catch (Exception failure) {
				failed.add(bagOrder.getId());
				log.error("Inventory fee settlement failed position={}", bagOrder.getId(), failure);
			}
		}
		if (!failed.isEmpty()) throw new IllegalStateException("Inventory fee settlement failed for positions " + failed);
		return ReturnT.SUCCESS;
	}
}
