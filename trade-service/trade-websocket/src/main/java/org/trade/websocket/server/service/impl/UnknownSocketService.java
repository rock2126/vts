package org.trade.websocket.server.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.trade.websocket.bo.ServerRespVO;
import org.trade.websocket.bo.SocketData;
import org.trade.websocket.bo.SocketHeader;
import org.trade.websocket.constant.SocketServiceConst;
import org.trade.websocket.server.service.ISocketService;
import org.trade.websocket.server.utils.SocketUtil;
import org.springframework.stereotype.Component;

/**
 * @Description 未知协议打印
 * @Author zhaoxz
 * @Data 2021/12/26
 */
@Slf4j
@Component(SocketServiceConst.WEBSOCKET_SERVICE_UNKNOWN)
public class UnknownSocketService implements ISocketService {

	/**
	 * 业务处理
	 *
	 * @return
	 */
	@Override
	public boolean handle(String direction, SocketData data) {
		log.debug("WS Server，[未知消息], 上行, 消息流水号[{}]，消息内容[{}]", direction, data.getHeader().getFlowId(), data);
		SocketHeader header = data.getHeader();
		// 回复不支持的消息类型
		SocketUtil.sendMessage(data.getChannel(), new ServerRespVO(header.getMsgId(), header.getFlowId(), ServerRespVO.unsupported));
		return true;
	}

}
