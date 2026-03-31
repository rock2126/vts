package org.trade.operation.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springblade.common.serialize.BigDecimalSerialize;

import java.math.BigDecimal;
import java.util.Date;

/**
 * Created by lwb on 2024/9/7.
 */
@Data
@TableName("operation_user_daymoney")
@Schema(description = "每天账户余额记录对象", description = "每天账户余额记录表")
public class OperationUserDaymoneyEntity {

	@Schema(description = "ID")
	private String id;

	@JsonSerialize(using = ToStringSerializer.class)
	@Schema(description = "用户ID")
	private Long tradeAccountId;

	@JsonSerialize(using = ToStringSerializer.class)
	@Schema(description = "账户ID")
	private Long clientId;

	@Schema(description = "余额")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal money;

	@Schema(description = "日期字符串")
	private String dayStr;

	@Schema(description = "创建时间")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date createTime;

}
