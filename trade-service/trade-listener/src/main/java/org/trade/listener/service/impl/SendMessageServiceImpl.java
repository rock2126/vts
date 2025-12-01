package org.trade.listener.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.nacos.common.utils.StringUtils;
import org.springblade.common.constant.RabbitMqConstant;
import org.springblade.common.enums.MessagePushEnum;
import org.springblade.common.vo.TemplateEmailVO;
import org.springblade.core.tool.api.R;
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
import org.trade.core.entity.AccountEntity;
import org.trade.core.feign.IAccountClient;
import org.trade.listener.param.MarginListenerParams;
import org.trade.listener.service.ISendMessageService;
import org.trade.listener.constant.KeyConstant;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.concurrent.TimeUnit;

/**
 * 发送消息 服务实现类
 */
@Service
@RefreshScope
public class SendMessageServiceImpl implements ISendMessageService {

	@Resource
	private  RabbitTemplate rabbitTemplate;
	@Resource
	private  RedisTemplate redisTemplate;
	@Resource
	private  IAccountClient accountClient;
	@Resource
	private  IUserClient userClient;

	@Value("${sms.open}")
	private Boolean smsOpen;

	@Async
	public void msgMarginListenerPush(MarginListenerParams marginListenerParams) {
		if (marginListenerParams.getClientId() == null) {
			R<AccountEntity> accountR = accountClient.getAccount(marginListenerParams.getClientId());
			AccountEntity account = accountR.getData();
			marginListenerParams.setClientId(account.getClientId());
		}
		// 获取当前日期
		String currentDate = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
		String redisKey = "order:msg:" + marginListenerParams.getOrderId() + ":" + currentDate;
		// 尝试设置值，过期时间为 1
		Boolean isNewOrder = redisTemplate.opsForValue().setIfAbsent(redisKey, "sent", 1, TimeUnit.DAYS);
		// 如果返回 true，表示是新的推送，可以发送消息
		if (isNewOrder != null && isNewOrder) {
			JSONObject jsonParam = new JSONObject();
			jsonParam.put("orderNo", marginListenerParams.getOrderId());
			jsonParam.put("tradeAccountId", marginListenerParams.getTradeAccountId());
			jsonParam.put("orderDirection", marginListenerParams.getOrderType());
			jsonParam.put("tradeVolume", marginListenerParams.getTradeVolume());
			jsonParam.put("price", marginListenerParams.getPrice());
			TemplateMessageVO templateMessage = new TemplateMessageVO(marginListenerParams.getClientId(), MessagePushEnum.FORCED_LIQUIDATION.getCode(), jsonParam.toJSONString());
			rabbitTemplate.convertAndSend(RabbitMqConstant.MESSAGE_SEND_TEMPLATE_QUEUE, JSON.toJSONString(templateMessage));
			User user = userClient.userInfoById(marginListenerParams.getClientId()).getData();
			if (!StringUtils.isEmpty(user.getEmail())) {
				TemplateEmailVO templateEmail = new TemplateEmailVO(user.getEmail(), MessagePushEnum.FORCED_LIQUIDATION.getCode(), jsonParam.toJSONString(), null);
				if (smsOpen) {
					rabbitTemplate.convertAndSend(RabbitMqConstant.EMAIL_SEND_EMAIL_QUEUE, com.alibaba.fastjson.JSON.toJSONString(templateEmail));
				}
			}
		}
	}

	@Async
	public void msgMarginPush(BigDecimal marginRatio, Long clientId, Long accountId) {
		User user = userClient.userInfoById(clientId).getData();
		JSONObject jsonParam = new JSONObject();
		jsonParam.put("marginRatio", marginRatio.setScale(2, BigDecimal.ROUND_DOWN));
		jsonParam.put("tradeAccountId", String.valueOf(accountId));
		jsonParam.put("userUid", user.getAccount());
		TemplateMessageVO templateMessage = new TemplateMessageVO(clientId, MessagePushEnum.INSUFFICEIENT_MARGIN_ACCOUNT.getCode(), jsonParam.toJSONString());
		rabbitTemplate.convertAndSend(RabbitMqConstant.MESSAGE_SEND_TEMPLATE_QUEUE, JSON.toJSONString(templateMessage));
		if (!StringUtils.isEmpty(user.getEmail())) {
			TemplateEmailVO templateEmail = new TemplateEmailVO(user.getEmail(), MessagePushEnum.INSUFFICEIENT_MARGIN_ACCOUNT.getCode(), jsonParam.toJSONString(), null);
			if (smsOpen) {
				rabbitTemplate.convertAndSend(RabbitMqConstant.EMAIL_SEND_EMAIL_QUEUE, com.alibaba.fastjson.JSON.toJSONString(templateEmail));
			}
		}
	}

	@Async
	public void msgMarginOrderPush(BigDecimal marginRatio, Long accountId, Long tradeAccountId, Long orderId) {
		R<AccountEntity> accountR = accountClient.getAccount(accountId);
		AccountEntity account = accountR.getData();
		Long clientId = account.getClientId();
		User user = userClient.userInfoById(clientId).getData();
		String countKey = KeyConstant.VALIDATE_ORDER_COUNT + orderId;
		long count = redisTemplate.opsForValue().increment(countKey, 1).longValue();
		if (count == 1) {
			// 计算到下一个0点的时间
			LocalDateTime now = LocalDateTime.now();
			LocalDateTime midnight = now.toLocalDate().plusDays(1).atStartOfDay();
			long secondsUntilMidnight = java.time.Duration.between(now, midnight).getSeconds();
			// 设置过期时间到下一个0点
			redisTemplate.expire(countKey, secondsUntilMidnight, TimeUnit.SECONDS);
		}
		//逐仓相同订单推送一天一次
		if (count > 1) {
			return;
		}
		JSONObject jsonParam = new JSONObject();
		jsonParam.put("orderNo", orderId);
		jsonParam.put("marginRatio", marginRatio.setScale(2, BigDecimal.ROUND_DOWN));
		jsonParam.put("tradeAccountId", String.valueOf(tradeAccountId));
		jsonParam.put("userUid", user.getAccount());
		TemplateMessageVO templateMessage = new TemplateMessageVO(clientId, MessagePushEnum.INSUFFICEIENT_MARGIN_ORDER.getCode(), jsonParam.toJSONString());
		rabbitTemplate.convertAndSend(RabbitMqConstant.MESSAGE_SEND_TEMPLATE_QUEUE, JSON.toJSONString(templateMessage));
		if (!StringUtils.isEmpty(user.getEmail())) {
			TemplateEmailVO templateEmail = new TemplateEmailVO(user.getEmail(), MessagePushEnum.INSUFFICEIENT_MARGIN_ORDER.getCode(), jsonParam.toJSONString(), null);
			if (smsOpen) {
				rabbitTemplate.convertAndSend(RabbitMqConstant.EMAIL_SEND_EMAIL_QUEUE, com.alibaba.fastjson.JSON.toJSONString(templateEmail));
			}
		}

	}

}
