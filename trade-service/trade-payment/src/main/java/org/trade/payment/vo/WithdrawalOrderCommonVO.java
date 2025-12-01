package org.trade.payment.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.trade.payment.entity.WithdrawalOrderEntity;

@Data
public class WithdrawalOrderCommonVO extends WithdrawalOrderEntity {

	@ApiModelProperty(value = "渠道名称展示字段")
	private String channelRevealName;

	@ApiModelProperty(value = "图标")
	private String channelIcon;


}
