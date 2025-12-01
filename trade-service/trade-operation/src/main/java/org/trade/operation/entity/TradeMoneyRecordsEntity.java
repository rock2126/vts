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
import org.springblade.common.serialize.BigDecimalSerialize;
import org.trade.operation.enums.RecordsType;

import java.math.BigDecimal;
import java.util.Date;

@Data
@TableName("trade_money_records")
@ApiModel(value = "资金变更记录", description = "资金变更记录")
public class TradeMoneyRecordsEntity {

	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "主键")
	@TableId(value = "id", type = IdType.ASSIGN_ID)
	private Long id;

	@ApiModelProperty(value = "账户ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long accountId;

	@ApiModelProperty(value = "账号ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long clientId;

	@ApiModelProperty(value = "用户组名称")
	private String groupName;

	@ApiModelProperty(value = "账户名")
	private String name;

	@ApiModelProperty(value = "用户分组ID")
	private String accountGroupId;

	@ApiModelProperty(value = "类型")
	private RecordsType type;

	@ApiModelProperty(value = "金额")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal money;

	@ApiModelProperty(value = "新余额")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal newBalance;

	@ApiModelProperty(value = "旧余额")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal oldBalance;

	@ApiModelProperty(value = "备注")
	private String remark;

	@ApiModelProperty(value = "操作人")
	private String operationUser;

	@ApiModelProperty(value = "创建时间")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date createTime;

}
