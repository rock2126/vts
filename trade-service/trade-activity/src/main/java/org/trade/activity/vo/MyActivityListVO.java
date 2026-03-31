
package org.trade.activity.vo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;


@Data
@Schema(description = "MyActivityListVO", description = "MyActivityListVO")
public class MyActivityListVO {

	@Schema(description = "活动订单号")
	private String activityOrderNo;

	@Schema(description = "活动名称")
	private String activityName;

	@Schema(description = "报名时间")
	private Date signupTime;

	@Schema(description = "结束时间")
	private Date endTime;

	@Schema(description = "活动状态")
	private Boolean status;

	@Schema(description = "累计充值金额")
	private BigDecimal totalRechargeAmount;

	@Schema(description = "可享赠金")
	private BigDecimal remainingRewardAmount;

	@Schema(description = "已释放金额")
	private BigDecimal totalClaimedAmount;


}
