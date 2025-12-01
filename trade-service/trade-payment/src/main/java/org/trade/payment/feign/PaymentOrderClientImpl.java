package org.trade.payment.feign;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.AllArgsConstructor;
import org.springblade.core.tool.api.R;
import org.springframework.cloud.openfeign.SpringQueryMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.trade.payment.dto.*;
import org.trade.payment.service.IDepositOrderService;
import org.trade.payment.service.IWithdrawalOrderService;
import org.trade.payment.vo.*;

import java.util.List;


/**
 * 对外feign接口实现
 */
@RestController
@AllArgsConstructor
public class PaymentOrderClientImpl implements IPaymentOrderClient {

	private final IWithdrawalOrderService withdrawalOrderService;

	private final IDepositOrderService depositOrderService;



	@Override
	@GetMapping(API_PREFIX + "/depositOrderPageList")
	public R<Page<DepositOrderCPageVO>> depositOrderPageList(DepositOrderReqDTO depositOrderReqDTO) {
		return R.data(depositOrderService.depositCrmOrderPageList(depositOrderReqDTO));
	}

	@Override
	@GetMapping(API_PREFIX + "/depositOrderDetailPageList")
	public R<Page<DepositOrderDetailCPageVO>> depositOrderDetailPageList(DepositOrderDetailReqDTO depositOrderDetailReqDTO) {
		return R.data(depositOrderService.depositOrderDetailPageList(depositOrderDetailReqDTO));
	}

	@Override
	@GetMapping(API_PREFIX + "/withdrawalOrderPageList")
	public R<Page<WithdrawalOrderCPageVO>> withdrawalOrderPageList(WithdrawalOrderReqDTO withdrawalOrderReqDTO) {
		Page<WithdrawalOrderCPageVO> page = withdrawalOrderService.withdrawalCrmOrderPageList(withdrawalOrderReqDTO);
		return R.data(page);
	}

	@Override
	@GetMapping(API_PREFIX + "/withdrawalOrderDetailPageList")
	public R<Page<WithdrawalOrderDetailCPageVO>> withdrawalOrderDetailPageList(WithdrawalOrderDetailReqDTO withdrawalOrderDetailReqDTO) {
		return R.data(withdrawalOrderService.withdrawalOrderDetailPageList(withdrawalOrderDetailReqDTO));
	}

	@Override
	public R<List<DwReportVO>> getDwReportData(DwReportReqDTO dwReportReqDTO) {
		return R.data(withdrawalOrderService.getDwReportData(dwReportReqDTO));
	}
}
