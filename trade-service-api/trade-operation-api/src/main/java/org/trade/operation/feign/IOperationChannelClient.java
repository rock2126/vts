package org.trade.operation.feign;

import org.springblade.common.constant.AppNameConstant;
import org.springblade.core.tool.api.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.trade.operation.vo.OperationChannelRelayionVO;

import java.util.List;


@FeignClient(
	value = AppNameConstant.TRADE_OPERATION
)
public interface IOperationChannelClient {

	/**
	 * 接口前缀
	 */
	String API_PREFIX = "/operationApi/channel";



	@GetMapping(API_PREFIX + "/getChannelListByUserIdList")
	R<List<OperationChannelRelayionVO>> getChannelListByUserIdList(@RequestParam List<Long> userIdList);



}
