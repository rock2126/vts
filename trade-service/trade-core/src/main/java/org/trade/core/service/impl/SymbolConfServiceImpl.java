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

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.jsonwebtoken.lang.Assert;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.utils.I18nUtil;
import org.springblade.core.tool.api.R;
import org.springblade.system.feign.ISysClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.trade.core.entity.SymbolConfEntity;
import org.trade.core.mapper.SymbolConfMapper;
import org.trade.core.service.ISymbolConfService;
import org.trade.core.vo.SymbolConfVO;
import org.trade.core.vo.detail.TradeTimeVO;

import java.util.List;

/**
 * 交易品种配置 服务实现类
 *
 * @author trade
 * @since 2024-04-26
 */
@Slf4j
@Service
public class SymbolConfServiceImpl extends ServiceImpl<SymbolConfMapper, SymbolConfEntity> implements ISymbolConfService {

	@Autowired
	private ISysClient sysClient;

	@Override
	public IPage<SymbolConfVO> selectSymbolConfPage(IPage<SymbolConfVO> page, SymbolConfVO symbolConf) {
		return page.setRecords(baseMapper.selectSymbolConfPage(page, symbolConf));
	}

	/**
	 * 转换夏令时
	 * @param isDaylightTime
	 * @return
	 */
	@Override
	@Transactional
	public Boolean convertDaylightTime(Boolean isDaylightTime) {
		R<String> paramValue = sysClient.getParamValue("trade.daylight-time");
		if (paramValue.isSuccess() && paramValue.getData()!=null && isDaylightTime != Boolean.valueOf(paramValue.getData())) {
			Integer addMinute = isDaylightTime ? -60 : 60;
			List<SymbolConfEntity> symbolConfList = super.list();
			log.info("启用夏令时: {}", isDaylightTime);
			for (int i = 0; i < symbolConfList.size(); i++) {
				SymbolConfEntity symbolConf = symbolConfList.get(i);
				String tradeTimeConf = symbolConf.getTradeTimeConf();
				log.info("【{}】转换时区前：{}", symbolConf.getId(), tradeTimeConf);
				if (tradeTimeConf != null) {
					JSONObject tradeTimeJson = JSON.parseObject(tradeTimeConf);
					// 带交易时区的时段由时区规则自动切换夏令时。
					if (tradeTimeJson.getJSONObject("MONDAY") != null && tradeTimeJson.getJSONObject("MONDAY").containsKey("timeZone")) continue;
					for (String key : tradeTimeJson.keySet()) {
						JSONObject weekJson = tradeTimeJson.getJSONObject(key);
						if (weekJson.containsKey("price")) {
							JSONArray priceArray = weekJson.getJSONArray("price");
							for (int j = 0; j < priceArray.size(); j++) {
								JSONObject priceObj = priceArray.getJSONObject(j);
								int start = priceObj.getIntValue("start");
								priceObj.put("start", start==0 ? 0 : (start+addMinute >= 0 && start+addMinute <= 1440 ? start+addMinute : start));
								int end = priceObj.getIntValue("end");
								priceObj.put("end", end==1440 ? 1440 : (end+addMinute >= 0 && end+addMinute <= 1440 ? end+addMinute : end));
								priceArray.set(j, priceObj);
							}
							weekJson.put("price", priceArray);
						}
						if (weekJson.containsKey("trade")) {
							JSONArray tradeArray = weekJson.getJSONArray("trade");
							for (int j = 0; j < tradeArray.size(); j++) {
								JSONObject tradeObj = tradeArray.getJSONObject(j);
								int start = tradeObj.getIntValue("start");
								tradeObj.put("start", start==0 ? 0 : (start+addMinute >= 0 && start+addMinute <= 1440 ? start+addMinute : start));
								int end = tradeObj.getIntValue("end");
								tradeObj.put("end", end==1440 ? 1440 : (end+addMinute >= 0 && end+addMinute <= 1440 ? end+addMinute : end));
								tradeArray.set(j, tradeObj);
							}
							weekJson.put("trade", tradeArray);
						}
						tradeTimeJson.put(key, weekJson);
					}
					TradeTimeVO tradeTimeVO = tradeTimeJson.toJavaObject(TradeTimeVO.class);
					symbolConf.setTradeTimeConf(JSON.toJSONString(tradeTimeVO));
					super.saveOrUpdate(symbolConf);
				}
				log.info("【{}】转换时区后：{}", symbolConf.getId(), symbolConf.getTradeTimeConf());
			}
			// 远程修改系统参数
			R<Boolean> daylightTimeR = sysClient.setParamValue("trade.daylight-time", isDaylightTime ? "true" : "false");
			Assert.isTrue(daylightTimeR.isSuccess(), I18nUtil.language("core.summer_time_update_fail"));
		}
		return true;
	}

}
