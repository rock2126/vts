package org.springblade.resource.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.springblade.common.constant.PlatFormConstant;
import org.springblade.common.log.ContentLog;
import org.springblade.core.log.logger.BladeLogger;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.sms.enums.SmsStatusEnum;
import org.springblade.core.sms.model.SmsData;
import org.springblade.core.sms.model.SmsResponse;
import org.springblade.core.tool.utils.Func;
import org.springblade.resource.builder.SmsBuilder;
import org.springblade.resource.entity.Sms;
import org.springblade.resource.service.ISendSmsService;
import org.springblade.resource.service.ISmsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

/**
 * 短信发送 服务实现类
 */
@Service
public class SendSmsServiceImpl implements ISendSmsService {

	@Autowired
	private SmsBuilder smsBuilder;
	@Autowired
	private ISmsService smsService;

	@Resource
	public BladeLogger bladeLogger;

	/**
	 * 腾讯云【国际】短信验证码发送
	 *
	 * @param code
	 * @param nationCode
	 * @param phone
	 * @return
	 */
	@Override
	public Boolean sendTencentValidate(String code, String nationCode, String phone) {
		Map<String, String> params = new HashMap<>();
		params.put("1", code);
		SmsData smsData = new SmsData(params);
		// 获取配置
		String tenantId = AuthUtil.getTenantId();
		LambdaQueryWrapper<Sms> lqw = Wrappers.<Sms>query().lambda().eq(Sms::getTenantId, (tenantId == null || tenantId.trim().equals("")) ? "000000" : tenantId);
		lqw.eq(Sms::getStatus, SmsStatusEnum.ENABLE.getNum());
		Sms sms = smsService.getOne(lqw);
		SmsResponse response = smsBuilder.template(sms).sendMessage(nationCode, smsData, Func.toStrList(phone));
		if (response.isSuccess()) {
			ContentLog contentLog = ContentLog.builder()
				.platform(PlatFormConstant.RESOURCE)
				.description("手机发送短信验证码")
				.params("verification")
				.response(JSON.toJSONString(response))
				.build();
			bladeLogger.info("sms", JSON.toJSONString(contentLog));
		}
		return response.isSuccess();
	}


}
