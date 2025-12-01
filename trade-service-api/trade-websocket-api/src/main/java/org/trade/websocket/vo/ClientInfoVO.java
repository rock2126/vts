package org.trade.websocket.vo;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.trade.websocket.entity.ClientInfo;

@Data
@EqualsAndHashCode(callSuper = true)
public class ClientInfoVO extends ClientInfo {
	private static final long serialVersionUID = 1L;
	/**
	 * 在线状态 中文名称
	 */
	private String statusName;
}
