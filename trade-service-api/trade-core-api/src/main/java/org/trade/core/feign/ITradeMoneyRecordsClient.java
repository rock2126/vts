package org.trade.core.feign;

import org.springblade.common.constant.AppNameConstant;
import org.springblade.core.tool.api.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.trade.core.dto.MoneyRecordsDTO;
import org.trade.core.vo.MoneyRecordsVO;

import java.util.List;


@FeignClient(
	value = AppNameConstant.TRADE_CORE
)
public interface ITradeMoneyRecordsClient {

	/**
	 * 接口前缀
	 */
	String API_PREFIX = "/coreFeign/moneyRecords";


	@PostMapping(API_PREFIX + "/getUserMoneyByType")
	R<List<MoneyRecordsVO>> getUserMoneyByType(@RequestBody MoneyRecordsDTO moneyRecordsDTO);


}
