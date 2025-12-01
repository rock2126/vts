package org.trade.core.conf;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.EventListener;
import org.trade.core.entity.AccountEntity;
import org.trade.core.service.IAccountService;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 静态资源缓存
 */
@Slf4j
@Configuration
public class StaticCache {

	@Autowired
	private IAccountService accountService;

	/** 交易账号ID 对应 交易账户组ID */
	public static ConcurrentHashMap<Long, Long> accountGroupIdMap = new ConcurrentHashMap<>();

	/** 启动初始化数据 */
	@EventListener(ApplicationReadyEvent.class)
 	private void initStaticCache () {
		// 初始化 交易账号ID 对应 交易账户组ID
		QueryWrapper<AccountEntity> queryWrapper = new QueryWrapper<>();
		queryWrapper.select("id", "account_group_id");
		queryWrapper.eq("is_deleted", 0);
		List<AccountEntity> accountList = accountService.list(queryWrapper);
		for (AccountEntity account : accountList) {
			accountGroupIdMap.put(account.getId(), account.getAccountGroupId());
		}
		log.info("初始化 交易账号ID 对应 交易账户组ID 完成");
	}

}
