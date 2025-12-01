package org.trade.operation.vo;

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
 * Created by lwb on 2024/9/7.
 */
@Data
@ApiModel(value = "用户入金明细对象", description = "用户入金明细统计")
public class UserIncominInfo {

	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "订单ID")
	private Long id;

	@ApiModelProperty(value = "订单金额")
	private BigDecimal money;

	@ApiModelProperty(value = "订单时间")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date createTime;

	@ApiModelProperty(value = "用户ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long clientId;

	@ApiModelProperty(value = "用户分组名称")
	private String groupName;

	@ApiModelProperty(value = "用户分组编码")
	private String code;

	@ApiModelProperty(value = "渠道ID")
	private String channelId;

	@ApiModelProperty(value = "账户ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long accountGroupId;

	@ApiModelProperty(value = "姓(姓氏)")
	private String lastName;

	@ApiModelProperty(value = "名(名字)")
	private String firstName;

	@ApiModelProperty(value = "账号")
	private String account;

	@ApiModelProperty(value = "邮箱")
	private String email;

	@ApiModelProperty(value = "用户注册时间")
	private String regTime;

	@ApiModelProperty(value = "首充金额")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal firstAMoney;

	@ApiModelProperty(value = "首入时间")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date firstAtime;

	@ApiModelProperty(value = "电话")
	private String phone;

	@ApiModelProperty(value = "成功订单")
	private String successId;

	@ApiModelProperty(value = "生成订单")
	private String createId;

	@ApiModelProperty(value = "入金方式")
	private String incomingType;

	@ApiModelProperty(value = "支付渠道")
	private String payCode;
}
