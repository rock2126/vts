package org.trade.core.serviceUtils.impl;


import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.SneakyThrows;
import org.springblade.common.constant.RabbitMqConstant;
import org.springblade.common.enums.MessagePushEnum;
import org.springblade.common.vo.TemplateEmailVO;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.api.R;
import org.springblade.plugin.message.vo.TemplateMessageVO;
import org.springblade.system.entity.User;
import org.springblade.system.feign.IUserClient;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.trade.core.dto.TradeRecordsCreateDTO;
import org.trade.core.dto.TradeRecordsMsgDTO;
import org.trade.core.entity.AccountEntity;
import org.trade.core.entity.BagOrderEntity;
import org.trade.core.entity.SymbolGroupEntity;
import org.trade.core.entity.SymbolsEntity;
import org.trade.core.enums.AccountStatus;
import org.trade.core.enums.OrderType;
import org.trade.core.enums.TradeDirection;
import org.trade.core.service.ISymbolGroupService;
import org.trade.core.service.ISymbolsService;
import org.trade.core.serviceUtils.ISendMessageService;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 发送消息 服务实现类
 */
@Service
@RefreshScope
public class SendMessageServiceImpl implements ISendMessageService {

	@Autowired
	private RabbitTemplate rabbitTemplate;
	@Autowired
	private IUserClient userClient;

	@Value("${sms.open}")
	private Boolean smsOpen;

	@Autowired
	private ISymbolsService symbolsService;

	@Autowired
	private ISymbolGroupService symbolGroupService;

	@Async
	@Override
	public void msgAccountStatus(Long id, Long clientId, AccountStatus accountStatus) {
		JSONObject jsonParam = new JSONObject();
		jsonParam.put("accountId", id);
		jsonParam.put("status", accountStatus.name());

		TemplateMessageVO templateMessage = new TemplateMessageVO(clientId, "msg-account-status", jsonParam.toJSONString());
		rabbitTemplate.convertAndSend(RabbitMqConstant.MESSAGE_SEND_TEMPLATE_QUEUE, JSON.toJSONString(templateMessage));
	}

	@Async
	@Override
	public void msgAccountMoneyChange(AccountEntity account, String type) {
		JSONObject jsonParam = new JSONObject();
		jsonParam.put("accountId", account.getId());
		jsonParam.put("type", type);
		jsonParam.put("money", account.getMoney().setScale(2, RoundingMode.DOWN));
		TemplateMessageVO templateMessage = new TemplateMessageVO(account.getClientId(), "msg-account-money-change", jsonParam.toJSONString());
		rabbitTemplate.convertAndSend(RabbitMqConstant.MESSAGE_SEND_TEMPLATE_QUEUE, JSON.toJSONString(templateMessage));
	}

	@Async
	@Override
	public void msgOrderCreate(Long clientId, Long orderId) {
		JSONObject jsonParam = new JSONObject();
		jsonParam.put("orderId", orderId);
		TemplateMessageVO templateMessage = new TemplateMessageVO(clientId, "msg-order-create", jsonParam.toJSONString());
		rabbitTemplate.convertAndSend(RabbitMqConstant.MESSAGE_SEND_TEMPLATE_QUEUE, JSON.toJSONString(templateMessage));
	}

	@Async
	@Override
	public void msgOrderTrade(Long tradeAccountId, Long clientId, Long orderId, BigDecimal tradeVolume, String symbol, OrderType orderType, TradeDirection tradeDirection, BigDecimal price) {
		User user = userClient.userInfoById(clientId).getData();
		JSONObject jsonParam = new JSONObject();
		jsonParam.put("orderId", orderId);
		jsonParam.put("tradeVolume", tradeVolume.setScale(2, RoundingMode.DOWN));
		jsonParam.put("symbol", symbol);
		jsonParam.put("orderType", OrderType.getNameByCode(orderType.getCode()));
		jsonParam.put("tradeDirection", tradeDirection.getName());
		jsonParam.put("tradeAccountId", tradeAccountId);
		jsonParam.put("userUid", user.getAccount());
		jsonParam.put("price", price != null ? price.stripTrailingZeros().toPlainString() : "");
		TemplateMessageVO templateMessage = new TemplateMessageVO(clientId, MessagePushEnum.DELEGATED.getCode(), jsonParam.toJSONString());
		rabbitTemplate.convertAndSend(RabbitMqConstant.MESSAGE_SEND_TEMPLATE_QUEUE, JSON.toJSONString(templateMessage));
		if (!StringUtils.isEmpty(user.getEmail())) {
			TemplateEmailVO templateEmail = new TemplateEmailVO(user.getEmail(), MessagePushEnum.DELEGATED.getCode(), jsonParam.toJSONString(), null);
			if (smsOpen) {
				//rabbitTemplate.convertAndSend(RabbitMqConstant.EMAIL_SEND_EMAIL_QUEUE, JSON.toJSONString(templateEmail));
			}
		}
	}

	@Async
	@Override
	public void msgRechargeCashoutExamine(Long accountId, Long clientId, String type) {
		JSONObject jsonParam = new JSONObject();
		jsonParam.put("accountId", accountId);
		jsonParam.put("type", type);
		TemplateMessageVO templateMessage = new TemplateMessageVO(clientId, "msg-recharge-cashout-examine", jsonParam.toJSONString());
		rabbitTemplate.convertAndSend(RabbitMqConstant.MESSAGE_SEND_TEMPLATE_QUEUE, JSON.toJSONString(templateMessage));
	}

	@Async
	@Override
	public void msgClientMargin(Long clientId, Long bagOrderId, String type) {
		R<User> userR = userClient.userInfoById(clientId);
		User user = userR.getData();
		JSONObject jsonParam = new JSONObject();
		jsonParam.put("account", user.getAccount());
		jsonParam.put("bagOrderId", bagOrderId);
		jsonParam.put("type", type);
		TemplateMessageVO templateMessage = new TemplateMessageVO(user.getId(), "msg-client-margin", jsonParam.toJSONString());
		rabbitTemplate.convertAndSend(RabbitMqConstant.MESSAGE_SEND_TEMPLATE_QUEUE, JSON.toJSONString(templateMessage));
	}

	@Override
	@Async
	public void tradeSuc(TradeRecordsCreateDTO tradeRecordsCreateDTO, BagOrderEntity bagOrder) {
		TradeRecordsMsgDTO tradeRecordsMsgDTO = new TradeRecordsMsgDTO();
		BeanUtils.copyProperties(tradeRecordsCreateDTO, tradeRecordsMsgDTO);
		tradeRecordsMsgDTO.setBagOrderId(bagOrder.getId());
		SymbolsEntity symbolsEntity = symbolsService.getSymbol(tradeRecordsCreateDTO.getSymbol());
		tradeRecordsMsgDTO.setSymbolGroupId(symbolsEntity.getSymbolGroupId());
		tradeRecordsMsgDTO.setUserId(bagOrder.getUserId());
		SymbolGroupEntity symbolGroupEntity = symbolGroupService.getById(symbolsEntity.getSymbolGroupId());
		tradeRecordsMsgDTO.setSymbolGroupName(symbolGroupEntity.getGroupName());
		//平仓通知结算
		if (bagOrder.getClosePrice() != null && bagOrder.getClosePrice().compareTo(BigDecimal.ZERO) > 0) {
			rabbitTemplate.convertAndSend(RabbitMqConstant.TRADE_ORDER_ACTIVITY_QUEUE, JSON.toJSONString(tradeRecordsMsgDTO));
		}
	}
}
