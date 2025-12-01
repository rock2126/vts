package org.trade.crm.serviceUtils.impl;


import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import io.jsonwebtoken.lang.Assert;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.cache.CacheKeys;
import org.springblade.common.constant.PlatFormConstant;
import org.springblade.common.constant.RabbitMqConstant;
import org.springblade.common.enums.MessagePushEnum;
import org.springblade.common.log.ContentLog;
import org.springblade.common.utils.I18nUtil;
import org.springblade.core.cache.utils.CacheUtil;
import org.springblade.core.log.logger.BladeLogger;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.secure.BladeUser;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.api.R;
import org.springblade.plugin.email.vo.TemplateEmailVO;
import org.springblade.plugin.message.vo.TemplateMessageVO;
import org.springblade.system.entity.User;
import org.springblade.system.feign.IUserClient;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.RequestParam;
import org.trade.crm.constant.CrmLockConstant;
import org.trade.crm.constant.KeyConstant;
import org.trade.crm.enums.TeamlateCodeEnum;
import org.trade.crm.service.IClientService;
import org.trade.crm.serviceUtils.ISendEmailService;
import org.trade.crm.serviceUtils.ISendSmsService;
import org.trade.crm.util.DataUtil;
import org.trade.crm.vo.detail.ClientUserVO;

import javax.annotation.Resource;
import javax.validation.constraints.NotNull;
import java.util.concurrent.TimeUnit;

/**
 * 发送邮件消息 服务实现类
 */
@Service
@RefreshScope
@Slf4j
public class SendEmailServiceImpl implements ISendEmailService {

	@Autowired
	private ISendSmsService sendSmsService;
	@Autowired
	private RedisTemplate redisTemplate;

	@Autowired
	private RabbitTemplate rabbitTemplate;
	@Autowired
	private IUserClient userClient;

	@Value("${sms.open}")
	private Boolean smsOpen;

	@Value("${sms.send.size}")
	private Integer sendSmsSize;

	@Resource
	public BladeLogger bladeLogger;

	@Async
	@Override
	public void emailValidateCode(String email, Integer code) {
		JSONObject jsonParam = new JSONObject();
		jsonParam.put("code", code);
		if(!StringUtils.isEmpty(email)){
			TemplateEmailVO templateEmail = new TemplateEmailVO(email, MessagePushEnum.CODE.getCode(), jsonParam.toJSONString(), "zh-CN");
			if (smsOpen) {
				rabbitTemplate.convertAndSend(RabbitMqConstant.EMAIL_SEND_EMAIL_QUEUE, JSON.toJSONString(templateEmail));
			}
			log.info("{}邮箱验证码发送成功", email);
			log.info("发送邮箱验证码结果{}{}", email, code);
		}

	}

	@Async
	@Override
	public void emailRegisterSuccess(String email, String uid) {
		if (StringUtils.isEmpty(email)) {
			return;
		}
		JSONObject jsonParam = new JSONObject();
		jsonParam.put("account", uid);
		String language = null;
		language = (language == null || language.trim().equals("")) ? "zh-TW" : language;
		if(!StringUtils.isEmpty(email)){
			TemplateEmailVO templateEmail = new TemplateEmailVO(email, MessagePushEnum.REGISTER.getCode(), jsonParam.toJSONString(), language);
			if (smsOpen) {
				rabbitTemplate.convertAndSend(RabbitMqConstant.EMAIL_SEND_EMAIL_QUEUE, JSON.toJSONString(templateEmail));
			}
		}

	}

	@Async
	@Override
	public void emailEditPassword(String email, String uid, Long clientId) {
		JSONObject jsonParam = new JSONObject();
		jsonParam.put("account", uid);

		String language = (String) CacheUtil.get(CacheKeys.USER_LANGUAGE_KEY, "", String.valueOf(clientId));
		language = (language == null || language.trim().equals("")) ? "en-US" : language;
		TemplateEmailVO templateEmail = new TemplateEmailVO(email, "email-edit-password", jsonParam.toJSONString(), language);
		if (smsOpen) {
			rabbitTemplate.convertAndSend(RabbitMqConstant.EMAIL_SEND_EMAIL_QUEUE, JSON.toJSONString(templateEmail));
		}
	}

	@Async
	@Override
	public void emailBankcardChange(String email, String uid, Long clientId) {
		JSONObject jsonParam = new JSONObject();
		jsonParam.put("account", uid);

		String language = (String) CacheUtil.get(CacheKeys.USER_LANGUAGE_KEY, "", String.valueOf(clientId));
		language = (language == null || language.trim().equals("")) ? "en-US" : language;
		TemplateEmailVO templateEmail = new TemplateEmailVO(email, "email-bankcard-change", jsonParam.toJSONString(), language);
		if (smsOpen) {
			//rabbitTemplate.convertAndSend(RabbitMqConstant.EMAIL_SEND_EMAIL_QUEUE, JSON.toJSONString(templateEmail));
		}
	}

	/**
	 * 发送邮箱
	 *
	 * @param email
	 * @return
	 */
	@RedisLock(value = CrmLockConstant.EMAIL_LOCK, param = "#email")
	public void sendEmailCode(@RequestParam @ApiParam(value = "邮箱", required = true) @NotNull String email, String ipAddress) {
		Assert.notNull(email, I18nUtil.language("crm.not_bind_email"));
		Assert.isTrue(DataUtil.isValidEmail(email), I18nUtil.language("crm.email_fail"));
		String dataKey = KeyConstant.CODE_KEY_PREFIX + KeyConstant.VALIDATE_CODE_EMAIL + email;
		String dataCountValue = !StringUtils.isEmpty(ipAddress) ? ipAddress : email;
		String countKey = KeyConstant.CODE_KEY_PREFIX + KeyConstant.VALIDATE_CODE_EMAIL_COUNT + dataCountValue;
		//Assert.isTrue(!redisTemplate.hasKey(dataKey), I18nUtil.language("return.send_more"));
		long count = redisTemplate.opsForValue().increment(countKey, 1).longValue();
		if (count == 1) {
			redisTemplate.expire(countKey, 1, TimeUnit.DAYS);
		}
		Assert.isTrue(count <= sendSmsSize, I18nUtil.language("return.send_more"));
		// 生成验证码， 并存储reids
		int max = 999999, min = 100000;
		int code = (int) (Math.random() * (max - min) + min);
		redisTemplate.opsForValue().set(dataKey, code, 600, TimeUnit.SECONDS);
		log.info("发送邮箱入参={},{},{}", email, ipAddress, code);
		emailValidateCode(email, code);
	}
}
