package org.trade.operation.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.apache.ibatis.annotations.Param;
import org.trade.operation.entity.StatUserEntity;

import java.util.List;
import java.util.Map;

/**
 * 用户统计 Mapper 接口
 * Created by lwb on 2024/8/9.
 */
public interface StatUserMapper extends BaseMapper<StatUserEntity> {

	/**
	 * 统计本日最新的交易数据
	 * @return
	 */
	StatUserEntity findStatUserDay(@Param("currentDate") String currentDate);

	/**
	 * 根据日期字符串查询用户统计数据
	 * @param str
	 * @return
	 */
	StatUserEntity findByDateStr(@Param("str") String str);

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
	List<StatUserEntity> findStatUserByPage(@Param("page") IPage page, @Param("map") Map map);
}
