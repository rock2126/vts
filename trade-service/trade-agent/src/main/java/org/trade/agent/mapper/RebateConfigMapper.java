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

import org.trade.agent.entity.RebateConfigEntity;
import org.trade.agent.vo.RebateConfigVO;
import org.trade.agent.excel.RebateConfigExcel;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 代理商返佣配置表 Mapper 接口
 *
 * @author BladeX
 * @since 2025-04-09
 */
public interface RebateConfigMapper extends BaseMapper<RebateConfigEntity> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param rebateConfig
	 * @return
	 */
	List<RebateConfigVO> selectRebateConfigPage(IPage page, RebateConfigVO rebateConfig);


	/**
	 * 获取导出数据
	 *
	 * @param queryWrapper
	 * @return
	 */
	List<RebateConfigExcel> exportRebateConfig(@Param("ew") Wrapper<RebateConfigEntity> queryWrapper);


	RebateConfigEntity findBestMatch(@Param("levelId") Long levelId, @Param("accountGroupName") String accountGroupName, @Param("symbol") String symbol);
}
