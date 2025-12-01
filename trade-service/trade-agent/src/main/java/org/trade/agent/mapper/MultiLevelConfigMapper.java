/*
 *      Copyright (c) 2018-2028, Chill Zhuang All rights reserved.
 *
 *  Redistribution and use in source and binary forms, with or without
 *  modification, are permitted provided that the following conditions are met:
 *
 *  Redistributions of source code must retain the above copyright notice,
 *  this list of conditions and the following disclaimer.
 *  Redistributions in binary form must reproduce the above copyright
 *  notice, this list of conditions and the following disclaimer in the
 *  documentation and/or other materials provided with the distribution.
 *  Neither the name of the dreamlu.net developer nor the names of its
 *  contributors may be used to endorse or promote products derived from
 *  this software without specific prior written permission.
 *  Author: Chill 庄骞 (smallchill@163.com)
 */
package org.trade.agent.mapper;

import org.trade.agent.entity.MultiLevelConfigEntity;
import org.trade.agent.entity.RebateConfigEntity;
import org.trade.agent.enums.RebateTypeEnum;
import org.trade.agent.enums.StatisticPeriodEnum;
import org.trade.agent.vo.MultiLevelConfigVO;
import org.trade.agent.excel.MultiLevelConfigExcel;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 代理商多层级配置表 Mapper 接口
 *
 * @author BladeX
 * @since 2025-04-09
 */
public interface MultiLevelConfigMapper extends BaseMapper<MultiLevelConfigEntity> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param multiLevelConfig
	 * @return
	 */
	List<MultiLevelConfigVO> selectMultiLevelConfigPage(IPage page, MultiLevelConfigVO multiLevelConfig);


	/**
	 * 获取导出数据
	 *
	 * @param queryWrapper
	 * @return
	 */
	List<MultiLevelConfigExcel> exportMultiLevelConfig(@Param("ew") Wrapper<MultiLevelConfigEntity> queryWrapper);

	List<MultiLevelConfigEntity> findBestMatch(@Param("agentId") Long ancestorId, @Param("accountGroupName") String accountGroupName, @Param("symbol") String symbol,@Param("symbolGroupName") String symbolGroupName);

	MultiLevelConfigEntity findByAgent(@Param("agentId") Long subAgentId);

	MultiLevelConfigEntity findByAgentAndSymbolAndGroup(@Param("agentId") Long subAgentId, @Param("symbol") String symbol, @Param("accountGroupId") Long accountGroupId, @Param("statisticPeriod") Integer statisticPeriod,@Param("rebateType") Integer rebateType);
}
