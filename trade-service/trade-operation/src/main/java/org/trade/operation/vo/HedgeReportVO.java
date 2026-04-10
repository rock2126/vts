package org.trade.operation.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springblade.common.serialize.BigDecimalSerialize;
import org.trade.core.enums.TradeDirection;
import org.trade.core.enums.OrderType;

import java.math.BigDecimal;
import java.util.Date;

/**
 * A-Book 对冲报表 VO
 */
@Data
@Schema(description = "对冲报表")
public class HedgeReportVO {

	@JsonSerialize(using = ToStringSerializer.class)
	@Schema(description = "订单ID")
	private Long id;

	@JsonSerialize(using = ToStringSerializer.class)
	@Schema(description = "账户ID")
	private Long clientId;

	@Schema(description = "账户名")
	private String name;

	@Schema(description = "账户组")
	private String groupName;

	@Schema(description = "交易品种")
	private String symbol;

	@Schema(description = "订单方向")
	private TradeDirection buySell;

	@Schema(description = "订单类型")
	private OrderType type;

	@Schema(description = "手数")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal orderVolume;

	@Schema(description = "成交价格")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal tradePrice;

	@Schema(description = "LP 订单ID")
	private String lpOrderId;

	@Schema(description = "LP 名称/数据源")
	private String lpName;

	@Schema(description = "对冲状态")
	private String hedgeStatus;

	@Schema(description = "LP 成交价格")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal lpExecPrice;

	@Schema(description = "LP 返回原始报文")
	private String lpResponse;

	@Schema(description = "创建时间")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date createTime;
}
