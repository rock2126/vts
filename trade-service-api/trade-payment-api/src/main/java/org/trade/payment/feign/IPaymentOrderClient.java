package org.trade.payment.feign;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springblade.core.mp.support.Query;
import org.springframework.web.bind.annotation.RequestParam;
import org.trade.payment.dto.*;
import org.trade.payment.vo.*;
import org.springblade.common.constant.AppNameConstant;
import org.springblade.core.tool.api.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.cloud.openfeign.SpringQueryMap;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

/**
 * 支付出单Feign接口类
 */
@FeignClient(
	value = AppNameConstant.TRADE_PAY
)
public interface IPaymentOrderClient {

	/**
	 * 接口前缀
	 */
	String API_PREFIX = "/paymentApi/paymentOrder";


	/**
	 * 入金列表
	 * @return
	 */
	@GetMapping(API_PREFIX + "/depositOrderPageList")
	R<Page<DepositOrderCPageVO>> depositOrderPageList(@SpringQueryMap  DepositOrderReqDTO depositOrderReqDTO);


	/**
	 * 入金明细列表
	 * @return
	 */
	@GetMapping(API_PREFIX + "/depositOrderDetailPageList")
	R<Page<DepositOrderDetailCPageVO>> depositOrderDetailPageList(@SpringQueryMap DepositOrderDetailReqDTO depositOrderDetailReqDTO);


	/**
	 * 出金列表
	 * @return
	 */
	@GetMapping(API_PREFIX + "/withdrawalOrderPageList")
	R<Page<WithdrawalOrderCPageVO>> withdrawalOrderPageList(@SpringQueryMap WithdrawalOrderReqDTO withdrawalOrderReqDTO);

	/**
	 * 出金明细列表
	 * @return
	 */
	@GetMapping(API_PREFIX + "/withdrawalOrderDetailPageList")
	R<Page<WithdrawalOrderDetailCPageVO>> withdrawalOrderDetailPageList(@SpringQueryMap WithdrawalOrderDetailReqDTO withdrawalOrderDetailReqDTO);

	/**
	 * 出入金人数，总额报表数据
	 * @param dwReportReqDTO
	 * @return
	 */
	@GetMapping(API_PREFIX + "/getDwReportData")
	R<List<DwReportVO>> getDwReportData(@SpringQueryMap DwReportReqDTO dwReportReqDTO);
}
