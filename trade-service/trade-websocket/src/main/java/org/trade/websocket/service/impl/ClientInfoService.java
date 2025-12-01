package org.trade.websocket.service.impl;

import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.AllArgsConstructor;
import org.springblade.common.dto.SymbolPriceDTO;
import org.springblade.common.vo.WsMsgVO;
import org.springblade.core.log.exception.ServiceException;
import org.springblade.core.mp.base.BaseServiceImpl;
import org.springblade.core.plugin.mqtt.service.IMqttProducerService;
import org.springblade.core.plugin.mqtt.util.MqttUtil;
import org.springblade.core.plugin.mqtt.vo.TopicHeader;
import org.springblade.core.plugin.mqtt.vo.TopicPackageData;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.constant.BladeConstant;
import org.springblade.core.tool.utils.Func;
import org.trade.websocket.constant.AppConst;
import org.trade.websocket.constant.TopicServiceConst;
import org.trade.websocket.dto.P2PBody;
import org.trade.websocket.enmus.OnlineStatus;
import org.trade.websocket.enmus.P2PContentType;
import org.trade.websocket.entity.ClientInfo;
import org.trade.websocket.mapper.ClientInfoMapper;
import org.trade.websocket.service.IClientInfoService;
import org.springframework.stereotype.Service;
import org.trade.websocket.service.IMarketService;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Websocket 客户端信息 服务类
 *
 * @author zhaoxz
 * @since 2022-07-03
 */
@AllArgsConstructor
@Service
public class ClientInfoService extends BaseServiceImpl<ClientInfoMapper, ClientInfo> implements IClientInfoService {

	private final IMqttProducerService mqttProducerService;
	private final IMarketService marketService;

	/**
	 * 校验参数
	 * @param tenantId
	 * @param ids
	 * @return
	 */
	private List<ClientInfo> checkClientInfo(String tenantId, String ids) {
		List<ClientInfo> list = this.list(Wrappers.<ClientInfo>lambdaQuery()
				.in(ClientInfo::getId, ids)
				.eq(ClientInfo::getIsDeleted, BladeConstant.DB_NOT_DELETED));
		if (Func.isEmpty(list) || list.stream().anyMatch(clientInfo -> OnlineStatus.ONLINE.getCode() != clientInfo.getStatus())) {
			throw new ServiceException("用户离线，请刷新列表后重试！");
		}

		// 非管理者验证是否同一个租户
		List<String> tenantIds = list.stream().map(clientInfo -> clientInfo.getTenantId()).distinct().collect(Collectors.toList());
		if (!tenantId.equals(BladeConstant.ADMIN_TENANT_ID) && !(tenantIds.size() == 1 && tenantIds.get(0).equals(tenantId))) {
			throw new ServiceException("无租户请求权限！");
		}

		return list;
	}

	/**
	 * 强制退出消息
	 * @param ids
	 * @return
	 */
	@Override
	public boolean sendForceLogoutMessage(String tenantId, String ids) {
		List<ClientInfo> list = checkClientInfo(tenantId, ids);
		// 遍历发送通知
		list.stream().forEach(clientInfo -> {
			TopicHeader header = new TopicHeader(Func.toStr(System.currentTimeMillis()), tenantId, Func.toStr(AuthUtil.getUserId()), AppConst.MESSAGE_ID_P2P);
			P2PBody body = new P2PBody(clientInfo.getUserId(), P2PContentType.FORCE_LOGOUT.getId(), null);
			String receiveTopic = MqttUtil.getRealTopic(TopicServiceConst.TOPIC_P2P, String.format("%s_%s", tenantId, clientInfo.getUserId()));
			mqttProducerService.sendToMqtt(tenantId, receiveTopic, new TopicPackageData(header, body));
		});
		return true;
	}

	/**
	 * 参数设置
	 *
	 * @param ids
	 * @param content
	 * @return
	 */
	@Override
	public boolean paramSettingMessage(String tenantId, String ids, String content) {
		List<ClientInfo> list = checkClientInfo(tenantId, ids);
		// 遍历发送通知
		list.stream().forEach(clientInfo -> {
			TopicHeader header = new TopicHeader(Func.toStr(System.currentTimeMillis()), tenantId, Func.toStr(AuthUtil.getUserId()), AppConst.MESSAGE_ID_P2P);
			P2PBody body = new P2PBody(clientInfo.getUserId(), P2PContentType.PARAM_SET.getId(), content);
			String receiveTopic = MqttUtil.getRealTopic(TopicServiceConst.TOPIC_P2P, String.format("%s_%s", tenantId, clientInfo.getUserId()));
			mqttProducerService.sendToMqtt(tenantId, receiveTopic, new TopicPackageData(header, body));
		});
		return true;
	}

	/**
	 * 发送聊天信息
	 *
	 * @param tenantId
	 * @param id
	 * @param content
	 * @return
	 */
	@Override
	public boolean sendChatMessage(String tenantId, String id, String content) {
		ClientInfo clientInfo = this.getById(id);
		// 验证当前用户状态
		if (Func.isEmpty(clientInfo) || OnlineStatus.ONLINE.getCode() != clientInfo.getStatus()) {
			throw new ServiceException("用户处于离线状态！");
		}

		// 验证是否发送自身
		if (Func.toStr(AuthUtil.getUserId()).equals(clientInfo.getUserId()) ) {
			throw new ServiceException("不允许发送消息至本人！");
		}

		// 非管理者验证是否同一个租户
		if (!AuthUtil.getTenantId().equals(BladeConstant.ADMIN_TENANT_ID) && !clientInfo.getTenantId().equals(AuthUtil.getTenantId())) {
			throw new ServiceException("无租户请求权限！");
		}
		// 发送MQ消息
		TopicHeader header = new TopicHeader(Func.toStr(System.currentTimeMillis()), tenantId, Func.toStr(AuthUtil.getUserId()), AppConst.MESSAGE_ID_P2P);
		P2PBody body = new P2PBody(clientInfo.getUserId(), P2PContentType.CHAT.getId(), content);
		String receiveTopic = MqttUtil.getRealTopic(TopicServiceConst.TOPIC_P2P, String.format("%s_%s", tenantId, clientInfo.getUserId()));
		return mqttProducerService.sendToMqtt(tenantId, receiveTopic, new TopicPackageData(header, body));
	}

	/**
	 * 发送大屏消息
	 * @param tenantId
	 * @param content
	 * @return
	 */
	@Override
	public boolean sendBigScreenMessage(String tenantId, Object content) {
		// 发送MQ消息
		TopicHeader header = new TopicHeader(Func.toStr(System.currentTimeMillis()), tenantId, Func.toStr(AuthUtil.getUserId(), "system"), AppConst.MESSAGE_ID_BIG_SCREEN);
		String receiveTopic = MqttUtil.getRealTopic(TopicServiceConst.TOPIC_BIG_SCREEN, tenantId);
		return mqttProducerService.sendToMqtt(tenantId, receiveTopic, new TopicPackageData(header, content));
	}

	/**
	 * 发送行情数据
	 * @param msgId
	 * @param msgBody
	 * @return
	 */
	@Override
	public boolean sendMarketMessage(String msgId, String msgBody) {
		SymbolPriceDTO symbolPrice = JSONObject.parseObject(msgBody, SymbolPriceDTO.class);
		// 发送 MQTT
		TopicHeader header = new TopicHeader(Func.toStr(System.currentTimeMillis()), "000000", Func.toStr(AuthUtil.getUserId(), "system"), msgId);
		String receiveTopic = MqttUtil.getRealTopic(TopicServiceConst.TOPIC_SYMBOL, "");
		return mqttProducerService.sendToMqtt("000000", receiveTopic, new TopicPackageData(header, symbolPrice));
		// 发送 Feign
//		marketService.sendPriceWs(symbolPrice);
//		return true;
	}

	@Override
	public boolean sendPaymentOrderStatus(String msgId, String msgBody) {
		// header :消息请求头
		TopicHeader topicHeader = new TopicHeader();
		topicHeader.setFlowId(String.valueOf(System.currentTimeMillis()));
		topicHeader.setMsgId("msg");
		topicHeader.setTenantId("000000");
		topicHeader.setUserId(AuthUtil.getUserId() != null ? String.valueOf(System.currentTimeMillis()) : null);
	    WsMsgVO wsMsgVO = JSONObject.parseObject(msgBody, WsMsgVO.class);
		String receiveTopic = MqttUtil.getRealTopic(TopicServiceConst.TOPIC_MSG, "");
		return mqttProducerService.sendToMqtt("000000", receiveTopic, new TopicPackageData(topicHeader, wsMsgVO));
	}
}
