package org.trade.operation.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import org.trade.operation.entity.StatUserEntity;
import java.util.Map;

/**
 * 用户统计 service
 *
 * @author lwb
 * @since 2024-08-09
 */
public interface IStatUserService extends IService<StatUserEntity> {

	/**
	 * 根据时间查询用户统计
	 * @return
	 */
	StatUserEntity findStatUserDay(String currentDate);

	/**
	 * 根据日期字符串查询用户统计数据
	 * @param str
	 * @return
	 */
	StatUserEntity findByDateStr(String str);

	/**
	 * 统计本月的交易数据
	 * @return
	 */
	StatUserEntity findStatUserMonth();

	/**
	 * 分页查询用户统计
	 * @param page
	 * @param map
	 * @return
	 */
	IPage<StatUserEntity> findStatUserByPage(IPage<StatUserEntity> page,Map map);
}
