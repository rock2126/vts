package org.trade.follow.vo.admin;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springblade.common.serialize.BigDecimalSerialize;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class LeadProjectVO {


	@Schema(description = "带单人Id")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long leadId;

	@Schema(description = "项目名称")
	private String projectName;
	@Schema(description = "交易账户")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long tradeAccountId;
	@Schema(description = "账户组")
	private String groupName;
	@Schema(description = "跟单人数")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long followerNumber;
	@Schema(description = "带单人项目状态（带单人开启或未开启）")
	private Integer openFlag;
	@Schema(description = "审核状态：0待审核  1=已审核 2=审核拒绝")
	private Integer auditStatus;
	@Schema(description = "跟单规模")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal assetScale;
	@Schema(description = "项目状态(启用或禁用)")
	private Integer enabledFlag;

	@Schema(description = "分润比例")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal profitSharingRatio;
	@Schema(description = "创建时间")
	private LocalDateTime createTime;
	@Schema(description = "组别")
	private String groupCode;

}
