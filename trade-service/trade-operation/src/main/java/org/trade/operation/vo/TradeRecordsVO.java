package org.trade.operation.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.trade.core.entity.TradeRecordsEntity;

/**
 * Created by lwb on 2024/11/19.
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "成交记录")
public class TradeRecordsVO extends TradeRecordsEntity {

	@Schema(description = "用户分组ID")
	private String accountGroupId;

	@Schema(description = "用户组名称")
	private String groupName;

	@Schema(description = "账户名")
	private String name;

	@Schema(description = "订阅symbol")
	private String subSymbol;

	@Schema(description = "品种小数位")
	private Integer symbolDecimal;
}
