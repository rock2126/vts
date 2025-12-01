package org.trade.crm.serviceUtils.impl;


import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import io.jsonwebtoken.lang.Assert;
import io.swagger.annotations.ApiModelProperty;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.cache.CacheKeys;
import org.springblade.common.constant.RabbitMqConstant;
import org.springblade.common.enums.MessagePushEnum;
import org.springblade.common.utils.I18nUtil;
import org.springblade.common.vo.TemplateEmailVO;
import org.springblade.core.log.logger.BladeLogger;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.secure.BladeUser;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.api.R;
import org.springblade.plugin.message.vo.TemplateMessageVO;
import org.springblade.resource.vo.TemplateSmsVO;
import org.springblade.system.entity.User;
import org.springblade.system.feign.IUserClient;
import org.springblade.system.feign.IUserSearchClient;
import org.springblade.system.vo.SelectUserAccountVO;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.trade.crm.constant.CrmLockConstant;
import org.trade.crm.constant.KeyConstant;
import org.trade.crm.entity.KycAuthEntity;
import org.trade.crm.enums.ExamineStatus;
import org.trade.crm.enums.TeamlateCodeEnum;
import org.trade.crm.feign.IClient;
import org.trade.crm.service.IClientService;
import org.trade.crm.serviceUtils.ISendSmsService;
import org.trade.crm.util.DataUtil;
import org.trade.crm.vo.detail.ClientUserVO;
import org.trade.crm.vo.save.ClientSaveVO;

import javax.annotation.Resource;
import java.math.RoundingMode;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 发送短信消息 服务实现类
 */
@Service
@RefreshScope
@Slf4j
public class SendSmsServiceImpl implements ISendSmsService {

	@Autowired
	private RabbitTemplate rabbitTemplate;
	@Autowired
	private IUserClient userClient;
	@Value("${sms.open}")
	private Boolean smsOpen;

	@Autowired
	private RedisTemplate redisTemplate;

	@Value("${sms.send.size}")
	private Integer sendSmsSize;

	@Resource
	private IUserSearchClient userSearchClient;

	@Resource
	public BladeLogger bladeLogger;



	@Async
	@Override
	public void smsRegisterSuccess(String nationCode, String phone, String uid) {

	}

	@Async
	@Override
	public void smsValidateCode(String nationCode, String phone, String code) {
		JSONObject jsonParam = new JSONObject();
		jsonParam.put("code", code);
		jsonParam.put("nationCode", nationCode);
		jsonParam.put("phone", phone);
		TemplateSmsVO templateSms = new TemplateSmsVO(phone, TeamlateCodeEnum.SMS_VALIDATE_CODE.getCode(), jsonParam.toJSONString(), "zh-CN");
		if (smsOpen) {
			rabbitTemplate.convertAndSend(RabbitMqConstant.SMS_SEND_SMS_QUEUE, JSON.toJSONString(templateSms));
		}
		log.info("{}手机验证码发送成功", phone);
	}


	@Override
	@RedisLock(value = CrmLockConstant.PHONE_LOCK, param = "#phone")
	public void sendPhoneCode(String nationCode, String phone, String ipAddress) {
		Assert.notNull(nationCode, I18nUtil.language("crm.not_set_phone_area_code"));
		Assert.notNull(phone, I18nUtil.language("crm.not_bind_phone"));
		Assert.isTrue(DataUtil.isValidPhoneNumber(nationCode + phone), I18nUtil.language("crm.phone_fail"));
		String dataKey = KeyConstant.CODE_KEY_PREFIX + KeyConstant.VALIDATE_CODE_PHONE + phone;
		String dataCountValue = !StringUtils.isEmpty(ipAddress) ? ipAddress : phone;
		String countKey = KeyConstant.CODE_KEY_PREFIX + KeyConstant.VALIDATE_CODE_PHONE_COUNT + dataCountValue;
		//Assert.isTrue(!redisTemplate.hasKey(dataKey), I18nUtil.language("return.send_more"));
		long count = redisTemplate.opsForValue().increment(countKey, 1).longValue();
		if (count == 1) {
			redisTemplate.expire(countKey, 1, TimeUnit.DAYS);
		}
		Assert.isTrue(count <= sendSmsSize.intValue(), I18nUtil.language("return.send_more"));
		// 生成验证码， 并存储reids
		int max = 999999, min = 100000;
		int code = (int) (Math.random() * (max - min) + min);
		redisTemplate.opsForValue().set(dataKey, code, 600, TimeUnit.SECONDS);
		log.info("发送手机验证码入参={},{},{}", phone, code, ipAddress);
		nationCode = nationCode.replace("+", "");
		smsValidateCode(nationCode, phone, String.valueOf(code));
	}

	@Override
	public Boolean getPhone(String phoneAreaCode, String phone) {
		R<List<String>> listR = userSearchClient.selectUserAccount(new SelectUserAccountVO(phone, null));
		Assert.isTrue(listR.isSuccess(), I18nUtil.language("validate.not_null"));
		List<String> accountPhoneList = listR.getData();
		return accountPhoneList.size() > 0;
	}

	@Override
	public void sendKycAuthMsg(KycAuthEntity kycAuth) {
		JSONObject jsonParam = new JSONObject();
		R<User> userR = userClient.userInfoById(kycAuth.getClientId());
		jsonParam.put("userUid", userR.getData().getAccount());
		String language = (String) redisTemplate.opsForValue().get(CacheKeys.USER_LANGUAGE_KEY + kycAuth.getClientId());
		language = (language == null || language.trim().equals("")) ? "zh-TW" : language;
		jsonParam.put("status",kycAuth.getStatus().equals(ExamineStatus.SUCCESS)?I18nUtil.languageStr("crm.audit.kyc.status.suc",language):I18nUtil.language("crm.audit.kyc.status.fail",language));
		jsonParam.put("remark",kycAuth.getRemark());
		TemplateMessageVO templateMessage = new TemplateMessageVO(kycAuth.getClientId(), MessagePushEnum.KYC_AUTH.getCode(), jsonParam.toJSONString());
		rabbitTemplate.convertAndSend(RabbitMqConstant.MESSAGE_SEND_TEMPLATE_QUEUE, JSON.toJSONString(templateMessage));
		if(!StringUtils.isEmpty(userR.getData().getEmail())){
			TemplateEmailVO templateEmail = new TemplateEmailVO(userR.getData().getEmail(), MessagePushEnum.KYC_AUTH.getCode(), jsonParam.toJSONString(), null);
			if (smsOpen) {
				rabbitTemplate.convertAndSend(RabbitMqConstant.EMAIL_SEND_EMAIL_QUEUE, com.alibaba.fastjson.JSON.toJSONString(templateEmail));
			}
		}


	}

	@Override
	public void sendRegisterMsg(String uid,Long userId) {
		JSONObject jsonParam = new JSONObject();
		jsonParam.put("userUid", uid);
		TemplateMessageVO templateMessage = new TemplateMessageVO(userId, MessagePushEnum.REGISTER.getCode(), jsonParam.toJSONString());
		rabbitTemplate.convertAndSend(RabbitMqConstant.MESSAGE_SEND_TEMPLATE_QUEUE, JSON.toJSONString(templateMessage));
	}


}
