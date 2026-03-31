package org.trade.operation.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Date;

/**
 * Created by lwb on 2024/9/12.
 */
@Data
@Schema(description = "用户渠道VO", description = "用户渠道VO")
public class ChannelUserVO {

	@Schema(description = "用户ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long clientId;

	@Schema(description = "账号")
	private String account;

	@Schema(description = "国家")
	private String country;

	@Schema(description = "手机号码区域代码")
	private String phoneAreaCode;

	@Schema(description = "手机号")
	private String phone;

	@Schema(description = "邮箱")
	private String email;

	@Schema(description = "是否KYC认证")
	private Boolean isKycAuth;

	@Schema(description = "注册时间")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date createTime;

	@Schema(description = "首次入金时间")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date firstAtime;

	@Schema(description = "最后登录时间")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date lastLoginTime;

	@Schema(description = "渠道ID")
	private String channelId;

	@Schema(description = "最后登录IP")
	private String lastLoginIp;

	@Schema(description = "最后登录地址")
	private String lastLoginAddress;

}
