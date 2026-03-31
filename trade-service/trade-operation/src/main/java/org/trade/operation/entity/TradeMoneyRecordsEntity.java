package org.trade.operation.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springblade.common.serialize.BigDecimalSerialize;
import org.trade.operation.enums.RecordsType;

import java.math.BigDecimal;
import java.util.Date;

@Data
@TableName("trade_money_records")
@Schema(description = "资金变更记录", description = "资金变更记录")
public class TradeMoneyRecordsEntity {

	@JsonSerialize(using = ToStringSerializer.class)
	@Schema(description = "主键")
	@TableId(value = "id", type = IdType.ASSIGN_ID)
	private Long id;

	@Schema(description = "账户ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long accountId;

	@Schema(description = "账号ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long clientId;

	@Schema(description = "用户组名称")
	private String groupName;

	@Schema(description = "账户名")
	private String name;

	@Schema(description = "用户分组ID")
	private String accountGroupId;

	@Schema(description = "类型")
	private RecordsType type;

	@Schema(description = "金额")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal money;

	@Schema(description = "新余额")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal newBalance;

	@Schema(description = "旧余额")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal oldBalance;

	@Schema(description = "备注")
	private String remark;

	@Schema(description = "操作人")
	private String operationUser;

	@Schema(description = "创建时间")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date createTime;

}
