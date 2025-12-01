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
package org.trade.agent.service;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import org.trade.agent.dto.AgentRebateConfigUpdateDTO;
import org.trade.agent.dto.RebateConfigUpdateDTO;
import org.trade.agent.entity.RebateConfigEntity;
import org.trade.agent.vo.RebateConfigVO;
import org.trade.agent.excel.RebateConfigExcel;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.core.mp.base.BaseService;
import java.util.List;

/**
 * 代理商返佣配置表 服务类
 *
 * @author BladeX
 * @since 2025-04-09
 */
public interface IRebateConfigService extends IService<RebateConfigEntity> {
	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param rebateConfig
	 * @return
	 */
	IPage<RebateConfigVO> selectRebateConfigPage(IPage<RebateConfigVO> page, RebateConfigVO rebateConfig);


	/**
	 * 导出数据
	 *
	 * @param queryWrapper
	 * @return
	 */
	List<RebateConfigExcel> exportRebateConfig(Wrapper<RebateConfigEntity> queryWrapper);

    List<RebateConfigVO> rebateConfigList(List<Long> ids);

	RebateConfigEntity findBestMatch(Long levelId, String groupName, String symbol);

    List<RebateConfigVO> levelRebateConfigList(Long levelId);

	Boolean rebateConfigUpdate(RebateConfigUpdateDTO rebateConfigUpdateDTO);

	Boolean agentRebateConfigUpdate(AgentRebateConfigUpdateDTO agentRebateConfigUpdateDTO);

	public void processInvitations(RebateConfigUpdateDTO dto);
}
