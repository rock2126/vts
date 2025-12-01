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
package org.trade.core.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.core.tool.node.ForestNodeMerger;
import org.springframework.stereotype.Service;
import org.trade.core.entity.SymbolGroupEntity;
import org.trade.core.mapper.SymbolGroupMapper;
import org.trade.core.service.ISymbolGroupService;
import org.trade.core.vo.SymbolGroupVO;

import java.util.List;

/**
 * 交易品种组 服务实现类
 *
 * @author trade
 * @since 2024-04-24
 */
@Service
public class SymbolGroupServiceImpl extends ServiceImpl<SymbolGroupMapper, SymbolGroupEntity> implements ISymbolGroupService {

	@Override
	public IPage<SymbolGroupVO> selectSymbolGroupPage(IPage<SymbolGroupVO> page, SymbolGroupVO symbolGroup) {
		return page.setRecords(baseMapper.selectSymbolGroupPage(page, symbolGroup));
	}

	@Override
	public List<SymbolGroupVO> tree() {
		return ForestNodeMerger.merge(baseMapper.tree());
	}

}
