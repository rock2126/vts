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

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.redis.cache.BladeRedis;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springblade.common.constant.RedisKey;
import org.trade.core.entity.HolidayEntity;
import org.trade.core.mapper.HolidayMapper;
import org.trade.core.service.IHolidayService;
import org.trade.core.vo.HolidayVO;
import org.trade.core.vo.SymbolHolidayVO;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;

/**
 * 假期日历 服务实现类
 *
 * @author trade
 * @since 2024-04-24
 */
@Slf4j
@Service
public class HolidayServiceImpl extends ServiceImpl<HolidayMapper, HolidayEntity> implements IHolidayService {

	private static final ZoneId HOLIDAY_ZONE = ZoneId.of("GMT+8");

	@Autowired
	private BladeRedis bladeRedis;

	@Override
	public IPage<HolidayVO> selectHolidayPage(IPage<HolidayVO> page, HolidayVO holiday) {
		return page.setRecords(baseMapper.selectHolidayPage(page, holiday));
	}

	@Override
	public Boolean symbolIsHoliday(String symbol) {
		return symbolIsHoliday(symbol, LocalDateTime.now(HOLIDAY_ZONE));
	}

	@Override
	public Boolean symbolIsHoliday(String symbol, LocalDateTime dateTime) {
		// 假期（查询假期缓存信息，判断是否在假期内；HolidayEntity 时间统一按 GMT+8 配置）
		Boolean holidayValidate = true;
		LocalDateTime nowTime = dateTime != null ? dateTime : LocalDateTime.now(HOLIDAY_ZONE);
		Map<Object, Object> holidayMap = bladeRedis.getHashOps().entries(RedisKey.TRADE_SYMBOL_HOLIDAY + ":" + symbol);
		for (Object holidayId : holidayMap.keySet()) {
			String holidayStr = (String) holidayMap.get(holidayId);
			HolidayEntity holiday = JSON.parseObject(holidayStr, HolidayEntity.class);
			if (holiday == null || holiday.getStartTime() == null || holiday.getEndTime() == null) {
				continue;
			}
			LocalDateTime startTime = holiday.getStartTime();
			LocalDateTime endTime = holiday.getEndTime();
			if (Boolean.TRUE.equals(holiday.getRepeatYear())) {
				startTime = startTime.withYear(nowTime.getYear());
				endTime = endTime.withYear(nowTime.getYear());
				if (endTime.isBefore(startTime)) {
					if (!nowTime.isBefore(startTime)) {
						endTime = endTime.plusYears(1);
					} else {
						startTime = startTime.minusYears(1);
					}
				}
			}
			boolean isWithinRange = !nowTime.isBefore(startTime) && nowTime.isBefore(endTime); // 判断当前时间是否在假期区间 [startTime, endTime)
			if (isWithinRange) {
				holidayValidate = false;
				break;
			}
		}
		// 判断时间是否是假期
		return holidayValidate;
	}

	@Override
	public List<SymbolHolidayVO> symbolHoliday() {
		return baseMapper.symbolHoliday();
	}

	/**
	 * 清理并更新交易品种假期
	 */
	@Override
	public void clearOrUpdateRedisSymbolHoliday() {
		// 清理
		Set<String> keys = bladeRedis.keys(RedisKey.TRADE_SYMBOL_HOLIDAY + ":*");
		bladeRedis.del(keys);
		// 保存
		List<SymbolHolidayVO> symbolHolidayList = baseMapper.symbolHoliday();
		for (SymbolHolidayVO symbolHoliday : symbolHolidayList) {
			bladeRedis.getHashOps().put(RedisKey.TRADE_SYMBOL_HOLIDAY + ":" + symbolHoliday.getSymbol(), String.valueOf(symbolHoliday.getId()), JSON.toJSONString(symbolHoliday));
		}
		log.info("清理并更新交易品种假期完成！");
	}

}
