package org.trade.core.serviceUtils.impl;

import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.api.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.trade.core.entity.AccountEntity;
import org.trade.core.service.IAccountService;
import org.trade.core.serviceUtils.ICommonService;
import org.trade.crm.feign.IManagerClient;

import java.util.Arrays;
import java.util.List;

/**
 * 公共 服务实现类
 *
 * @author trade
 * @since 2024-04-24
 */
@Service
public class CommonServiceImpl implements ICommonService {

	@Autowired
	private IManagerClient managerClient;
	@Autowired
	private IAccountService accountService;

	@Override
	public Boolean operateClientAuth(Long clientId) {
		String roles = AuthUtil.getUserRole();
		Long userId = AuthUtil.getUserId();
		if (clientId == null || userId == null || userId <= 0 || roles == null || roles.isBlank()) return false;
		List<String> assigned = Arrays.asList(roles.split(","));
		if (assigned.contains("client")) return userId.equals(clientId);
		if (assigned.contains("ordinary")) {
			R<Boolean> permitted = managerClient.operateAuth(clientId);
			return permitted != null && permitted.isSuccess() && Boolean.TRUE.equals(permitted.getData());
		}
		return true;
	}

	@Override
	public Boolean operateAccountAuth(Long accountId) {
		AccountEntity account = accountService.getAccount(accountId);
		return account != null && operateClientAuth(account.getClientId());
	}

	@Override
	public Boolean operateAccountAuth(AccountEntity account) {
		return account != null && operateClientAuth(account.getClientId());
	}

}
