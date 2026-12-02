package org.springblade.resource.sms;

import lombok.AllArgsConstructor;
import org.springblade.core.redis.cache.BladeRedis;
import org.springblade.core.sms.SmsTemplate;
import org.springblade.core.sms.model.SmsCode;
import org.springblade.core.sms.model.SmsData;
import org.springblade.core.sms.model.SmsResponse;
import org.springblade.core.sms.props.SmsProperties;
import org.springblade.core.tool.utils.StringUtil;

import java.time.Duration;
import java.util.Collection;

/**
 * 腾讯云短信发送类（本地实现，兼容 blade 4.7.0）
 */
@AllArgsConstructor
public class TencentSmsTemplate implements SmsTemplate {

	private static final String DEFAULT_NATION_CODE = "86";

	private final SmsProperties smsProperties;
	private final BladeRedis bladeRedis;
	private final SmsProviderClient providerClient;

	@Override
	public SmsResponse sendMessage(SmsData smsData, Collection<String> phones) {
		return sendMessage(DEFAULT_NATION_CODE, smsData, phones);
	}

	@Override
	public SmsResponse sendMessage(String nationCode, SmsData smsData, Collection<String> phones) {
		return providerClient.sendTencent(smsProperties, StringUtil.isBlank(nationCode) ? DEFAULT_NATION_CODE : nationCode, smsData, phones);
	}

	@Override
	public SmsCode sendValidate(SmsData smsData, String phone) {
		SmsCode smsCode = new SmsCode();
		boolean success = sendSingle(smsData, phone);
		if (success && StringUtil.isNotBlank(smsData.getKey())) {
			String id = StringUtil.randomUUID();
			String value = smsData.getParams().get(smsData.getKey());
			bladeRedis.setEx(cacheKey(phone, id), value, Duration.ofMinutes(30));
			smsCode.setId(id).setValue(value);
		} else {
			smsCode.setSuccess(Boolean.FALSE);
		}
		return smsCode;
	}

	@Override
	public boolean validateMessage(SmsCode smsCode) {
		String id = smsCode.getId();
		String value = smsCode.getValue();
		String phone = smsCode.getPhone();
		String cache = bladeRedis.get(cacheKey(phone, id));
		if (StringUtil.isNotBlank(value) && StringUtil.equalsIgnoreCase(cache, value)) {
			bladeRedis.del(cacheKey(phone, id));
			return true;
		}
		return false;
	}

}
