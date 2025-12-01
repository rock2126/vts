package org.trade.crm.feign;

import lombok.AllArgsConstructor;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.api.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.trade.crm.service.IManagerService;

@RestController
@AllArgsConstructor
public class ManagerClientImpl implements IManagerClient {

	@Autowired
	private IManagerService managerService;

	@Override
	@GetMapping(API_PREFIX + "/operateAuth")
	public R<Boolean> operateAuth(@RequestParam("clientId") Long clientId) {
		return R.data(managerService.operateAuth(clientId, AuthUtil.getUserId()));
	}

}
