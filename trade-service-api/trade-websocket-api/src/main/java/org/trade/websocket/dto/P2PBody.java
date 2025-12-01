package org.trade.websocket.dto;

import lombok.Data;
import org.trade.websocket.enmus.P2PContentType;

/**
 * websocket P2P 消息体 对象
 */
@Data
public class P2PBody {

	/**
	 * 接收人
	 */
	private String toUserId;
	/**
	 * 消息类型
	 */
	private Integer messageType;

	/**
	 * 附加参数
	 */
	private Object extData;

	public P2PBody() {
	}

	public P2PBody(String toUserId, Object extData) {
		this.toUserId = toUserId;
		this.messageType = P2PContentType.CHAT.getId();
		this.extData = extData;
	}

	public P2PBody(String toUserId, Integer messageType, Object extData) {
		this.toUserId = toUserId;
		this.messageType = messageType;
		this.extData = extData;
	}
}
