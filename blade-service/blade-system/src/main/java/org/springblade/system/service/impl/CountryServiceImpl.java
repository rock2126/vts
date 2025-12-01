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
package org.springblade.system.service.impl;

import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.utils.BeanUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.StringPool;
import org.springblade.core.tool.utils.StringUtil;
import org.springblade.system.cache.DictCache;
import org.springblade.system.cache.ParamCache;
import org.springblade.system.cache.SysCache;
import org.springblade.system.cache.UserCache;
import org.springblade.system.entity.CountryEntity;
import org.springblade.system.entity.User;
import org.springblade.system.enums.DictEnum;
import org.springblade.system.vo.CountryVO;
import org.springblade.system.excel.CountryExcel;
import org.springblade.system.mapper.CountryMapper;
import org.springblade.system.service.ICountryService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import java.util.List;
import java.util.Objects;

import static org.springblade.common.constant.CommonConstant.DEFAULT_PARAM_PASSWORD;

/**
 * 国家 服务实现类
 *
 * @author BladeX
 * @since 2024-07-05
 */
@Service
public class CountryServiceImpl extends ServiceImpl<CountryMapper, CountryEntity> implements ICountryService {

	@Override
	public IPage<CountryVO> selectCountryPage(IPage<CountryVO> page, CountryVO country) {
		return page.setRecords(baseMapper.selectCountryPage(page, country));
	}

	@Override
	public void importCountry(List<CountryExcel> data, Boolean isCovered) {
		data.forEach(countryExcel -> {
			CountryEntity countryEntity = super.getById(countryExcel.getId());
			if (countryEntity == null) countryEntity = new CountryEntity();
			BeanUtils.copyProperties(countryExcel, countryEntity);
			// 覆盖数据
			if (isCovered) { }
			this.saveOrUpdate(countryEntity);
		});
	}


	@Override
	public List<CountryExcel> exportCountry(Wrapper<CountryEntity> queryWrapper) {
		List<CountryExcel> countryList = baseMapper.exportCountry(queryWrapper);
		//countryList.forEach(country -> {
		//	country.setTypeName(DictCache.getValue(DictEnum.YES_NO, Country.getType()));
		//});
		return countryList;
	}

}
