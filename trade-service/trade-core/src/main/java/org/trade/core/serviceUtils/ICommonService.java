package org.trade.core.serviceUtils;


import org.trade.core.entity.AccountEntity;

/**
 * 公共 服务类
 *
 * @author trade
 * @since 2024-04-24
 */
public interface ICommonService {

	/**
	 * 操作客户权限
	 * @param clientId
	 * @return
	 */
	Boolean operateClientAuth(Long clientId);

	/**
	 * 操作账户权限
	 * @param accountId
	 * @return
	 */
	Boolean operateAccountAuth(Long accountId);

	/**
	 * 操作账户权限
	 * @param account
	 * @return
	 */
	Boolean operateAccountAuth(AccountEntity account);

}
