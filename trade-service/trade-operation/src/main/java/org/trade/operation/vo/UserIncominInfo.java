package org.trade.operation.vo;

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
@Schema(description = "用户入金明细对象", description = "用户入金明细统计")
public class UserIncominInfo {

	@JsonSerialize(using = ToStringSerializer.class)
	@Schema(description = "订单ID")
	private Long id;

	@Schema(description = "订单金额")
	private BigDecimal money;

	@Schema(description = "订单时间")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date createTime;

	@Schema(description = "用户ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long clientId;

	@Schema(description = "用户分组名称")
	private String groupName;

	@Schema(description = "用户分组编码")
	private String code;

	@Schema(description = "渠道ID")
	private String channelId;

	@Schema(description = "账户ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long accountGroupId;

	@Schema(description = "姓(姓氏)")
	private String lastName;

	@Schema(description = "名(名字)")
	private String firstName;

	@Schema(description = "账号")
	private String account;

	@Schema(description = "邮箱")
	private String email;

	@Schema(description = "用户注册时间")
	private String regTime;

	@Schema(description = "首充金额")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal firstAMoney;

	@Schema(description = "首入时间")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date firstAtime;

	@Schema(description = "电话")
	private String phone;

	@Schema(description = "成功订单")
	private String successId;

	@Schema(description = "生成订单")
	private String createId;

	@Schema(description = "入金方式")
	private String incomingType;

	@Schema(description = "支付渠道")
	private String payCode;
}
