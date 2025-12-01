package org.springblade.resource.rabbitmq.handler;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.ipi.cloud.interfaces.dto.ErrorInfo;
import com.ipi.cloud.sms.access.request.CloudSmsCore;
import com.ipi.cloud.sms.access.vo.SmsAccount;
import com.ipi.cloud.sms.access.vo.response.SmsBatchSmbitResult;
import com.ipi.cloud.sms.access.vo.response.SmsBatchSumbitResponse;
import com.rabbitmq.client.Channel;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.constant.RabbitMqConstant;
import org.springblade.resource.service.ISendSmsService;
import org.springblade.resource.vo.TemplateSmsVO;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * 发送SMS短信队列 处理器
 *
 * @author yangkai.shen
 */
@Slf4j
@RabbitListener(queues = RabbitMqConstant.SMS_SEND_SMS_QUEUE)
@Component
public class SendSmsQueueHandler {

	@Autowired
	private ISendSmsService sendSmsService;

	@RabbitHandler
	public void sendSmsHandlerManualAck(String smsParamsStr, Message message, Channel channel) {
		//  如果手动ACK,消息会被监听消费,但是消息在队列中依旧存在,如果 未配置 acknowledge-mode 默认是会在消费完毕后自动ACK掉
		final long deliveryTag = message.getMessageProperties().getDeliveryTag();
		try {
			log.info("发送SMS短信队列，手动ACK，接收消息：{}", smsParamsStr);

			if (JSONObject.isValidObject(smsParamsStr)) {
				TemplateSmsVO templateSms = JSONObject.parseObject(smsParamsStr, TemplateSmsVO.class);
				if (templateSms != null) {
					if (templateSms.getTemplateCode().equals("sms-validate-code")) {
						JSONObject paramJson = JSONObject.parseObject(templateSms.getTemplateParam());
						log.info("开始发送手机短信={}",JSON.toJSON(templateSms));
						sendSmsService.sendTencentValidate(paramJson.getString("code"), paramJson.getString("nationCode"), paramJson.getString("phone"));
						//send(templateSms);
						log.info("手机短信发送成功={}",templateSms.getTemplateParam());
					}
				}
			}
		} catch (Exception e) {
			log.error("发送短信失败={}",e);
			// 处理失败,重新压入MQ	channel.basicRecover();
		}finally {
			// 通知 MQ 消息已被成功消费,可以ACK了
			try {
				channel.basicAck(deliveryTag, false);
			} catch (IOException e) {
				log.error("发送短信失败={}",e);
				throw new RuntimeException(e);
			}
		}
	}


	public  void send(TemplateSmsVO templateSmsVO) {
		try{
			log.info("短信入参={}", JSON.toJSON(templateSmsVO));
			JSONObject paramJson = JSONObject.parseObject(templateSmsVO.getTemplateParam());
			String phone = paramJson.getString("phone");
			String pageResp = "";
			Map<String, String> phoneContentMap = new HashMap<>();
			phoneContentMap.put(phone, paramJson.getString("code"));
			SmsBatchSumbitResponse resp = CloudSmsCore.getInstance().batchTemplateSms("http://interface.i314.net:6666/interface/SendMsg",
				new SmsAccount("21727172609008", "13004975694", "Yrk83696"), "1", "250116112708664", phoneContentMap);
			log.info("短信返回结果={}", JSON.toJSON(resp));
			if (resp.isSuccess()) {
				SmsBatchSmbitResult result = resp.getBatchSmbitResult();
				pageResp = JSONObject.toJSONString(result);
			} else { // 提交返回错误
				ErrorInfo errorInfo = resp.getErrorInfo();
				pageResp = JSONObject.toJSONString(errorInfo);
			}
		}catch (Exception e){
			log.info("发送短信失败={}",e.getMessage());
			log.error("发送短信失败={}",e.getMessage());
		}
	}
}
