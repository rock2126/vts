
package org.trade.activity.vo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;


@Data
@ApiModel(value = "MyActivityListVO", description = "MyActivityListVO")
public class MyActivityListVO {

	@ApiModelProperty(value = "活动订单号")
	private String activityOrderNo;

	@ApiModelProperty(value = "活动名称")
	private String activityName;

	@ApiModelProperty(value = "报名时间")
	private Date signupTime;

	@ApiModelProperty(value = "结束时间")
	private Date endTime;

	@ApiModelProperty(value = "活动状态")
	private Boolean status;

	@ApiModelProperty(value = "累计充值金额")
	private BigDecimal totalRechargeAmount;

	@ApiModelProperty(value = "可享赠金")
	private BigDecimal remainingRewardAmount;

	@ApiModelProperty(value = "已释放金额")
	private BigDecimal totalClaimedAmount;


}
