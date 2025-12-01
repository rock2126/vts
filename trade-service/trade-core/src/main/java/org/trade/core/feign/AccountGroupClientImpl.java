package org.trade.core.feign;

import com.alibaba.fastjson.JSON;
import lombok.AllArgsConstructor;
import org.springblade.core.tool.api.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.trade.core.entity.AccountEntity;
import org.trade.core.entity.AccountGroupEntity;
import org.trade.core.service.IAccountGroupService;
import org.trade.core.service.IAccountService;

@RestController
@AllArgsConstructor
public class AccountGroupClientImpl implements IAccountGroupClient {

	@Autowired
	private IAccountGroupService accountGroupService;

	@Override
	@GetMapping(API_PREFIX + "/getAccountGroup")
	public R<String> getAccountGroup(Long accountGroupId) {
		return R.data(JSON.toJSONString(accountGroupService.getAccountGroup(accountGroupId)));
	}
}
