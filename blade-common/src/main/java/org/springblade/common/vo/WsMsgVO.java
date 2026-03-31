package org.springblade.common.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springblade.common.enums.WsMsg;

import java.io.Serializable;

/**
 * websocket 消息类型
 */
@Data
public class WsMsgVO implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 用户ID
	 */
	@JsonSerialize(using = ToStringSerializer.class)
	@Schema(description = "用户ID")
	private Long userId;

	/**
	 * 类型
	 */
	@Schema(description = "类型")
	private WsMsg msgType;

	/**
	 * data
	 */
	@Schema(description = "data")
	private String data;
}

