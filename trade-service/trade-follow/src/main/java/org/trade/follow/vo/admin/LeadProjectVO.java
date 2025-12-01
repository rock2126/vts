package org.trade.follow.vo.admin;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springblade.common.serialize.BigDecimalSerialize;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class LeadProjectVO {


	@ApiModelProperty(value = "带单人Id")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long leadId;

	@ApiModelProperty(value = "项目名称")
	private String projectName;
	@ApiModelProperty(value = "交易账户")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long tradeAccountId;
	@ApiModelProperty(value = "账户组")
	private String groupName;
	@ApiModelProperty(value = "跟单人数")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long followerNumber;
	@ApiModelProperty(value = "带单人项目状态（带单人开启或未开启）")
	private Integer openFlag;
	@ApiModelProperty(value = "审核状态：0待审核  1=已审核 2=审核拒绝")
	private Integer auditStatus;
	@ApiModelProperty(value = "跟单规模")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal assetScale;
	@ApiModelProperty(value = "项目状态(启用或禁用)")
	private Integer enabledFlag;

	@ApiModelProperty(value = "分润比例")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal profitSharingRatio;
	@ApiModelProperty(value = "创建时间")
	private LocalDateTime createTime;
	@ApiModelProperty(value = "组别")
	private String groupCode;

}
