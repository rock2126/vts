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
package org.trade.core.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import org.trade.core.entity.HolidayEntity;
import org.trade.core.vo.HolidayVO;
import org.trade.core.vo.SymbolHolidayStatusVO;
import org.trade.core.vo.SymbolHolidayVO;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

/**
 * 假期日历 服务类
 *
 * @author trade
 * @since 2024-04-24
 */
public interface IHolidayService extends IService<HolidayEntity> {
	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param holiday
	 * @return
	 */
	IPage<HolidayVO> selectHolidayPage(IPage<HolidayVO> page, HolidayVO holiday);

	/**
	 * 判断交易品种当前时间是否在假期
	 * @param symbol
	 * @return
	 */
	Boolean symbolIsHoliday(String symbol);

	/**
	 * 判断交易品种指定日期是否在假期
	 * @param symbol
	 * @param dateTime
	 * @return
	 */
	Boolean symbolIsHoliday(String symbol, LocalDateTime dateTime);

	/**
	 * 获取交易品种当前假期状态与未来 35 天合并假期窗口
	 * @param symbol
	 * @return
	 */
	SymbolHolidayStatusVO symbolHolidayStatus(String symbol);

	/**
	 * 获取交易品种指定时刻的假期状态与未来 35 天合并假期窗口
	 * @param symbol
	 * @param dateTime
	 * @return
	 */
	SymbolHolidayStatusVO symbolHolidayStatus(String symbol, LocalDateTime dateTime);

	/**
	 * 交易品种假期
	 * @return
	 */
	List<SymbolHolidayVO> symbolHoliday();

	/**
	 * 清理并更新交易品种假期
	 */
	void clearOrUpdateRedisSymbolHoliday();

}
