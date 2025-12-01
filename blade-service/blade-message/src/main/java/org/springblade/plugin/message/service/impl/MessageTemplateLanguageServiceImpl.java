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
package org.springblade.plugin.message.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.plugin.message.entity.MessageTemplateLanguageEntity;
import org.springblade.plugin.message.mapper.MessageTemplateLanguageMapper;
import org.springblade.plugin.message.service.IMessageTemplateLanguageService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MessageTemplateLanguageServiceImpl extends ServiceImpl<MessageTemplateLanguageMapper, MessageTemplateLanguageEntity> implements IMessageTemplateLanguageService {


	@Override
	public MessageTemplateLanguageEntity getTemplate(String templateCode, String language) {
		QueryWrapper<MessageTemplateLanguageEntity> queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("template_code", templateCode);
		queryWrapper.eq("language", language);
		MessageTemplateLanguageEntity messageTemplateLanguageEntity = this.getOne(queryWrapper);
		// 找不到取第一个
		if (messageTemplateLanguageEntity == null) {
			QueryWrapper<MessageTemplateLanguageEntity> queryWrapperAll = new QueryWrapper<>();
			queryWrapperAll.eq("template_code", templateCode);
			queryWrapperAll.orderByAsc("id");
			List<MessageTemplateLanguageEntity> messageTemplateList = this.list(queryWrapperAll);
			if (messageTemplateList.size() > 0) messageTemplateLanguageEntity = messageTemplateList.get(0);
		}
		if (messageTemplateLanguageEntity == null) {
			throw new IllegalArgumentException("未找到对应的站内信模板");
		}
		return messageTemplateLanguageEntity;
	}
}
