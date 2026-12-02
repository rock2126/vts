package org.springblade.resource.service.impl;

import lombok.RequiredArgsConstructor;
import org.springblade.core.sms.model.SmsData;
import org.springblade.resource.builder.SmsBuilder;
import org.springblade.resource.service.ISendSmsService;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class SendSmsServiceImpl implements ISendSmsService {
	private final SmsBuilder smsBuilder;

	@Override
	public Boolean sendVerificationCode(String code, String nationCode, String phone, String tenantId) {
		SmsData data = new SmsData(Map.of("code", code)).setKey("code");
		return smsBuilder.verificationTemplate(tenantId).sendMessage(nationCode, data, List.of(phone)).isSuccess();
	}
}
