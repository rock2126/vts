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
import io.jsonwebtoken.lang.Assert;
import org.springblade.plugin.message.dto.MessageTemplateDTO;
import org.springblade.plugin.message.dto.MessageTemplateQueryDTO;
import org.springblade.plugin.message.dto.MessageTemplateUpdateDTO;
import org.springblade.plugin.message.entity.MessageTemplateEntity;
import org.springblade.plugin.message.entity.MessageTemplateLanguageEntity;
import org.springblade.plugin.message.mapper.MessageTemplateLanguageMapper;
import org.springblade.plugin.message.service.IMessageTemplateLanguageService;
import org.springblade.plugin.message.vo.MessageTemplateVO;
import org.springblade.plugin.message.mapper.MessageTemplateMapper;
import org.springblade.plugin.message.service.IMessageTemplateService;
import org.springframework.beans.BeanUtils;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

/**
 * 消息模版 服务实现类
 *
 * @author trade
 * @since 2024-09-20
 */
@Service
public class MessageTemplateServiceImpl extends ServiceImpl<MessageTemplateMapper, MessageTemplateEntity> implements IMessageTemplateService {

	@Resource
	private IMessageTemplateLanguageService messageTemplateLanguageService;

	@Override
	public IPage<MessageTemplateVO> selectMessageTemplatePage(IPage<MessageTemplateVO> page, MessageTemplateQueryDTO messageTemplateQueryDTO) {
		return page.setRecords(baseMapper.selectMessageTemplatePage(page, messageTemplateQueryDTO));
	}

	@Override
	public MessageTemplateLanguageEntity getTemplate(String code, String language) {
		QueryWrapper<MessageTemplateLanguageEntity> queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("template_code", code);
		queryWrapper.eq("language", language);
		MessageTemplateLanguageEntity messageTemplateLanguageEntity = messageTemplateLanguageService.getOne(queryWrapper);
		// 找不到取第一个
		if (messageTemplateLanguageEntity == null) {
			QueryWrapper<MessageTemplateLanguageEntity> queryWrapperAll = new QueryWrapper<>();
			queryWrapperAll.eq("template_code", code);
			queryWrapperAll.orderByAsc("id");
			List<MessageTemplateLanguageEntity> messageTemplateList = messageTemplateLanguageService.list(queryWrapperAll);
			if (messageTemplateList.size() > 0) messageTemplateLanguageEntity = messageTemplateList.get(0);
		}
		if (messageTemplateLanguageEntity == null) {
			throw new IllegalArgumentException("未找到对应的站内信模板");
		}
		return messageTemplateLanguageEntity;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public Boolean saveOrUpdate(MessageTemplateDTO messageTemplateDTO) {
		MessageTemplateEntity messageTemplate = new MessageTemplateEntity();
		BeanUtils.copyProperties(messageTemplateDTO, messageTemplate);
		messageTemplate.setType(messageTemplateDTO.getType());
		messageTemplate.setTitle(messageTemplateDTO.getMessageTemplateLanguageDTOList().get(0).getTitle());
		messageTemplate.setContent(messageTemplateDTO.getMessageTemplateLanguageDTOList().get(0).getContent());
		messageTemplate.setLanguage(messageTemplateDTO.getMessageTemplateLanguageDTOList().get(0).getLanguage());
		super.saveOrUpdate(messageTemplate);
		//删除多语言
		if (null != messageTemplateDTO.getId()) {
			QueryWrapper<MessageTemplateLanguageEntity> queryWrapper = new QueryWrapper<>();
			queryWrapper.eq("template_id", messageTemplateDTO.getId());
			messageTemplateLanguageService.getBaseMapper().delete(queryWrapper);
		}
		messageTemplateDTO.getMessageTemplateLanguageDTOList().forEach(messageTemplateLanguageDTO -> {
			MessageTemplateLanguageEntity messageTemplateLanguageEntity = new MessageTemplateLanguageEntity();
			messageTemplateLanguageEntity.setContent(messageTemplateLanguageDTO.getContent());
			messageTemplateLanguageEntity.setTitle(messageTemplateLanguageDTO.getTitle());
			messageTemplateLanguageEntity.setLanguage(messageTemplateLanguageDTO.getLanguage());
			messageTemplateLanguageEntity.setTemplateId(messageTemplate.getId());
			messageTemplateLanguageEntity.setTemplateCode(messageTemplate.getCode());
			messageTemplateLanguageEntity.setCreateTime(new Date());
			messageTemplateLanguageService.saveOrUpdate(messageTemplateLanguageEntity);
		});
		return Boolean.TRUE;
	}

	@Override
	public Boolean updateSwitch(MessageTemplateUpdateDTO messageTemplateUpdateDTO) {
		MessageTemplateEntity messageTemplate = super.getById(messageTemplateUpdateDTO.getId());
		messageTemplate.setSendSwitch(messageTemplateUpdateDTO.getSendSwitch());
		return saveOrUpdate(messageTemplate);
	}

}
