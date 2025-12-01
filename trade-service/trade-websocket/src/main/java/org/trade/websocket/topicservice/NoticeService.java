package org.trade.websocket.topicservice;

import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.plugin.mqtt.service.IMqttConsumerService;
import org.springblade.core.plugin.mqtt.vo.TopicHeader;
import org.springblade.core.tool.jackson.JsonUtil;
import org.springblade.core.tool.utils.Func;
import org.trade.websocket.bo.SocketData;
import org.trade.websocket.constant.AppConst;
import org.trade.websocket.constant.TopicServiceConst;
import org.trade.websocket.server.session.SubscribeManager;
import org.trade.websocket.server.utils.SocketUtil;
import org.trade.websocket.server.utils.TopicUtil;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 系统站内信广播（数据方向：mqtt > websocket > 用户）
 * 用户订阅Websocket主题：
 *      用户连接成功后，主动订阅 用户的 个人（{租户ID}/user/{用户ID}）、机构（{租户ID}/dept/{机构ID}）、
 *      部门（{租户ID}/post/{部门ID}）、角色（{租户ID}/role/{角色ID}） 主题频道。
 * 监听MQTT主题：
 *      在系统启动时，TopicDefaultLicenseRunner类中，默认监听了 Notice 的MQTT主题。
 */
@Slf4j
@Service(TopicServiceConst.TOPIC_NOTICE)
public class NoticeService implements IMqttConsumerService {

	private SubscribeManager subscribeManager = SubscribeManager.getInstance();

	/**
	 * 业务处理
	 *
	 * @param uuid        mqtt消息头ID
	 * @param topic       主题名称
	 * @param topicHeader 消息头
	 * @param topicBody   消息体
	 * @return
	 */
	@Override
	public boolean handle(UUID uuid, String topic, TopicHeader topicHeader, Object topicBody) {
		log.debug("WS Server，站内公告[Notice]，租户[{}]，MQ消息头ID[{}]，全局流水号[{}]，消息开始处理...", topicHeader.getTenantId(), uuid, topicHeader.getFlowId());

		// 转换 topic 消息内容值 Socket 对象（用于MQ发送过来的消息ID为notice，此处透传不做处理。）
		SocketData socketData = new SocketData(TopicUtil.escapeSocketHeader(AppConst.MESSAGE_ID_NOTICE, topicHeader), topicBody);

		// 格式化 MQ 消息内容，根据机构角色等发布频道消息，避免大量单个人员频道通知
		JSONObject jsonObject = JSONObject.parseObject(JsonUtil.toJson(topicBody));
		// 判断是否全部通知，全部通知在 广播频道 发布消息
		if ("0".equals(jsonObject.getString("isAll"))) {
			sendChannelNotice("public", topicHeader.getTenantId(), "1", null, socketData);
		} else {
			List<String> sendOverSessionList = new ArrayList<>();
			String tenantId = topicHeader.getTenantId();
			// 非全部通知，根据用户、角色、机构、部门 范围进行发送
			sendChannelNotice("user", tenantId, jsonObject.getString("userId"), sendOverSessionList, socketData);
			sendChannelNotice("role", tenantId, jsonObject.getString("roleId"), sendOverSessionList, socketData);
			sendChannelNotice("dept", tenantId, jsonObject.getString("deptId"), sendOverSessionList, socketData);
			sendChannelNotice("post", tenantId, jsonObject.getString("postId"), sendOverSessionList, socketData);
		}
		return true;
	}

	/**
	 * 发布消息通知
	 *
	 * @param type                范围类型
	 * @param tenantId            租户ID
	 * @param ids                 类型对应的ID列表
	 * @param sendOverSessionList
	 * @param data                发送订阅消息对象
	 */
	private void sendChannelNotice(String type, String tenantId, String ids, List<String> sendOverSessionList, SocketData data) {
		if (Func.isEmpty(ids)) {
			return;
		}
		// 遍历类型的ID列表
		Func.toStrList(ids).stream().forEach(id -> {
			// 组合主题，从订阅获取相关sessionId
			String topic = String.format("/%s/%s/%s", tenantId, type, id);
			// 根据租户、主题，查找对应的会话列表
			List<String> sessionIdList = subscribeManager.findAllSessionIdByTopic(topic);
			log.debug("WS Server，站内公告[Notice]，租户[{}]，根据主题[{}]获取订阅的会话个数[{}]", tenantId, topic, Func.isNotEmpty(sessionIdList) ? sessionIdList.size() : 0);
			if (Func.isNotEmpty(sessionIdList)) {
				if (sendOverSessionList != null) {
					// 防止重复通知，记录已通知列表，并根据当前要通知的，求取差集待通知列表（两个集合取差集， 取只在 sessionIdList中， 没在 sendOverSessionList 中的数据）
					sessionIdList = sessionIdList.stream().filter(sessionId -> !sendOverSessionList.contains(sessionId)).collect(Collectors.toList());
					sendOverSessionList.addAll(sessionIdList);
				}
				// 发送 socket 通知
				SocketUtil.sendMessageBySessionId(sessionIdList, data);
			}
		});
	}

}
