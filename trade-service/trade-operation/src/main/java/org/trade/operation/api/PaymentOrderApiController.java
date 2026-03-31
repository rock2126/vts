package org.trade.operation.api;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.tool.api.R;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.trade.operation.service.IClientService;
import org.trade.operation.service.ITradeMoneyRecordsService;
import org.trade.operation.util.DateUtil;
import org.trade.operation.vo.UserIncominInfo;
import org.trade.operation.dto.DepositOrderDetailReqDTO;
import org.trade.operation.dto.DepositOrderReqDTO;
import org.trade.operation.dto.WithdrawalOrderDetailReqDTO;
import org.trade.operation.dto.WithdrawalOrderReqDTO;
import org.trade.operation.vo.DepositOrderCPageVO;
import org.trade.operation.vo.DepositOrderDetailCPageVO;
import org.trade.operation.vo.WithdrawalOrderCPageVO;
import org.trade.operation.vo.WithdrawalOrderDetailCPageVO;

import jakarta.validation.Valid;
import java.util.HashMap;
import java.util.Map;

@RestController
@AllArgsConstructor
@RequestMapping("operationApi/client")
@Tag(name = "客户统计API", name = "客户统计API")
public class PaymentOrderApiController {

	private final IClientService clientService;

	private final ITradeMoneyRecordsService tradeMoneyRecordsService;



	@GetMapping("/depositOrderDetailPageList")
	@Operation(summary = "入金统计明细", description = "")
	R<Page<DepositOrderCPageVO>> depositOrderDetailPageList(@Valid DepositOrderReqDTO depositOrderReqDTO, Query query) {
		return R.data(tradeMoneyRecordsService.depositCrmOrderPageList(Condition.getPage(query),depositOrderReqDTO));
	}


	@GetMapping("/depositOrderPageList")
	@Operation(summary = "入金统计", description = "")
	R<Page<DepositOrderDetailCPageVO>> depositOrderDetailPageList(DepositOrderDetailReqDTO depositOrderDetailReqDTO, Query query) {
		return R.data(tradeMoneyRecordsService.depositOrderDetailPageList(Condition.getPage(query),depositOrderDetailReqDTO));
	}



	@GetMapping("/withdrawalOrderDetailPageList")
	@Operation(summary = "出金统计明细", description = "")
	R<Page<WithdrawalOrderCPageVO>> withdrawalOrderDetailPageList(@Valid WithdrawalOrderReqDTO withdrawalOrderReqDTO, Query query) {
		return R.data(tradeMoneyRecordsService.withdrawalCrmOrderPageList(Condition.getPage(query),withdrawalOrderReqDTO));
	}


	@GetMapping("/withdrawalOrderPageList")
	@Operation(summary = "出金统计", description = "")
	R<Page<WithdrawalOrderDetailCPageVO>> withdrawalOrderDetailPageList(WithdrawalOrderDetailReqDTO withdrawalOrderDetailReqDTO, Query query) {
		return R.data(tradeMoneyRecordsService.withdrawalOrderDetailPageList(Condition.getPage(query),withdrawalOrderDetailReqDTO));
	}


	@Deprecated
	@GetMapping("/userIncominInfo")
	@ApiOperationSupport(order = 3)
	@Operation(summary = "入金明细(废弃)")
	public R<IPage<UserIncominInfo>> findUserIncominInfo(@Parameter(description = "开始时间:yyyy-MM-dd", required = false) String startTime,
														 @Parameter(description = "结束时间:yyyy-MM-dd", required = false) String endTime,
														 @Parameter(description = "交易账号ID", required = false)String tradeAccountId,
														 @Parameter(description = "账号ID", required = false)String clientId,
														 @Parameter(description = "渠道ID", required = false)String channelId,
														 @Parameter(description = "交易账号", required = false)String account,
														 Query query){
		Map map = new HashMap();
		DateUtil.formatDate(startTime,endTime,map);
		if (StringUtils.isNotEmpty(channelId)) map.put("channelId",channelId);
		if (StringUtils.isNotEmpty(tradeAccountId)) map.put("tradeAccountId",tradeAccountId);
		if (StringUtils.isNotEmpty(clientId)) map.put("clientId",clientId);
		if (StringUtils.isNotEmpty(account)) map.put("account",account);
		return R.data(clientService.findUserIncoinInfo(Condition.getPage(query),map));
	}

}
