package org.trade.core.feign;

import org.springblade.common.constant.AppNameConstant;
import org.springblade.core.tool.api.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.trade.core.entity.AccountEntity;
import org.trade.core.entity.SymbolsEntity;

import java.util.List;

/**
 * 交易品种 Feign接口类
 */
@FeignClient(
	value = AppNameConstant.TRADE_CORE
)
public interface ISymbolsClient {

	/**
	 * 接口前缀
	 */
	String API_PREFIX = "/coreFeign/symbols";

	/**
	 * 查询交易品种信息
	 * @param symbol
	 * @return
	 */
	@GetMapping(API_PREFIX + "/getSymbol")
	R<SymbolsEntity> getSymbol(@RequestParam("symbol") String symbol);

	/**
	 * 查询全部交易品种信息
	 * @return
	 */
	@GetMapping(API_PREFIX + "/symbolList")
	R<List<SymbolsEntity>> symbolList();

}
