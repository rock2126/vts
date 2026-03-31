package org.trade.payment.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.trade.payment.entity.WithdrawalOrderEntity;

@Data
public class WithdrawalOrderCommonVO extends WithdrawalOrderEntity {

	@Schema(description = "渠道名称展示字段")
	private String channelRevealName;

	@Schema(description = "图标")
	private String channelIcon;


}
