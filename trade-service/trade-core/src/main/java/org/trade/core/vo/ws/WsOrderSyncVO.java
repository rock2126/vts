package org.trade.core.vo.ws;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.trade.core.entity.AccountEntity;
import org.trade.core.enums.WsOrderSyncType;
import org.trade.core.vo.page.BagOrderPageVO;
import org.trade.core.vo.page.OrdersPageVO;

import java.io.Serializable;
import java.util.List;

/**
 * websocket 订单信息同步
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WsOrderSyncVO extends WsInfoSyncVO {
	private static final long serialVersionUID = 1L;

	/**
	 * 全部持仓单信息
	 */
	@ApiModelProperty(value = "全部持仓单信息")
	private List<BagOrderPageVO> bagOrderList;

	/**
	 * 全部限价单信息
	 */
	@ApiModelProperty(value = "全部限价单信息")
	private List<OrdersPageVO> limiteOrderList;
}
