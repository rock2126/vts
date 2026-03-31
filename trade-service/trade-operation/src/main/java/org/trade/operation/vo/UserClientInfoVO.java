package org.trade.operation.vo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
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
 * Created by lwb on 2024/9/6.
 */
@Data
@Schema(description = "用户详情", description = "用户详情")
public class UserClientInfoVO {

	@JsonSerialize(using = ToStringSerializer.class)
	@Schema(description = "用户UID")
	private Long clientId;

	@Schema(description = "账户名")
	private String account;

	@Schema(description = "头像")
	private String avatar;

	@Schema(description = "创建时间")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date createTime;

	@Schema(description = "最后登录时间")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date lastLoginTime;

	@Schema(description = "用户组别")
	private String groupName;

	@Schema(description = "分组Code")
	private String code;

	@Schema(description = "渠道ID")
	private String channelId;

	@Schema(description = "上次使用设备")
	private String lastEquipment;


	@Schema(description = "交易量")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal volume;

	@Schema(description = "手续费")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal handlingFees;

	@Schema(description = "库存费")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal interestFees;
}
