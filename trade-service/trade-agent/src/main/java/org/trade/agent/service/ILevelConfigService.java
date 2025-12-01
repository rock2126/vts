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
import org.trade.agent.entity.LevelConfigEntity;
import org.trade.agent.vo.LevelConfigListVO;
import org.trade.agent.vo.LevelConfigPageVO;
import org.trade.agent.vo.LevelConfigVO;
import org.trade.agent.excel.LevelConfigExcel;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.core.mp.base.BaseService;
import org.trade.agent.vo.RebateConfigVO;

import java.util.List;
import java.util.Map;

/**
 * 代理商等级配置表 服务类
 *
 * @author BladeX
 * @since 2025-04-09
 */
public interface ILevelConfigService extends IService<LevelConfigEntity> {
	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param levelConfig
	 * @return
	 */
	IPage<LevelConfigVO> selectLevelConfigPage(IPage<LevelConfigVO> page, LevelConfigVO levelConfig);


	/**
	 * 导出数据
	 *
	 * @param queryWrapper
	 * @return
	 */
	List<LevelConfigExcel> exportLevelConfig(Wrapper<LevelConfigEntity> queryWrapper);

    List<LevelConfigPageVO> levelConfigList(Map<String, Object> paramMap);

	List<LevelConfigListVO> levelConfigList();

	Boolean levelPromotionDemotion();
}
