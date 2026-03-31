package org.trade.operation.api;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.tool.api.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.Assert;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.trade.core.entity.TradeRecordsEntity;
import org.trade.core.enums.BagOrderStatus;
import org.trade.core.enums.OrderStatus;
import org.trade.operation.entity.TradeBagOrderEntity;
import org.trade.operation.entity.TradeMoneyRecordsEntity;
import org.trade.operation.entity.TradeOrdersEntity;
import org.trade.operation.enums.PreferenceSymbolType;
import org.trade.operation.enums.RecordsType;
import org.trade.operation.service.*;
import org.trade.operation.util.DateUtil;
import org.trade.operation.vo.*;

import jakarta.servlet.http.HttpSession;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Created by lwb on 2024/9/6.
 * 客户统计API controller
 */
@RestController
@AllArgsConstructor
@RequestMapping("operationApi/client")
@Tag(name = "客户统计API", name = "客户统计API")
public class ClientStatApiController {

	@Autowired
	private IClientService clientService;
	@Autowired
	private ITradingService tradingService;

	@Autowired
	private ITradeOrdersService tradeOrdersService;

	@Autowired
	private ITradeBagOrderService tradeBagOrderService;

	@Autowired
	private ITradeMoneyRecordsService tradeMoneyRecordsService;

	@Autowired
	private IOperationUserDaymoneyService operationUserDaymoneyService;

	@Autowired
	private ITradeRecordsService tradeRecordsService;

	@GetMapping("/findClient")
	@ApiOperationSupport(order = 1)
	@Operation(summary = "查询客户信息")
	public R<UserClientInfoVO> findClient(@Parameter(description = "用户ID", required = true)@RequestParam(name = "clientId",required = true)String clientId){
		return R.data(clientService.findClient(clientId));
	}


	@GetMapping("/findAccount")
	@ApiOperationSupport(order = 2)
	@Operation(summary = "查询账户信息")
	public R<IPage<StatUserAccountVO>> findAccount(@Parameter(description = "用户ID", required = true) @RequestParam(name = "clientId" ,required = true) String clientId,
											  		@Parameter(description = "用户分组ID", required = false)String accountGroupId,
												   @Parameter(description = "账户ID", required = false)String tradeAccountId,
												  Query query){
		Map map = new HashMap();
		if (StringUtils.isNotEmpty(clientId)) map.put("clientId",clientId);
		if (StringUtils.isNotEmpty(accountGroupId)) map.put("accountGroupId",accountGroupId);
		if (StringUtils.isNotEmpty(tradeAccountId)) map.put("tradeAccountId",tradeAccountId);
		return R.data(clientService.findUserAccount(Condition.getPage(query),map));
	}

	@GetMapping("/userDealHour")
	@ApiOperationSupport(order = 2)
	@Operation(summary = "用户交易时间活跃统计")
	public R<UserDealHourVO> userDealHour(@Parameter(description = "账户ID", required = true) @RequestParam(name = "clientId" ,required = true)String clientId){
		return R.data(clientService.userDealHour(clientId));
	}

	@GetMapping("/findOrderBySymbol")
	@ApiOperationSupport(order = 2)
	@Operation(summary = "统计用户交易偏好")
	public R<List<Map>> findOrderBySymbol(@Parameter(description = "账户ID", required = true)@RequestParam(name = "clientId")String clientId,
										  @Parameter(description = "交易类型", required = false)@RequestParam(name = "preferenceSymbolType",required = false) PreferenceSymbolType preferenceSymbolType
										  ){
		Map map = new HashMap();
		map.put("clientId",clientId);
		if(preferenceSymbolType == null){
			map.put("preferenceSymbolType",PreferenceSymbolType.AMOUNT.getType());
		}else {
			map.put("preferenceSymbolType",preferenceSymbolType.getType());
		}
		return R.data(tradingService.findGMV(map));
	}

	@GetMapping("/findOrderCloseMinis")
	@ApiOperationSupport(order = 2)
	@Operation(summary = "统计用户合约交易时长")
	public R<AccountCloseMinisVO> findOrderCloseMinis(@Parameter(description = "账户ID", required = true) @RequestParam(name = "clientId") String clientId,
													  @Parameter(description = "是否计算盈利", required = false) Boolean isProfit
													  ){
		Map map = new HashMap();
		map.put("clientId",clientId);
		if(isProfit != null) map.put("isProfit",isProfit);

		return R.data(clientService.findOrderCloseMinis(map));
	}

	@GetMapping("/positions")
	@ApiOperationSupport(order = 3)
	@Operation(summary = "交易信息-持仓列表/成交历史")
	public R<IPage<TradeBagOrderEntity>> positions(@Parameter(description = "开始时间:yyyy-MM-dd", required = false) String startTime,
												   @Parameter(description = "结束时间:yyyy-MM-dd", required = false) String endTime,
												   @Parameter(description = "交易状态", required = false) @RequestParam(required = false) BagOrderStatus status,
												   @Parameter(description = "账户类型", required = false)String accountGroupId,
												   @Parameter(description = "交易账号", required = false)String tradeAccountId,
												   @Parameter(description = "账户ID", required = false)String clientId,
												   Query query){
		Map map = new HashMap();
		DateUtil.formatDate(startTime,endTime,map);
		if (StringUtils.isNotEmpty(accountGroupId)) map.put("accountGroupId",accountGroupId);
		if (StringUtils.isNotEmpty(tradeAccountId)) map.put("tradeAccountId",tradeAccountId);
		if (StringUtils.isNotEmpty(clientId)) map.put("clientId",clientId);
		if (status != null){
			map.put("status",status.getCode());
		}
		return R.data(tradeBagOrderService.findBagOrderByPage(Condition.getPage(query),map));
	}



	@GetMapping("/currentOrder")
	@ApiOperationSupport(order = 4)
	@Operation(summary = "交易信息-当前委托")
	public R<IPage<TradeOrdersEntity>> currentOrder(@Parameter(description = "开始时间:yyyy-MM-dd", required = false) String startTime,
													@Parameter(description = "结束时间:yyyy-MM-dd", required = false) String endTime,
													@Parameter(description = "账户类型", required = false)String accountGroupId,
													@Parameter(description = "交易账号", required = false)String tradeAccountId,
													@Parameter(description = "账号ID", required = false)String clientId,
													Query query){

		Map map = new HashMap();
		DateUtil.formatDate(startTime,endTime,map);
		if (StringUtils.isNotEmpty(accountGroupId)) map.put("accountGroupId",accountGroupId);
		if (StringUtils.isNotEmpty(tradeAccountId)) map.put("tradeAccountId",tradeAccountId);
		if (StringUtils.isNotEmpty(clientId)) map.put("clientId",clientId);

		return R.data(tradeOrdersService.currentOrder(Condition.getPage(query), map));
	}

	@GetMapping("/historyOrder")
	@ApiOperationSupport(order = 5)
	@Operation(summary = "交易信息-历史委托")
	public R<IPage<TradeOrdersEntity>> historyOrder(@Parameter(description = "开始时间:yyyy-MM-dd", required = false) String startTime,
													@Parameter(description = "结束时间:yyyy-MM-dd", required = false) String endTime,
													@Parameter(description = "账户类型", required = false)String accountGroupId,
													@Parameter(description = "交易账号", required = false)String tradeAccountId,
													@Parameter(description = "账号ID", required = false)String clientId,
													Query query){

		Map map = new HashMap();
		DateUtil.formatDate(startTime,endTime,map);
		if (StringUtils.isNotEmpty(accountGroupId)) map.put("accountGroupId",accountGroupId);
		if (StringUtils.isNotEmpty(tradeAccountId)) map.put("tradeAccountId",tradeAccountId);
		if (StringUtils.isNotEmpty(clientId)) map.put("clientId",clientId);
		return R.data(tradeOrdersService.historyOrder(Condition.getPage(query), map));
	}

	@GetMapping("/allOrder")
	@ApiOperationSupport(order = 4)
	@Operation(summary = "交易信息-所有委托")
	public R<IPage<TradeOrdersEntity>> allOrder(@Parameter(description = "开始时间:yyyy-MM-dd", required = false) String startTime,
													@Parameter(description = "结束时间:yyyy-MM-dd", required = false) String endTime,
													@Parameter(description = "账户类型", required = false)String accountGroupId,
													@Parameter(description = "交易账号", required = false)String tradeAccountId,
													@Parameter(description = "状态", required = false) @RequestParam(name = "orderStatus",required = false) OrderStatus orderStatus,
													@Parameter(description = "账号ID", required = false)String clientId,
													Query query){

		Map map = new HashMap();
		DateUtil.formatDate(startTime,endTime,map);
		if (StringUtils.isNotEmpty(accountGroupId)) map.put("accountGroupId",accountGroupId);
		if (StringUtils.isNotEmpty(tradeAccountId)) map.put("tradeAccountId",tradeAccountId);
		if (StringUtils.isNotEmpty(clientId)) map.put("clientId",clientId);
		if(orderStatus != null) map.put("orderStatus",orderStatus.getCode());
		return R.data(tradeOrdersService.allOrder(Condition.getPage(query), map));
	}

	@GetMapping("/records")
	@ApiOperationSupport(order = 4)
	@Operation(summary = "交易信息-历史成交")
	public R<IPage<TradeRecordsVO>> records(@Parameter(description = "开始时间:yyyy-MM-dd", required = false) String startTime,
												@Parameter(description = "结束时间:yyyy-MM-dd", required = false) String endTime,
												@Parameter(description = "账户类型", required = false)String accountGroupId,
												@Parameter(description = "交易账号", required = false)String tradeAccountId,
												@Parameter(description = "账号ID", required = false)String clientId,
												Query query){

		Map map = new HashMap();
		DateUtil.formatDate(startTime,endTime,map);
		if (StringUtils.isNotEmpty(accountGroupId)) map.put("accountGroupId",accountGroupId);
		if (StringUtils.isNotEmpty(tradeAccountId)) map.put("tradeAccountId",tradeAccountId);
		if (StringUtils.isNotEmpty(clientId)) map.put("clientId",clientId);
		return R.data(tradeRecordsService.findRecordsByPage(Condition.getPage(query), map));
	}


	@GetMapping("/statMoney")
	@ApiOperationSupport(order = 15)
	@Operation(summary = "资金信息统计汇总")
	public R<StatMoneyVO> statMoney(@Parameter(description = "账号ID", required = true)
									 @RequestParam(name = "clientId",required = true) String clientId){
		Map map = new HashMap();
		if (StringUtils.isNotEmpty(clientId)) map.put("clientId",clientId); else Assert.isTrue(false,"账号ID不能为空。");
		return R.data(tradeMoneyRecordsService.findStatMoney(map));
	}


	@GetMapping("/moneyLog")
	@ApiOperationSupport(order = 15)
	@Operation(summary = "资金流水")
	public R<IPage<TradeMoneyRecordsEntity>> moneyLog(@Parameter(description = "开始时间:yyyy-MM-dd", required = false) String startTime,
													  @Parameter(description = "结束时间:yyyy-MM-dd", required = false) String endTime,
													  @Parameter(description = "账户类型", required = false)String accountGroupId,
													  @Parameter(description = "交易账号", required = false)String tradeAccountId,
													  @Parameter(description = "账号ID", required = false)String clientId,
													  @Parameter(description = "资金类型", required = false) @RequestParam(required = false,name = "recordsType") RecordsType recordsType,
													  Query query){
		Map map = new HashMap();
		DateUtil.formatDate(startTime,endTime,map);
		if (StringUtils.isNotEmpty(accountGroupId)) map.put("accountGroupId",accountGroupId);
		if (StringUtils.isNotEmpty(tradeAccountId)) map.put("tradeAccountId",tradeAccountId);
		if (StringUtils.isNotEmpty(clientId)) map.put("clientId",clientId);
		if (recordsType != null) map.put("recordsType",recordsType.getType());
		return R.data(tradeMoneyRecordsService.findAllByMoneyByPage(Condition.getPage(query), map));
	}

	@GetMapping("/moneyInfo")
	@ApiOperationSupport(order = 15)
	@Operation(summary = "资金信息")
	public R<IPage<TradeMoneyRecordsEntity>> moneyInfo(@Parameter(description = "开始时间:yyyy-MM-dd", required = false) String startTime,
													  @Parameter(description = "结束时间:yyyy-MM-dd", required = false) String endTime,
													  @Parameter(description = "交易账号", required = false)String tradeAccountId,
													   @Parameter(description = "账号ID", required = true) @RequestParam(required = true,name = "clientId") String clientId,
													   @Parameter(description = "账户类型", required = false) @RequestParam(required = false,name = "accountGroupId") String accountGroupId,
													   @Parameter(description = "资金类型", required = false) @RequestParam(required = false,name = "recordsType") RecordsType recordsType,
													  Query query){
		Map map = new HashMap();
		DateUtil.formatDate(startTime,endTime,map);
		if (StringUtils.isNotEmpty(tradeAccountId)) map.put("tradeAccountId",tradeAccountId);
		if (StringUtils.isNotEmpty(accountGroupId)) map.put("accountGroupId",accountGroupId);
		if (StringUtils.isNotEmpty(clientId)) map.put("clientId",clientId);
		if (recordsType != null) map.put("recordsType",recordsType.getType());
//		map.put("statusInfo","other");
		return R.data(tradeMoneyRecordsService.findAllByMoneyByPage(Condition.getPage(query), map));
	}

	@GetMapping("/accountDayMoney")
	@ApiOperationSupport(order = 16)
	@Operation(summary = "资产变化图表")
	public R<IPage<AccountDayMoneyVO>> accountDayMoney(@Parameter(description = "用户ID", required = false)@RequestParam(name = "clientId")String clientId,
													  Query query){
		Map map = new HashMap();
		if(StringUtils.isNotEmpty(clientId)) map.put("clientId",clientId);
		return R.data(operationUserDaymoneyService.accountDayMoney(Condition.getPage(query), map));
	}

}
