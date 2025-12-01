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
package org.trade.core.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.trade.core.entity.HolidayEntity;
import org.trade.core.vo.HolidayVO;
import org.trade.core.vo.SymbolHolidayVO;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 假期日历 Mapper 接口
 *
 * @author trade
 * @since 2024-04-24
 */
public interface HolidayMapper extends BaseMapper<HolidayEntity> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param holiday
	 * @return
	 */
	List<HolidayVO> selectHolidayPage(IPage page, HolidayVO holiday);

	/**
	 * 判断当前产品是否处于假期
	 * @param symbol
	 * @param dateTime
	 * @return
	 */
	List<HolidayVO> symbolIsHoliday(String symbol, LocalDateTime dateTime);

	/**
	 * 交易品种假期
	 * @return
	 */
	List<SymbolHolidayVO> symbolHoliday();
}
