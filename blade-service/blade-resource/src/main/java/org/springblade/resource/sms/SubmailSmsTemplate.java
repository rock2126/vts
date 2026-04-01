package org.springblade.resource.sms;

import com.github.qcloudsms.SmsMultiSenderResult;
import com.github.qcloudsms.SubmailSmsMultiSender;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.redis.cache.BladeRedis;
import org.springblade.core.sms.SmsTemplate;
import org.springblade.core.sms.model.SmsCode;
import org.springblade.core.sms.model.SmsData;
import org.springblade.core.sms.model.SmsResponse;
import org.springblade.core.sms.props.SmsProperties;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.StringUtil;
import org.springframework.http.HttpStatus;

import java.time.Duration;
import java.util.Collection;

/**
 * 云信互联短信发送类（本地实现，兼容 blade 4.7.0）
 */
@Slf4j
@AllArgsConstructor
public class SubmailSmsTemplate implements SmsTemplate {

	private final SmsProperties smsProperties;
	private final BladeRedis bladeRedis;
	private final SubmailSmsMultiSender smsSender;

	@Override
	public SmsResponse sendMessage(SmsData smsData, Collection<String> phones) {
		try {
			String[] phoneArray = StringUtil.toStringArray(phones);
			String[] params = StringUtil.toStringArray(smsData.getParams().values());
			SmsMultiSenderResult result = smsSender.sendWithParam(
				smsProperties.getSignName(),
				phoneArray,
				Func.toInt(smsProperties.getTemplateId()),
				params,
				"", "", "");
			if (result.result == 0) {
				return new SmsResponse(Boolean.TRUE, result.result, result.toString());
			} else {
				log.warn("云信互联短信发送失败，phones:{}，result:{}", phones, result);
				return new SmsResponse(Boolean.FALSE, result.result, result.toString());
			}
		} catch (Exception e) {
			e.printStackTrace();
			return new SmsResponse(Boolean.FALSE, HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
		}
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
