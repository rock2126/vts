package org.trade.operation.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ActiveUsersTableVO {



	@Schema(description = "统计日期")
	private String statisticsDate;

	@Schema(description = "活跃用户人数")
	private Long activeUserCount;

	@Schema(description = "活跃用户人数百分比")
	private BigDecimal activeUserPercentage;

	@Schema(description = "首A用户人数统计")
	private Long firstAUserCount;

	@Schema(description = "回流用户")
	private Long returningUserCount;


	@Schema(description = "正常用户")
	private Long normalUserCount;

	@Schema(description = "流失首A用户")
	private Long lossFirstAUserCount;

	@Schema(description = "流失首A用户总入金")
	private BigDecimal lossFirstAUserDepositAmount;

	@Schema(description = "正常用户总入金")
	private BigDecimal normalUserDepositAmount;

	@Schema(description = "流失回流用户总入金")
	private BigDecimal lossReturningUserDepositAmount;

	@Schema(description = "流失正常用户总入金")
	private BigDecimal lossNormalUserDepositAmount;

	@Schema(description = "回流用户总入金")
	private BigDecimal returningUserDepositAmount;

	@Schema(description = "活跃用户总入金")
	private BigDecimal activeUserDepositAmount;

	@Schema(description = "首A用户总入金")
	private BigDecimal firstAUserDepositAmount;


	@Schema(description = "流失首A用户总出金")
	private BigDecimal lossFirstAUserWithdrawalAmount;

	@Schema(description = "正常用户总出金")
	private BigDecimal normalUserWithdrawalAmount;

	@Schema(description = "流失回流用户总出金")
	private BigDecimal lossReturningUserWithdrawalAmount;

	@Schema(description = "流失正常用户总出金")
	private BigDecimal lossNormalUserWithdrawalAmount;

	@Schema(description = "回流用户总出金")
	private BigDecimal returningUserWithdrawalAmount;

	@Schema(description = "活跃用户总出金")
	private BigDecimal activeUserWithdrawalAmount;

	@Schema(description = "首A用户总出金")
	private BigDecimal firstAUserWithdrawalAmount;


	@Schema(description = "流失首A用户净入金")
	private BigDecimal lossFirstAUserNetDepositAmount;

	@Schema(description = "正常用户净入金")
	private BigDecimal normalUserNetDepositAmount;

	@Schema(description = "流失回流用户净入金")
	private BigDecimal lossReturningUserNetDepositAmount;

	@Schema(description = "流失正常用户净入金")
	private BigDecimal lossNormalUserNetDepositAmount;

	@Schema(description = "回流用户净入金")
	private BigDecimal returningUserNetDepositAmount;

	@Schema(description = "活跃用户净入金")
	private BigDecimal activeUserNetDepositAmount;

	@Schema(description = "首A用户净入金")
	private BigDecimal firstAUserNetDepositAmount;


	@Schema(description = "流失首A用户总手数")
	private BigDecimal lossFirstAUserTotalSize;

	@Schema(description = "正常用户总手数")
	private BigDecimal normalUserTotalSize;

	@Schema(description = "流失回流用户总手数")
	private BigDecimal lossReturningUserTotalSize;

	@Schema(description = "流失正常用户总手数")
	private BigDecimal lossNormalUserTotalSize;

	@Schema(description = "回流用户总手数")
	private BigDecimal returningUserTotalSize;

	@Schema(description = "活跃用户总手数")
	private BigDecimal activeUserTotalSize;


	@Schema(description = "首A用户总手数")
	private BigDecimal firstAUserTotalSize;


	@Schema(description = "流失正常用户数")
	private Long lossNormalUserCount;


	@Schema(description = "流失回流用户")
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
