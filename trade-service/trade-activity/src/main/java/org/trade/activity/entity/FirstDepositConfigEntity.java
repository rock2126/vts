
package org.trade.activity.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;


@Data
@TableName("activity_first_deposit_config")
@Schema(description = "first_deposit_config对象")
public class FirstDepositConfigEntity {

	@JsonSerialize(using = ToStringSerializer.class)
	@Schema(description = "主键")
	@TableId(value = "id", type = IdType.ASSIGN_ID)
	private Long id;

	@Schema(description = "创建时间")
	private Date createTime;

	@Schema(description = "更新时间")
	private Date updateTime;

	@Schema(description = "活动开关")
	private Boolean activitySwitch;

	@Schema(description = "活动名称")
	private String activityName;

	@Schema(description = "活动时长(天)")
	private Integer activityDuration;

	@Schema(description = "充值最低触发金额")
	private BigDecimal minRechargeAmount;

	@Schema(description = "赠送奖励额度百分比")
	private BigDecimal rewardPercentage;

	@Schema(description = "包含品种类别及每手赠送金额的JSON数据")
	private String varietyRewards;


}
