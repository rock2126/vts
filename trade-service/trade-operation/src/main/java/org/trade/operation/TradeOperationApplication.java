package org.trade.operation;

import org.springblade.common.constant.AppNameConstant;
import org.springblade.core.cloud.client.BladeCloudApplication;
import org.springblade.core.launch.BladeApplication;

@BladeCloudApplication
public class TradeOperationApplication {

	public static void main(String[] args) {
		BladeApplication.run(AppNameConstant.TRADE_OPERATION, TradeOperationApplication.class, args);
	}
}
