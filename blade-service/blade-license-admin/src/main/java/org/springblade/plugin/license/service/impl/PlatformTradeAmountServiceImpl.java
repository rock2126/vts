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
package org.springblade.plugin.license.service.impl;

import org.springblade.plugin.license.entity.PlatformTradeAmountEntity;
import org.springblade.plugin.license.vo.CollectTradeAmountVO;
import org.springblade.plugin.license.vo.PlatformTradeAmountVO;
import org.springblade.plugin.license.excel.PlatformTradeAmountExcel;
import org.springblade.plugin.license.mapper.PlatformTradeAmountMapper;
import org.springblade.plugin.license.service.IPlatformTradeAmountService;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import java.util.List;

/**
 * 平台交易额记录 服务实现类
 *
 * @author BladeX
 * @since 2025-02-28
 */
@Service
public class PlatformTradeAmountServiceImpl extends ServiceImpl<PlatformTradeAmountMapper, PlatformTradeAmountEntity> implements IPlatformTradeAmountService {

	@Override
	public IPage<PlatformTradeAmountVO> selectPlatformTradeAmountPage(IPage<PlatformTradeAmountVO> page, PlatformTradeAmountVO platformTradeAmount) {
		return page.setRecords(baseMapper.selectPlatformTradeAmountPage(page, platformTradeAmount));
	}


	@Override
	public List<PlatformTradeAmountExcel> exportPlatformTradeAmount(Wrapper<PlatformTradeAmountEntity> queryWrapper) {
		List<PlatformTradeAmountExcel> platformTradeAmountList = baseMapper.exportPlatformTradeAmount(queryWrapper);
		//platformTradeAmountList.forEach(platformTradeAmount -> {
		//	platformTradeAmount.setTypeName(DictCache.getValue(DictEnum.YES_NO, PlatformTradeAmount.getType()));
		//});
		return platformTradeAmountList;
	}

	@Override
	public CollectTradeAmountVO countTradeCountOrAmount(String licenseId) {
		return baseMapper.countTradeCountOrAmount(licenseId);
	}

}
