package org.trade.websocket.bo;

import com.alibaba.fastjson.annotation.JSONField;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.netty.channel.Channel;
import lombok.Data;

/**
 * websocket 包 结构体
 */
@Data
public class SocketData {

	/**
	 * 消息头
	 */
	private SocketHeader header;

	/**
	 * TCP长链信息（不进行序列化）
	 */
	@JsonIgnore
	@JSONField(serialize = false, deserialize = false)
	private Channel channel;

	/**
	 * body体
	 */
	private Object body;

	public SocketData() {
	}

	public SocketData(SocketHeader header, Object body) {
		this.header = header;
		this.body = body;
	}
}
