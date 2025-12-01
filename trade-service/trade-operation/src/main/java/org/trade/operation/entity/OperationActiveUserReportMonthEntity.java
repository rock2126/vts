package org.trade.operation.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springblade.common.serialize.BigDecimalSerialize;

import java.math.BigDecimal;
import java.util.Date;


@Data
@TableName("operation_active_user_report_month")
@ApiModel(value = "活跃用户报表", description = "活跃用户报表")
public class OperationActiveUserReportMonthEntity {

	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "id")
	private Long id;


	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "channelId")
	private Long channelId;

	@ApiModelProperty(value = "统计日期")
	private String statisticsDate;

	@ApiModelProperty(value = "活跃用户人数")
	private Long activeUserCount;

	@ApiModelProperty(value = "活跃用户人数百分比")
	private BigDecimal activeUserPercentage;

	@ApiModelProperty(value = "首A用户人数统计")
	private Long firstAUserCount;

	@ApiModelProperty(value = "回流用户")
	private Long returningUserCount;

	@ApiModelProperty(value = "正常用户")
	private Long normalUser;

	@ApiModelProperty(value = "流失首A用户")
	private Long lossFirstAUserCount;

	@ApiModelProperty(value = "流失回流用户")
	private Long lossReturningUserCount;

	@ApiModelProperty(value = "流失正常用户数")
	private Long lossNormalUserCount;


	@ApiModelProperty(value = "流失首A用户总入金")
	private BigDecimal lossFirstAUserDepositAmount;

	@ApiModelProperty(value = "正常用户总入金")
	private BigDecimal normalUserDepositAmount;

	@ApiModelProperty(value = "流失回流用户总入金")
	private BigDecimal lossReturningUserDepositAmount;

	@ApiModelProperty(value = "流失正常用户总入金")
	private BigDecimal lossNormalUserDepositAmount;

	@ApiModelProperty(value = "回流用户总入金")
	private BigDecimal returningUserDepositAmount;

	@ApiModelProperty(value = "活跃用户总入金")
	private BigDecimal activeUserDepositAmount;


	@ApiModelProperty(value = "流失首A用户总出金")
	private BigDecimal lossFirstAUserWithdrawalAmount;

	@ApiModelProperty(value = "正常用户总出金")
	private BigDecimal normalUserWithdrawalAmount;

	@ApiModelProperty(value = "流失回流用户总出金")
	private BigDecimal lossReturningUserWithdrawalAmount;

	@ApiModelProperty(value = "流失正常用户总出金")
	private BigDecimal lossNormalUserWithdrawalAmount;

	@ApiModelProperty(value = "回流用户总出金")
	private BigDecimal returningUserWithdrawalAmount;

	@ApiModelProperty(value = "活跃用户总出金")
	private BigDecimal activeUserWithdrawalAmount;


	@ApiModelProperty(value = "流失首A用户净入金")
	private BigDecimal lossFirstAUserNetDepositAmount;

	@ApiModelProperty(value = "正常用户净入金")
	private BigDecimal normalUserNetDepositAmount;

	@ApiModelProperty(value = "流失回流用户净入金")
	private BigDecimal lossReturningUserNetDepositAmount;

	@ApiModelProperty(value = "流失正常用户净入金")
	private BigDecimal lossNormalUserNetDepositAmount;

	@ApiModelProperty(value = "回流用户净入金")
	private BigDecimal returningUserNetDepositAmount;

	@ApiModelProperty(value = "活跃用户净入金")
	private BigDecimal activeUserNetDepositAmount;


	@ApiModelProperty(value = "流失首A用户总手数")
	private BigDecimal lossFirstAUserTotalSize;

	@ApiModelProperty(value = "正常用户总手数")
	private BigDecimal normalUserTotalSize;

	@ApiModelProperty(value = "流失回流用户总手数")
	private BigDecimal lossReturningUserTotalSize;

	@ApiModelProperty(value = "流失正常用户总手数")
	private BigDecimal lossNormalUserTotalSize;

	@ApiModelProperty(value = "回流用户总手数")
	private BigDecimal returningUserTotalSize;

	@ApiModelProperty(value = "活跃用户总手数")
	private BigDecimal activeUserTotalSize;

	@ApiModelProperty(value = "首A用户总入金")
	private BigDecimal firstAUserDepositAmount;

	@ApiModelProperty(value = "首A用户总出金")
	private BigDecimal firstAUserWithdrawalAmount;

	@ApiModelProperty(value = "首A用户净入金")
	private BigDecimal firstAUserNetDepositAmount;


	@ApiModelProperty(value = "首A用户总手数")
	private BigDecimal firstAUserTotalSize;




}
