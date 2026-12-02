package org.springblade.plugin.email.rabbitmq.handler;

import com.alibaba.fastjson.JSONObject;
import com.rabbitmq.client.Channel;
import com.tencentcloudapi.common.Credential;
import com.tencentcloudapi.common.exception.TencentCloudSDKException;
import com.tencentcloudapi.common.profile.ClientProfile;
import com.tencentcloudapi.common.profile.HttpProfile;
import com.tencentcloudapi.ses.v20201002.SesClient;
import com.tencentcloudapi.ses.v20201002.models.SendEmailRequest;
import com.tencentcloudapi.ses.v20201002.models.Template;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.constant.RabbitMqConstant;
import org.springblade.common.enums.MessagePushEnum;
import org.springblade.plugin.email.vo.TemplateEmailVO;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springblade.plugin.email.service.CloudflareVerificationEmail;

/**
 * 发送邮件队列 处理器
 *
 * @author yangkai.shen
 */
@Slf4j
@RabbitListener(queues = RabbitMqConstant.EMAIL_SEND_EMAIL_QUEUE, ackMode = "MANUAL")
@Component
@RequiredArgsConstructor
public class SendEmailQueueHandler {
	private final Optional<CloudflareVerificationEmail> cloudflare;

	@RabbitHandler
	public void sendEmailHandlerManualAck(String payload, Message message, Channel channel) throws IOException {
		long tag = message.getMessageProperties().getDeliveryTag();
		try {
			TemplateEmailVO mail = JSONObject.parseObject(payload, TemplateEmailVO.class);
			if (mail == null) {
				throw new IllegalArgumentException("Missing email payload");
			}
			if (cloudflare.isPresent() && (MessagePushEnum.CODE.getCode().equals(mail.getTemplateCode())
				|| "email-validate-code".equals(mail.getTemplateCode()))) {
				cloudflare.get().send(mail);
			} else {
				sendEmail(mail);
			}
		} catch (IOException | RuntimeException | TencentCloudSDKException failure) {
			log.warn("Email submission failed ({})", failure.getClass().getSimpleName());
			channel.basicNack(tag, false, false);
			return;
		}
		channel.basicAck(tag, false);
	}

	private void sendEmail(TemplateEmailVO templateEmailVO) throws TencentCloudSDKException {
		Credential cred = new Credential(System.getenv("TENCENT_SECRET_ID"), System.getenv("TENCENT_SECRET_KEY"));

		HttpProfile httpProfile = new HttpProfile();
		httpProfile.setEndpoint("ses.ap-hongkong.tencentcloudapi.com");

		ClientProfile clientProfile = new ClientProfile();
		clientProfile.setHttpProfile(httpProfile);

		SesClient client = new SesClient(cred, "ap-hongkong", clientProfile);

		SendEmailRequest req = new SendEmailRequest();

		req.setFromEmailAddress("mrjygold@mrjyglobal.com");

		req.setDestination(new String[]{templateEmailVO.getToEmail()}); // 替换实际收件邮箱

		req.setSubject(MessagePushEnum.getDescriptionByCode(templateEmailVO.getTemplateCode()));

		Template template = new Template();
		template.setTemplateID(MessagePushEnum.getTemplateIdByCode(templateEmailVO.getTemplateCode()));
		template.setTemplateData(templateEmailVO.getTemplateParam()); // 模板变量JSON
		req.setTemplate(template);
		client.SendEmail(req);
	}
}
