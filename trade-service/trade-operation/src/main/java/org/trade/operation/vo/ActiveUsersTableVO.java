package org.trade.operation.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ActiveUsersTableVO {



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
	private Long normalUserCount;

	@ApiModelProperty(value = "流失首A用户")
	private Long lossFirstAUserCount;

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

	@ApiModelProperty(value = "首A用户总入金")
	private BigDecimal firstAUserDepositAmount;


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

	@ApiModelProperty(value = "首A用户总出金")
	private BigDecimal firstAUserWithdrawalAmount;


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

	@ApiModelProperty(value = "首A用户净入金")
	private BigDecimal firstAUserNetDepositAmount;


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


	@ApiModelProperty(value = "首A用户总手数")
	private BigDecimal firstAUserTotalSize;


	@ApiModelProperty(value = "流失正常用户数")
	private Long lossNormalUserCount;


	@ApiModelProperty(value = "流失回流用户")
	private Long lossReturningUserCount;

	public ActiveUsersTableVO() {
		this.activeUserCount = 0L; // 初始化为 0
		this.activeUserPercentage = BigDecimal.ZERO; // 初始化为 0
		this.firstAUserCount = 0L;
		this.returningUserCount = 0L;
		this.normalUserCount = 0L;
		this.lossFirstAUserCount = 0L;
		this.lossFirstAUserDepositAmount = BigDecimal.ZERO;
		this.normalUserDepositAmount = BigDecimal.ZERO;
		this.lossReturningUserDepositAmount = BigDecimal.ZERO;
		this.lossNormalUserDepositAmount = BigDecimal.ZERO;
		this.returningUserDepositAmount = BigDecimal.ZERO;
		this.activeUserDepositAmount = BigDecimal.ZERO;
		this.firstAUserDepositAmount = BigDecimal.ZERO;
		this.lossFirstAUserWithdrawalAmount = BigDecimal.ZERO;
		this.normalUserWithdrawalAmount = BigDecimal.ZERO;
		this.lossReturningUserWithdrawalAmount = BigDecimal.ZERO;
		this.lossNormalUserWithdrawalAmount = BigDecimal.ZERO;
		this.returningUserWithdrawalAmount = BigDecimal.ZERO;
		this.activeUserWithdrawalAmount = BigDecimal.ZERO;
		this.firstAUserWithdrawalAmount = BigDecimal.ZERO;
		this.lossFirstAUserNetDepositAmount = BigDecimal.ZERO;
		this.normalUserNetDepositAmount = BigDecimal.ZERO;
		this.lossReturningUserNetDepositAmount = BigDecimal.ZERO;
		this.lossNormalUserNetDepositAmount = BigDecimal.ZERO;
		this.returningUserNetDepositAmount = BigDecimal.ZERO;
		this.activeUserNetDepositAmount = BigDecimal.ZERO;
		this.firstAUserNetDepositAmount = BigDecimal.ZERO;
		this.lossFirstAUserTotalSize = BigDecimal.ZERO;
		this.normalUserTotalSize = BigDecimal.ZERO;
		this.lossReturningUserTotalSize = BigDecimal.ZERO;
		this.lossNormalUserTotalSize = BigDecimal.ZERO;
		this.returningUserTotalSize = BigDecimal.ZERO;
		this.activeUserTotalSize = BigDecimal.ZERO;
		this.firstAUserTotalSize = BigDecimal.ZERO;
		this.lossNormalUserCount = 0L;
		this.lossReturningUserCount = 0L;
	}


}
