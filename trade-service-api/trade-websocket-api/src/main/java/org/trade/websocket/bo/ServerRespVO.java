package org.trade.websocket.bo;

import lombok.Data;

/**
 * 服务端响应
 * 回复方向： 服务端》客户端
 */
@Data
public class ServerRespVO {
	// *************** 通用错误码 **********************
	/**
	 * 成功
	 */
	public static final int success = 0;
	/**
	 * 失败
	 */
	public static final int failure = 1;
	/**
	 * 消息有误
	 */
	public static final int msg_error = 2;
	/**
	 * 不支持
	 */
	public static final int unsupported = 3;
	/**
	 * 解析失败
	 */
	public static final int parse_error = 4;
	/**
	 * 业务处理失败
	 */
	public static final int business_error = 5;

	// *************** 频道订阅错误码 **********************
	public static final int subscribe_tenant_error = 20001;


	/**
	 * 消息ID
	 */
	private String replyMsgId;

	/**
	 * 应答流水号 对应的终端消息的流水号
	 */
	private String replyFlowId;

	/**
	 * 0：成功<br>
	 * 1：失败<br>
	 * 2：消息有误<br>
	 * 3：不支持<br>
	 * 4：解析失败<br>
	 */
	private int replyCode;

	public ServerRespVO(String replyMsgId, String replyFlowId, int replyCode) {
		this.replyMsgId = replyMsgId;
		this.replyFlowId = replyFlowId;
		this.replyCode = replyCode;
	}

}
