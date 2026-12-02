package org.springblade.resource.rule.sms;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.yomahub.liteflow.annotation.LiteflowComponent;
import com.yomahub.liteflow.core.NodeComponent;
import org.springblade.resource.entity.Sms;
import org.springblade.resource.rule.context.SmsContext;
import org.springblade.resource.sms.TwilioSmsTemplate;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@LiteflowComponent(id = "twilioSmsRule", name = "Twilio SMS")
public class TwilioSmsRule extends NodeComponent {
	private final ObjectMapper json;
	private final RestClient http;

	public TwilioSmsRule(ObjectMapper json) {
		this.json = json;
		var transport = new SimpleClientHttpRequestFactory();
		transport.setConnectTimeout(5000);
		transport.setReadTimeout(15000);
		http = RestClient.builder().requestFactory(transport).build();
	}

	@Override
	public void process() {
		SmsContext context = getContextBean(SmsContext.class);
		Sms sms = context.getSms();
		context.setSmsTemplate(new TwilioSmsTemplate(http, json, context.getBladeRedis(), sms.getAccessKey(),
			sms.getSecretKey(), sms.getSignName(), sms.getTemplateId()));
	}
}
