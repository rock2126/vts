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
package org.trade.market.service;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import org.trade.market.entity.QuoteSourceEntity;
import org.trade.market.enums.QuoteSourceType;
import org.trade.market.enums.UsableStatus;
import org.trade.market.vo.QuoteSourceSubmitVO;
import org.trade.market.vo.QuoteSourceVO;
import org.trade.market.excel.QuoteSourceExcel;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import java.util.List;

/**
 * 行情源配置 服务类
 *
 * @author BladeX
 * @since 2025-03-31
 */
public interface IQuoteSourceService extends IService<QuoteSourceEntity> {
	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param quoteSource
	 * @return
	 */
	IPage<QuoteSourceVO> selectQuoteSourcePage(IPage<QuoteSourceVO> page, QuoteSourceVO quoteSource);


	/**
	 * 导出数据
	 *
	 * @param queryWrapper
	 * @return
	 */
	List<QuoteSourceExcel> exportQuoteSource(Wrapper<QuoteSourceEntity> queryWrapper);

	/**
	 * 删除行情源配置
	 * @param id
	 * @return
	 */
	Boolean removeDs(Long id);

	/**
	 * 更新行情源配置
	 * @param quoteSourceSubmit
	 * @return
	 */
	Boolean updateQuoteSourceConfig(QuoteSourceSubmitVO quoteSourceSubmit);

	/**
	 * 更新状态
	 * @param id
	 * @param status
	 * @return
	 */
	Boolean updateStatus(Long id, UsableStatus status);

	/**
	 * 获取行情源
	 * @param quoteSourceType
	 * @return
	 */
	IQuoteSourceMarketService getQuoteSourceMarketService(QuoteSourceType quoteSourceType);

	/**
	 * 排序
	 * @param ids
	 * @return
	 */
	Boolean updateSort(String ids);

	/**
	 * 查询超时时间
	 * @return
	 */
	Long getTimeout();

	/**
	 * 清理并更新 Redis 中的行情源
	 */
	void clearOrUpdateRedisQuoteSource();

	/**
	 * 清理并更新 Redis 中的行情源订阅交易品种行情信息
	 */
	void refreshQuoteSourceSubscriptions();

}
