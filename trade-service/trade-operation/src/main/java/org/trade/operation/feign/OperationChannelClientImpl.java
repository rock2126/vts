package org.trade.operation.feign;

import lombok.AllArgsConstructor;
import org.springblade.core.tool.api.R;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.trade.operation.service.IOperationChannelService;
import org.trade.operation.vo.OperationChannelRelayionVO;

import java.util.List;

@RestController
@AllArgsConstructor
public class OperationChannelClientImpl implements IOperationChannelClient {

	private final IOperationChannelService operationChannelService;

	@Override
	@GetMapping(API_PREFIX + "/getChannelListByUserIdList")
	public R<List<OperationChannelRelayionVO>> getChannelListByUserIdList(@RequestParam List<Long> userIdList) {
		return operationChannelService.getChannelUser(userIdList);
	}
}
