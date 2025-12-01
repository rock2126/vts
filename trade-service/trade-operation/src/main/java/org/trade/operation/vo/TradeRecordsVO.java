package org.trade.operation.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.trade.core.entity.TradeRecordsEntity;

/**
 * Created by lwb on 2024/11/19.
 */
@Data
@ApiModel(value = "成交记录", description = "成交记录VO")
public class TradeRecordsVO extends TradeRecordsEntity {

	@ApiModelProperty(value = "用户分组ID")
	private String accountGroupId;

	@ApiModelProperty(value = "用户组名称")
	private String groupName;

	@ApiModelProperty(value = "账户名")
	private String name;

	@ApiModelProperty(value = "订阅symbol")
	private String subSymbol;

	@ApiModelProperty(value = "品种小数位")
	private Integer symbolDecimal;
}
