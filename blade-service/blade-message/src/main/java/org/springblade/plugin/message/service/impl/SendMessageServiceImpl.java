package org.springblade.plugin.message.service.impl;

import com.alibaba.fastjson.JSON;
import org.springblade.common.cache.CacheKeys;
import org.springblade.core.cache.utils.CacheUtil;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.plugin.message.entity.MessageTemplateEntity;
import org.springblade.plugin.message.entity.MessageTemplateLanguageEntity;
import org.springblade.plugin.message.enums.MessageTypeEnum;
import org.springblade.plugin.message.params.MessageParams;
import org.springblade.plugin.message.service.IMessageService;
import org.springblade.plugin.message.service.IMessageTemplateLanguageService;
import org.springblade.plugin.message.service.IMessageTemplateService;
import org.springblade.plugin.message.service.ISendMessageService;
import org.springblade.plugin.message.vo.TemplateMessageVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Map;

/**
 * 消息发送服务
 */
@Service
public class SendMessageServiceImpl implements ISendMessageService {

	@Autowired
	private IMessageTemplateService messageTemplateService;

	@Autowired
	private IMessageTemplateLanguageService messageTemplateLanguageService;

	@Autowired
	private IMessageService messageService;

	@Resource
	private RedisTemplate redisTemplate;

	@Async
	@Override
	public Boolean sendTemplateMsg(TemplateMessageVO templateMessageVO) {
		String language = (String) redisTemplate.opsForValue().get(CacheKeys.USER_LANGUAGE_KEY + templateMessageVO.getToUser());
		language = (language == null || language.trim().equals("")) ? "zh-TW" : language;
		// 获取消息模版信息
		MessageTemplateLanguageEntity messageTemplateLanguageEntity = messageTemplateLanguageService.getTemplate(templateMessageVO.getTemplateCode(), language);
		MessageTemplateEntity messageTemplateEntity = messageTemplateService.getById(messageTemplateLanguageEntity.getTemplateId());
		if (null != messageTemplateEntity && messageTemplateEntity.getSendSwitch().equals(Boolean.FALSE)) {
			return Boolean.FALSE;
		}
		Map<String, Object> templateModel = JSON.parseObject(templateMessageVO.getTemplateParam(), Map.class);
		String title = messageTemplateLanguageEntity.getTitle();
		String content = messageTemplateLanguageEntity.getContent();
		for (String key : templateModel.keySet()) {
			String keyParam = "{" + key + "}";
			if (title.contains(keyParam)) title = title.replace(keyParam, String.valueOf(templateModel.get(key)));
			if (content.contains(keyParam)) content = content.replace(keyParam, String.valueOf(templateModel.get(key)));
		}
		MessageParams msgParams = MessageParams.builder().title(title).content(content).type(MessageTypeEnum.SINGLE)
			.receiveUser(templateMessageVO.getToUser()).build();
		// 发送
		messageService.sendMessage(msgParams);
		messageService.sendMqtt(msgParams);
		return true;
	}
}
