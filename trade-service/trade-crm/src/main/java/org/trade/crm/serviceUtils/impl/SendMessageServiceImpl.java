package org.trade.crm.serviceUtils.impl;


import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.springblade.common.cache.CacheKeys;
import org.springblade.common.constant.RabbitMqConstant;
import org.springblade.core.cache.utils.CacheUtil;
import org.springblade.core.tool.api.R;
import org.springblade.plugin.message.vo.TemplateMessageVO;
import org.springblade.system.entity.User;
import org.springblade.system.feign.IUserClient;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.trade.core.entity.AccountEntity;
import org.trade.crm.entity.ClientEntity;
import org.trade.crm.service.IClientService;
import org.trade.crm.serviceUtils.ISendMessageService;

/**
 * 发送消息 服务实现类
 */
@Service
public class SendMessageServiceImpl implements ISendMessageService {

	@Autowired
	private RabbitTemplate rabbitTemplate;
	@Autowired
	private IClientService clientService;
	@Autowired
	private IUserClient userClient;

	@Async
	@Override
	public void msgKycAuth(Long clientId, String status) {
		JSONObject jsonParam = new JSONObject();
		jsonParam.put("status", status);

		TemplateMessageVO templateMessage = new TemplateMessageVO(clientId, "msg-kyc-auth", jsonParam.toJSONString());
		rabbitTemplate.convertAndSend(RabbitMqConstant.MESSAGE_SEND_TEMPLATE_QUEUE, JSON.toJSONString(templateMessage));
	}

	@Async
	@Override
	public void msgKycExamine(Long clientId, String status) {
		JSONObject jsonParam = new JSONObject();
		jsonParam.put("status", status);

		TemplateMessageVO templateMessage = new TemplateMessageVO(clientId, "msg-kyc-examine", jsonParam.toJSONString());
		rabbitTemplate.convertAndSend(RabbitMqConstant.MESSAGE_SEND_TEMPLATE_QUEUE, JSON.toJSONString(templateMessage));
	}
}
