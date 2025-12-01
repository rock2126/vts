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
		if (AuthUtil.getUserRole() != null) {
			String[] userRole = AuthUtil.getUserRole().split(",");
			List<String> userRoleList = Arrays.asList(userRole);
			if (userRoleList.contains("client")) {
				if (AuthUtil.getUserId().equals(clientId)) {
					return true;
				} else {
					return false;
				}
			} else if (userRoleList.contains("ordinary")) {
				R<Boolean> booleanR = managerClient.operateAuth(clientId);
				if (booleanR.isSuccess() && booleanR.getData()) {
					return true;
				} else {
					return false;
				}
			} else {
				return true;
			}
		}
		return false;
	}

	@Override
	public Boolean operateAccountAuth(Long accountId) {
		AccountEntity account = accountService.getAccount(accountId);
		return operateClientAuth(account.getClientId());
	}

	@Override
	public Boolean operateAccountAuth(AccountEntity account) {
		return operateClientAuth(account.getClientId());
	}

}
