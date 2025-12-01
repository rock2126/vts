package org.trade.operation.vo;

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

import java.math.BigDecimal;
import java.util.Date;

/**
 * Created by lwb on 2024/9/6.
 */
@Data
@ApiModel(value = "用户详情", description = "用户详情")
public class UserClientInfoVO {

	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "用户UID")
	private Long clientId;

	@ApiModelProperty(value = "账户名")
	private String account;

	@ApiModelProperty(value = "头像")
	private String avatar;

	@ApiModelProperty(value = "创建时间")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date createTime;

	@ApiModelProperty(value = "最后登录时间")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date lastLoginTime;

	@ApiModelProperty(value = "用户组别")
	private String groupName;

	@ApiModelProperty(value = "分组Code")
	private String code;

	@ApiModelProperty(value = "渠道ID")
	private String channelId;

	@ApiModelProperty(value = "上次使用设备")
	private String lastEquipment;


	@ApiModelProperty(value = "交易量")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal volume;

	@ApiModelProperty(value = "手续费")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal handlingFees;

	@ApiModelProperty(value = "库存费")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal interestFees;
}
