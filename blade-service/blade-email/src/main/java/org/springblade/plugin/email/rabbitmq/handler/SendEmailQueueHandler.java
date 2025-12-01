package org.springblade.plugin.email.rabbitmq.handler;

import com.alibaba.csp.sentinel.util.StringUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.rabbitmq.client.Channel;
import com.tencentcloudapi.common.AbstractModel;
import com.tencentcloudapi.common.Credential;
import com.tencentcloudapi.common.exception.TencentCloudSDKException;
import com.tencentcloudapi.common.profile.ClientProfile;
import com.tencentcloudapi.common.profile.HttpProfile;
import com.tencentcloudapi.ses.v20201002.SesClient;
import com.tencentcloudapi.ses.v20201002.models.SendEmailRequest;
import com.tencentcloudapi.ses.v20201002.models.SendEmailResponse;
import com.tencentcloudapi.ses.v20201002.models.Template;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.util.EntityUtils;
import org.springblade.common.constant.PlatFormConstant;
import org.springblade.common.constant.RabbitMqConstant;
import org.springblade.common.enums.MessagePushEnum;
import org.springblade.common.log.ContentLog;
import org.springblade.core.log.logger.BladeLogger;
import org.springblade.core.secure.BladeUser;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.plugin.email.service.ISendFeignService;
import org.springblade.plugin.email.vo.TemplateEmailVO;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.io.IOException;
import java.util.TreeMap;

/**
 * 发送邮件队列 处理器
 *
 * @author yangkai.shen
 */
@Slf4j
@RabbitListener(queues = RabbitMqConstant.EMAIL_SEND_EMAIL_QUEUE)
@Component
public class SendEmailQueueHandler {

	@Autowired
	private ISendFeignService sendFeignService;

	@Resource
	public BladeLogger bladeLogger;

	@RabbitHandler
	public void sendEmailHandlerManualAck(String emailParamsStr, Message message, Channel channel) throws IOException {
		//  如果手动ACK,消息会被监听消费,但是消息在队列中依旧存在,如果 未配置 acknowledge-mode 默认是会在消费完毕后自动ACK掉
		final long deliveryTag = message.getMessageProperties().getDeliveryTag();
		try {
			log.info("发送邮件队列，手动ACK，接收消息：{}", emailParamsStr);
			if (JSONObject.isValidObject(emailParamsStr)) {
				TemplateEmailVO templateEmailVO = JSONObject.parseObject(emailParamsStr, TemplateEmailVO.class);
				if (templateEmailVO != null) {
					//sendFeignService.sendTemplateEmail(templateEmailVO);
//					if ("email-edit-password".equals(templateEmailVO.getTemplateCode())) {
//						templateEmailVO.setTemplateCode("GO2oT4");
//
//					} else if ("email-register-success".equals(templateEmailVO.getTemplateCode())) {
//						templateEmailVO.setTemplateCode("7CezN4");
//
//					} else if ("email-validate-code".equals(templateEmailVO.getTemplateCode())) {
//						templateEmailVO.setTemplateCode("OTO5Y3");
//					}
					sendEmail(templateEmailVO);
//					//send(templateEmailVO);
				}
			}
			// 通知 MQ 消息已被成功消费,可以ACK了
			channel.basicAck(deliveryTag, false);
		} catch (IOException e) {
			log.error("邮件发送失败={}", e.getMessage());
			channel.basicNack(deliveryTag, false, false);
		}
	}


	private static final String URL = "https://api-v4.mysubmail.com/mail/xsend";
	public static final String appid = "18422";
	public static final String appkey = "14981baecc38c53147df9c1a4c8cf988";

	public static String sign_type = "normal";

	public void send(TemplateEmailVO templateEmailVO) {
		TreeMap<String, String> requestData = new TreeMap<String, String>();
		JSONObject vars = new JSONObject();
		//组合请求数据
		requestData.put("appid", appid);
		requestData.put("to", templateEmailVO.getToEmail());
		requestData.put("project", templateEmailVO.getTemplateCode());
		requestData.put("sign_type", sign_type);
		requestData.put("signature", appkey);
		if (StringUtil.isBlank(templateEmailVO.getTemplateParam())) {
			return;
		}
		requestData.put("vars", templateEmailVO.getTemplateParam());
		System.out.println("requestData = " + requestData);
		//post请求
		HttpPost httpPost = new HttpPost(URL);
		httpPost.setHeader("Accept", "application/json");
		httpPost.setHeader("Content-Type", "application/json");
		StringEntity entity = new StringEntity(JSONObject.toJSONString(requestData), "UTF-8");
		httpPost.setEntity(entity);
		try {
			CloseableHttpClient closeableHttpClient = HttpClientBuilder.create().build();
			HttpResponse response = closeableHttpClient.execute(httpPost);
			HttpEntity httpEntity = response.getEntity();
			if (httpEntity != null) {
				String jsonStr = EntityUtils.toString(httpEntity, "UTF-8");
				BladeUser user = AuthUtil.getUser();
				ContentLog contentLog = ContentLog.builder()
					.platform(PlatFormConstant.RESOURCE)
					//.sender(user.getUserName())
					.description("邮箱发送验证码")
					.params(JSON.toJSONString(templateEmailVO))
					.response(jsonStr)
					.build();
				bladeLogger.info("email", JSON.toJSONString(contentLog));
			}
		} catch (Exception e) {
			log.error("发送邮箱失败={}", e.getMessage());
		}
	}


	public  void sendEmail(TemplateEmailVO templateEmailVO) {
		try {
			// 1. 认证信息（请从配置文件或环境变量中获取）
			Credential cred = new Credential(System.getenv("TENCENT_SECRET_ID"), System.getenv("TENCENT_SECRET_KEY"));
			// 2. 配置HTTP选项
			HttpProfile httpProfile = new HttpProfile();
			httpProfile.setEndpoint("ses.ap-hongkong.tencentcloudapi.com");
			// 3. 配置客户端选项
			ClientProfile clientProfile = new ClientProfile();
			clientProfile.setHttpProfile(httpProfile);
			// 4. 创建SES客户端
			SesClient client = new SesClient(cred, "ap-hongkong", clientProfile);
			// 5. 构建发送请求
			SendEmailRequest req = new SendEmailRequest();
			// 设置发件人（必须是已验证的邮箱）
			req.setFromEmailAddress("mrjygold@mrjyglobal.com");
			// 设置收件人（单个收件人示例）
			req.setDestination(new String[]{templateEmailVO.getToEmail()}); // 替换实际收件邮箱
			// 设置邮件主题
			req.setSubject(MessagePushEnum.getDescriptionByCode(templateEmailVO.getTemplateCode()));
			// 使用模板发送（需先在控制台创建模板）
			Template template = new Template();
			template.setTemplateID(MessagePushEnum.getTemplateIdByCode(templateEmailVO.getTemplateCode()));
			template.setTemplateData(templateEmailVO.getTemplateParam()); // 模板变量JSON
			req.setTemplate(template);
            /* 不使用模板的纯文本/HTML邮件示例
            Simple simple = new Simple();
            simple.setSubject("您的邮件主题");
            simple.setContent("邮件正文内容");
            req.setSimple(simple);
            */
			// 6. 发送邮件
			SendEmailResponse resp = client.SendEmail(req);
			// 7. 输出结果
			log.info("邮箱发送结果={}",AbstractModel.toJsonString(resp));
			bladeLogger.info("email", JSON.toJSON(templateEmailVO)+JSON.toJSONString(resp));
		} catch (TencentCloudSDKException e) {
			bladeLogger.info("email", JSON.toJSON(templateEmailVO)+JSON.toJSONString(e));
			log.info("发送失败: " + e.toString());
		}
	}

}
