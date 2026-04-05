package org.trade.core.serviceUtils.impl;


import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import io.jsonwebtoken.lang.Assert;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.utils.I18nUtil;
import org.springblade.core.cache.utils.CacheUtil;
import org.springblade.core.redis.cache.BladeRedis;
import org.springblade.core.tool.utils.BeanUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.trade.core.conf.StaticCache;
import org.springblade.common.constant.RedisKey;
import org.trade.core.entity.AccountEntity;
import org.trade.core.entity.AccountGroupEntity;
import org.trade.core.entity.SymbolConfEntity;
import org.trade.core.entity.SymbolsEntity;
import org.trade.core.mapper.AccountGroupMapper;
import org.trade.core.mapper.AccountMapper;
import org.trade.core.mapper.SymbolsMapper;
import org.trade.core.service.ISymbolConfService;
import org.trade.core.serviceUtils.ICacheService;
import org.trade.core.vo.page.SymbolsPageVO;
import org.trade.listener.feign.IStaticCacheClient;

import java.util.List;

/**
 * 缓存操作 服务实现类
 */
@Slf4j
@Service
public class CacheServiceImpl implements ICacheService {

	@Autowired
	private BladeRedis bladeRedis;
	@Autowired
	private AccountMapper accountMapper;
	@Autowired
	private AccountGroupMapper accountGroupMapper;
	@Autowired
	private SymbolsMapper symbolsMapper;
	@Autowired
	private ISymbolConfService symbolConfService;
	@Autowired
	private IStaticCacheClient staticCacheClient;

	@Override
	@Cacheable(cacheNames = RedisKey.ACCOUNT_INFO, key = "#accountId", condition = "#accountId != null", unless = "#result == null")
	public String cacheAccount(Long accountId) {
		AccountEntity account = accountMapper.selectById(accountId);
		if (account == null || (account != null && account.getIsDeleted())) {
			CacheUtil.put(RedisKey.ACCOUNT_INFO, "", String.valueOf(accountId), null);
			return null;
		} else {
			staticCacheClient.removeAccount(accountId);	// 清理listener 账户缓存
			StaticCache.accountGroupIdMap.put(account.getId(), account.getAccountGroupId());
			return JSON.toJSONString(account);
		}
	}

	/**
	 * 更新账户信息
	 * @param account
	 */
	@Async
	@Override
	public void updateAccount(AccountEntity account) {
		CacheUtil.put(RedisKey.ACCOUNT_INFO, "", account.getId(), JSON.toJSONString(account));
		StaticCache.accountGroupIdMap.put(account.getId(), account.getAccountGroupId());
		staticCacheClient.removeAccount(account.getId()); // 清理listener 账户缓存
	}

	/**
	 * 清除账户信息
	 * @param accountId
	 */
	@Override
	public void clearAccount(Long accountId) {
		bladeRedis.del(RedisKey.ACCOUNT_INFO + "::" + accountId);
		staticCacheClient.removeAccount(accountId);	// 清理listener 账户缓存
	}

	/**
	 * 缓存账户组信息
	 * @param accountGroupId
	 * @return
	 */
	@Override
	@Cacheable(cacheNames = RedisKey.ACCOUNT_GROUP_INFO, key = "#accountGroupId", condition = "#accountGroupId != null", unless = "#result == null")
	public String cacheAccountGroup(Long accountGroupId) {
		AccountGroupEntity accountGroup = accountGroupMapper.selectById(accountGroupId);
		if (accountGroup == null || (accountGroup != null && accountGroup.getIsDeleted())) {
			CacheUtil.put(RedisKey.ACCOUNT_GROUP_INFO, "", String.valueOf(accountGroupId), null);
			return null;
		} else {
			staticCacheClient.removeAccountGroup(accountGroupId); // 清理listener 账户组缓存
			return JSON.toJSONString(accountGroup);
		}
	}

	@Override
	public void clearAccountGroup(Long accountGroupId) {
		bladeRedis.del(RedisKey.ACCOUNT_GROUP_INFO + "::" + accountGroupId);
		staticCacheClient.removeAccountGroup(accountGroupId); // 清理listener 账户组缓存
	}

	@Override
	@Cacheable(cacheNames = RedisKey.SYMBOL_INFO, key = "#symbol", condition = "#symbol != null", unless = "#result == null")
	public String cacheSymbol(String symbol) {
		QueryWrapper<SymbolsEntity> queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("symbol", symbol);
		queryWrapper.eq("is_deleted", 0);
		SymbolsEntity symbols = symbolsMapper.selectOne(queryWrapper);
		if (symbols == null || (symbols != null && symbols.getIsDeleted())) {
			CacheUtil.put(RedisKey.SYMBOL_INFO, "", symbol, null);
			return null;
		}
		else return JSON.toJSONString(symbols);
	}

	/**
	 * 获取账户组交易品种信息
	 * @param accountGroupId
	 * @param symbol
	 * @return
	 */
	@Override
	public String cacheAccountGroupSymbolConf(Long accountGroupId, String symbol) {
		String symbolConfStr = (String) bladeRedis.getHashOps().get(RedisKey.TRADE_GROUP_SYMBOL_CONF, symbol + "-" + accountGroupId);
		if (symbolConfStr == null || symbolConfStr.trim().equals("")) {
			List<SymbolsPageVO> tradeSymbolList = accountMapper.accountTradeSymbolList(accountGroupId, symbol, null, null);
			Assert.isTrue(tradeSymbolList != null && tradeSymbolList.size() > 0, I18nUtil.language("core.account_cannot_trade_symbol"));
			SymbolsPageVO symbolPage = tradeSymbolList.get(0);
			SymbolConfEntity symbolConf = symbolConfService.getById(symbolPage.getSymbolConfId());
			if (symbolPage.getSymbolConf() != null){
				BeanUtil.copyNonNull(symbolPage.getSymbolConf(), symbolConf);
			}
			symbolConfStr = JSON.toJSONString(symbolConf);
			// 账户组品种配置信息
			bladeRedis.getHashOps().put(RedisKey.TRADE_GROUP_SYMBOL_CONF, symbolPage.getSymbol() + "-" + symbolPage.getAccountGroupId(), symbolConfStr);
		}
		return symbolConfStr;
	}
}
