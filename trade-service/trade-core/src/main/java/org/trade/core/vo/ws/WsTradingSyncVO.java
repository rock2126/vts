package org.trade.core.vo.ws;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.trade.core.entity.TradeRecordsEntity;
import org.trade.core.vo.page.BagOrderPageVO;
import org.trade.core.vo.page.OrdersPageVO;

import java.util.List;

/**
 * websocket 成交信息同步
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WsTradingSyncVO extends WsInfoSyncVO {
	private static final long serialVersionUID = 1L;

	/**
	 * 成交记录信息
	 */
	@Schema(description = "成交记录信息")
	private List<TradeRecordsEntity> tradeRecordsList;

}
