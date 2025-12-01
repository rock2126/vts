package org.trade.websocket.bo;

import lombok.Data;

/**
 * 客户端响应 body 内容
 * 回复方向：客户端》服务器
 * 处理方式：在消息响应的服务类中，根据消息方向为依据，判断处理。
 */
@Data
public class ClientRespBody {
	/**
	 * 消息ID
	 */
	private String replyMsgId;

	// 应答流水号 对应的终端消息的流水号
	private String replyFlowId;

	/**
	 * 0：成功<br>
	 * 1：失败<br>
	 * 2：消息有误<br>
	 * 3：不支持<br>
	 * 4：解析失败<br>
	 */
	private int replyCode;

	public ClientRespBody(String replyMsgId, String replyFlowId, int replyCode) {
		this.replyMsgId = replyMsgId;
		this.replyFlowId = replyFlowId;
		this.replyCode = replyCode;
	}

}
