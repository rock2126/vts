package org.trade.core.serviceUtils;

import org.trade.core.entity.AccountEntity;
import org.trade.core.vo.page.SymbolsPageVO;

import java.util.List;

/**
 * 缓存操作 服务类
 */
public interface ICacheService {

	/**
	 * 缓存账户信息
	 * @param accountId
	 * @return
	 */
	String cacheAccount(Long accountId);

	/**
	 * 更新账户信息
	 * @param account
	 * @return
	 */
	void updateAccount(AccountEntity account);

	/**
	 * 清除账户信息
	 * @param accountId
	 */
	void clearAccount(Long accountId);

	/**
	 * 缓存账户组信息
	 * @param accountGroupId
	 * @return
	 */
	String cacheAccountGroup(Long accountGroupId);

	/**
	 * 清除账户组信息
	 * @param accountGroupId
	 */
	void clearAccountGroup(Long accountGroupId);

	/**
	 * 缓存品种信息
	 * @param symbol
	 * @return
	 */
	String cacheSymbol(String symbol);

	/**
	 * 获取账户组交易品种信息
	 * @param accountGroupId
	 * @param symbol
	 * @return
	 */
	String cacheAccountGroupSymbolConf(Long accountGroupId, String symbol);



}
