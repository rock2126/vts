package org.trade.operation.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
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
@ApiModel(value = "statUser对象", description = "统计平台报表数据")
public class StatUserEntity implements Serializable {

	private static final long serialVersionUID = 1L;

	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "主键")
	@TableId(value = "id", type = IdType.ASSIGN_ID)
	private Long id;

	@ApiModelProperty(value = "显示时间")
	private String showDateStr;

	@ApiModelProperty(value = "开始时间")
	private Date statDate;

	@ApiModelProperty(value = "结束时间")
	private Date endDate;

	@ApiModelProperty(value = "新增用户数")
	private Integer newUser;

	@ApiModelProperty(value = "新增实名认证客户数")
	private Integer newKycUser;

	@ApiModelProperty(value = "新增首次入金用户数")
	private Integer newAUser;

	@ApiModelProperty(value = "新增二次入金用户数")
	private Integer secondAUser;

	@ApiModelProperty(value = "入金用户数")
	private Integer aUserCount;

	@ApiModelProperty(value = "登录用户活跃")
	private Integer activeUser;

	@ApiModelProperty(value = "交易活跃用户数")
	private Integer operationUser;

	@ApiModelProperty(value = "交易额")
	private BigDecimal operationAmount;

	@ApiModelProperty(value = "交易量")
	private BigDecimal tradingVolume;

	@ApiModelProperty(value = "总入金")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal totalAmount;

	@ApiModelProperty(value = "总出金")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal totalWithdraw;

	@ApiModelProperty(value = "总出金")
	@JsonSerialize(using = BigDecimalSerialize.class)
	@Transient
	private BigDecimal totalWithdrawBack;

	@ApiModelProperty(value = "净值")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal netValue;

	@ApiModelProperty(value = "每天用户总余额汇总")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal money;

	@ApiModelProperty(value = "保证金")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal orderMargin;

	@ApiModelProperty(value = "占用保证金")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal occupyOrderMargin;

	@ApiModelProperty(value = "隔夜利息")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal interestFees;

	@ApiModelProperty(value = "手续费")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal handlingFees;

	@ApiModelProperty(value = "盈亏")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal profit;

	@ApiModelProperty(value = "浮动盈亏")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal platformProfit;

	@ApiModelProperty(value = "回流用户")
	private Integer backflowUser;

	@ApiModelProperty(value = "类型")
	private Integer type;
	/**
	 * 创建时间
	 */
	@ApiModelProperty(value = "创建时间")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date createTime;

}
