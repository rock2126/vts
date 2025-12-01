package org.trade.operation.api;

import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.AllArgsConstructor;
import org.springblade.core.tool.api.R;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.trade.operation.service.IProfitService;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * 盈亏统计
 */
@RestController
@AllArgsConstructor
@RequestMapping("operationApi/profit")
@Api(value = "盈亏统计API", tags = "盈亏统计API")
public class ProfitApiController {

	private final IProfitService profitService;

	@ApiOperationSupport(order = 1)
	@GetMapping("/count/accountProfit")
	@ApiOperation(value = "交易账号盈亏")
	public R<BigDecimal> accountProfit(@ApiParam(value = "账户ID", required = true) @RequestParam(name = "accountId",required = true) Long accountId){
		return R.data(profitService.accountProfit(accountId));
	}

	@ApiOperationSupport(order = 2)
	@GetMapping("/count/accountProfitMap")
	@ApiOperation(value = "交易账号盈亏[多]")
	public R<Map<String, BigDecimal>> accountProfitMap(@ApiParam(value = "账户ID（多个用','隔开）", required = true) @RequestParam(name = "accountIds",required = true) String accountIds){
		String[] accountIdArray = accountIds.split(",");
		Map<String, BigDecimal> profitMap = new HashMap<>();
		for (String accountId : accountIdArray) {
			profitMap.put(accountId, profitService.accountProfit(Long.valueOf(accountId)));
		}
		return R.data(profitMap);
	}

	@ApiOperationSupport(order = 3)
	@GetMapping("/count/clientProfit")
	@ApiOperation(value = "客户盈亏")
	public R<BigDecimal> clientProfit(@ApiParam(value = "客户ID", required = true) @RequestParam(name = "clientId",required = true) Long clientId){
		return R.data(profitService.clientProfit(clientId));
	}

	@ApiOperationSupport(order = 4)
	@GetMapping("/count/clientProfitMap")
	@ApiOperation(value = "客户盈亏[多]")
	public R<Map<String, BigDecimal>> clientProfitMap(@ApiParam(value = "客户ID（多个用','隔开）", required = true) @RequestParam(name = "clientIds",required = true) String clientIds){
		String[] clientIdArray = clientIds.split(",");
		Map<String, BigDecimal> profitMap = new HashMap<>();
		for (String clientId : clientIdArray) {
			profitMap.put(clientId, profitService.clientProfit(Long.valueOf(clientId)));
		}
		return R.data(profitMap);
	}

	@ApiOperationSupport(order = 5)
	@GetMapping("/count/symbolProfit")
	@ApiOperation(value = "交易品种盈亏")
	public R<BigDecimal> symbolProfit(@ApiParam(value = "交易品种", required = true) @RequestParam(name = "symbol",required = true) String symbol){
		return R.data(profitService.symbolProfit(symbol));
	}

	@ApiOperationSupport(order = 6)
	@GetMapping("/count/symbolProfitMap")
	@ApiOperation(value = "交易品种盈亏[多]")
	public R<Map<String, BigDecimal>>  symbolProfitMap(@ApiParam(value = "交易品种（多个用','隔开）", required = true) @RequestParam(name = "symbols",required = true) String symbols){
		String[] symbolArray = symbols.split(",");
		Map<String, BigDecimal> profitMap = new HashMap<>();
		for (String symbol : symbolArray) {
			profitMap.put(symbol, profitService.symbolProfit(symbol));
		}
		return R.data(profitMap);
	}

	@ApiOperationSupport(order = 7)
	@GetMapping("/count/platformProfit")
	@ApiOperation(value = "平台盈亏")
	public R<BigDecimal> platformProfit(){
		return R.data(profitService.platformProfit());
	}
}
