
package org.trade.activity.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;


@Data
@TableName("activity_first_deposit_config")
@ApiModel(value = "first_deposit_config对象", description = "活动配置表")
public class FirstDepositConfigEntity {

	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "主键")
	@TableId(value = "id", type = IdType.ASSIGN_ID)
	private Long id;

	@ApiModelProperty("创建时间")
	private Date createTime;

	@ApiModelProperty("更新时间")
	private Date updateTime;

	@ApiModelProperty(value = "活动开关")
	private Boolean activitySwitch;

	@ApiModelProperty(value = "活动名称")
	private String activityName;

	@ApiModelProperty(value = "活动时长(天)")
	private Integer activityDuration;

	@ApiModelProperty(value = "充值最低触发金额")
	private BigDecimal minRechargeAmount;

	@ApiModelProperty(value = "赠送奖励额度百分比")
	private BigDecimal rewardPercentage;

	@ApiModelProperty(value = "包含品种类别及每手赠送金额的JSON数据")
	private String varietyRewards;


}
