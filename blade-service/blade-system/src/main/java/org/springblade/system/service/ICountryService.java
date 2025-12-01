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
package org.springblade.system.service;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import org.springblade.system.entity.CountryEntity;
import org.springblade.system.excel.UserExcel;
import org.springblade.system.vo.CountryVO;
import org.springblade.system.excel.CountryExcel;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import java.util.List;

/**
 * 国家 服务类
 *
 * @author BladeX
 * @since 2024-07-05
 */
public interface ICountryService extends IService<CountryEntity> {
	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param country
	 * @return
	 */
	IPage<CountryVO> selectCountryPage(IPage<CountryVO> page, CountryVO country);

	/**
	 * 导入数据
	 *
	 * @param data
	 * @param isCovered
	 * @return
	 */
	void importCountry(List<CountryExcel> data, Boolean isCovered);

	/**
	 * 导出数据
	 *
	 * @param queryWrapper
	 * @return
	 */
	List<CountryExcel> exportCountry(Wrapper<CountryEntity> queryWrapper);

}
