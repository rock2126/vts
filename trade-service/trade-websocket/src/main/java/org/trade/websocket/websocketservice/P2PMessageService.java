package org.trade.websocket.websocketservice;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.plugin.mqtt.service.IMqttProducerService;
import org.springblade.core.plugin.mqtt.util.MqttUtil;
import org.springblade.core.plugin.mqtt.vo.TopicPackageData;
import org.trade.websocket.bo.ServerRespVO;
import org.trade.websocket.bo.SocketData;
import org.trade.websocket.bo.SocketHeader;
import org.trade.websocket.constant.AppConst;
import org.trade.websocket.constant.SocketServiceConst;
import org.trade.websocket.constant.TopicServiceConst;
import org.trade.websocket.dto.P2PBody;
import org.trade.websocket.server.service.ISocketService;
import org.trade.websocket.server.utils.SocketUtil;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * P2P消息（消息方向： websocket>mqtt）
 * body格式如下:
 * {
 *      toUserId: 'xxxxx', 接收人
 *      messageType: '1',  // 消息类型，见 P2PContentType 枚举类
 *      extData: {},  // 附加数据，根据 messageType进行定义即可
 * }
 */
@Slf4j
@Component(SocketServiceConst.WEBSOCKET_SERVICE_P2P)
public class P2PMessageService implements ISocketService {
	@Resource
	private IMqttProducerService mqttSendService;

	/**
	 * 数据方向：客户端》socket服务》MQ
	 *
	 * @param direction 消息方向，1端侧上送（用户>服务器），2服务器下发（服务器>用户）
	 * @param data      数据内容
	 * @return
	 */
	@Override
	public boolean handle(String direction, SocketData data) {
		SocketHeader header = data.getHeader();

		// 转换消息体对象
		P2PBody body = JSONObject.parseObject(JSON.toJSONString(data.getBody()), P2PBody.class);

		// 组合MQ主题名称，获取真实的主题名称（为了防止用户冲突，拼接租户）
		String sendToTopic = MqttUtil.getRealTopic(TopicServiceConst.TOPIC_P2P, String.format("%s_%s", header.getTenantId(), body.getToUserId()));
		// 发送MQTT消息
		boolean flag = mqttSendService.sendToMqtt(header.getTenantId(), sendToTopic, new TopicPackageData(SocketUtil.escapeTopicHeader(AppConst.MESSAGE_ID_P2P, data.getHeader()), body));

		// 回复客户端消息
		SocketUtil.sendMessage(data.getChannel(), new ServerRespVO(header.getMsgId(), header.getFlowId(), flag ? ServerRespVO.success : ServerRespVO.failure));
		return true;
	}

}
