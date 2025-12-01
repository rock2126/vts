package org.trade.websocket.topicservice;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.plugin.mqtt.service.IMqttConsumerService;
import org.springblade.core.plugin.mqtt.vo.TopicHeader;
import org.springblade.core.tool.utils.Func;
import org.trade.websocket.bo.SocketData;
import org.trade.websocket.constant.AppConst;
import org.trade.websocket.constant.TopicServiceConst;
import org.trade.websocket.dto.DirectedBody;
import org.trade.websocket.server.session.SubscribeManager;
import org.trade.websocket.server.utils.SocketUtil;
import org.trade.websocket.server.utils.TopicUtil;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;


/**
 * 指定 websocket 主题频道 发送 socket 消息
 * 监听MQ：在系统启动时，监听消息 通过TopicDefaultLicenseRunner启动类实现；
 * 发送Websocket消息：通过MQ消息体中携带的Websocket频道，确定订阅此频道的用户，进行推送；
 */
@Slf4j
@Service(TopicServiceConst.TOPIC_DIRECTED)
public class DirectedService implements IMqttConsumerService {

	/**
	 * 订阅主题 管理器
	 */
	private SubscribeManager subscribeManager = SubscribeManager.getInstance();

	/**
	 * 业务处理
	 * 指定频道消息
	 *
	 * @param uuid        mqtt消息头ID
	 * @param topic       主题名称
	 * @param topicHeader 消息头
	 * @param topicBody   消息体
	 * @return
	 */
	@Override
	public boolean handle(UUID uuid, String topic, TopicHeader topicHeader, Object topicBody) {
		log.debug("WS Server，主题推送[Directed]，租户[{}]，MQ消息头ID[{}]，全局流水号[{}]，消息开始处理...", topicHeader.getTenantId(), uuid, topicHeader.getFlowId());
		// 转换消息体对象
		DirectedBody directedBody = JSONObject.parseObject(JSON.toJSONString(topicBody), DirectedBody.class);
		// 转换 topic 消息内容值 Socket 对象
		SocketData socketData =
				new SocketData(TopicUtil.escapeSocketHeader(AppConst.MESSAGE_ID_DIRECTED, topicHeader), directedBody);

		// 根据租户ID、主题，获取订阅的session列表信息，进行推送
		List<String> sessionIdList = subscribeManager.findAllSessionIdByTopic(directedBody.getTopic());
		if (Func.isNotEmpty(sessionIdList)) {
			log.debug("WS Server，主题推送[Directed]，租户[{}]，MQ消息头ID[{}]，全局流水号[{}]，广播通知会话个数[{}]。",
					topicHeader.getTenantId(), uuid, topicHeader.getFlowId(), sessionIdList.size());
			SocketUtil.sendMessageBySessionId(sessionIdList, socketData);
		} else {
			log.debug("WS Server，主题推送[Directed]，租户[{}]，MQ消息头ID[{}]，全局流水号[{}]，广播通知会话个数为0",
					topicHeader.getTenantId(), uuid, topicHeader.getFlowId());
		}
		return true;
	}

}
