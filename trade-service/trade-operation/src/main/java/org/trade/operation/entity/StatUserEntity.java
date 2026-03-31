package org.trade.operation.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.data.annotation.Transient;
import org.springblade.common.serialize.BigDecimalSerialize;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 统计用户每天数据
 * Created by lwb on 2024/8/8.
 */
@Data
@TableName("operation_stat_user")
@Schema(description = "statUser对象", description = "统计平台报表数据")
public class StatUserEntity implements Serializable {

	private static final long serialVersionUID = 1L;

	@JsonSerialize(using = ToStringSerializer.class)
	@Schema(description = "主键")
	@TableId(value = "id", type = IdType.ASSIGN_ID)
	private Long id;

	@Schema(description = "显示时间")
	private String showDateStr;

	@Schema(description = "开始时间")
	private Date statDate;

	@Schema(description = "结束时间")
	private Date endDate;

	@Schema(description = "新增用户数")
	private Integer newUser;

	@Schema(description = "新增实名认证客户数")
	private Integer newKycUser;

	@Schema(description = "新增首次入金用户数")
	private Integer newAUser;

	@Schema(description = "新增二次入金用户数")
	private Integer secondAUser;

	@Schema(description = "入金用户数")
	private Integer aUserCount;

	@Schema(description = "登录用户活跃")
	private Integer activeUser;

	@Schema(description = "交易活跃用户数")
	private Integer operationUser;

	@Schema(description = "交易额")
	private BigDecimal operationAmount;

	@Schema(description = "交易量")
	private BigDecimal tradingVolume;

	@Schema(description = "总入金")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal totalAmount;

	@Schema(description = "总出金")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal totalWithdraw;

	@Schema(description = "总出金")
	@JsonSerialize(using = BigDecimalSerialize.class)
	@Transient
	private BigDecimal totalWithdrawBack;

	@Schema(description = "净值")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal netValue;

	@Schema(description = "每天用户总余额汇总")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal money;

	@Schema(description = "保证金")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal orderMargin;

	@Schema(description = "占用保证金")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal occupyOrderMargin;

	@Schema(description = "隔夜利息")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal interestFees;

	@Schema(description = "手续费")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal handlingFees;

	@Schema(description = "盈亏")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal profit;

	@Schema(description = "浮动盈亏")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal platformProfit;

	@Schema(description = "回流用户")
	private Integer backflowUser;

	@Schema(description = "类型")
	private Integer type;
	/**
	 * 创建时间
	 */
	@Schema(description = "创建时间")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date createTime;

}
