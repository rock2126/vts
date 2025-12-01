package org.trade.core.vo.ws;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.trade.core.enums.WsOrderSyncType;
import org.trade.core.vo.page.BagOrderPageVO;
import org.trade.core.vo.page.OrdersPageVO;

import java.io.Serializable;
import java.util.List;

/**
 * websocket 订单信息同步
 */
@Data
public class WsInfoSyncVO implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 交易账户ID
	 */
	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "交易账户ID")
	private Long accountId;

	/**
	 * 类型
	 */
	@ApiModelProperty(value = "类型")
	private WsOrderSyncType type;
}
