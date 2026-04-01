package org.trade.social.vo.detail;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springblade.common.serialize.BigDecimalSerialize;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class FollowerDetailVO {

	/**
	 * 主键
	 */
	@JsonSerialize(using = ToStringSerializer.class)
	@Schema(description = "跟单人Id")
	private Long followerId;

	/**
	 * 客户端id
	 */
	@Schema(description = "客户端id")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long clientId;
	/**
	 * 带单人Id
	 */
	@Schema(description = "带单人Id")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long leadId;
	/**
	 * 跟单人账户Id
	 */
	@Schema(description = "跟单人账户Id")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long tradeAccountId;
	/**
	 * 交易分组Id
	 */
	@Schema(description = "交易分组Id")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long accountGroupId;
	@Schema(description = "账户金额")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal accountAmount;
	/**
	 * 开始跟单时间
	 */
	@Schema(description = "开始跟单时间")
	private LocalDateTime startTime;
	/**
	 * 保证金额
	 */
	@Schema(description = "保证金额")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal guaranteedAmount;
	/**
	 * 保证金比例
	 */
	@Schema(description = "保证金比例")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal guaranteedAmountRatio;

	/**
	 * 止盈比例
	 */
	@Schema(description = "止盈比例")
	private BigDecimal profitRatio;
	/**
	 * 止损比例
	 */
	@Schema(description = " 止损比例")
	private BigDecimal stopLossRatio;
	/**
	 * 类型：10 表示固定金额，20 表示固定比例
	 */
	@Schema(description = "类型：10 表示固定金额，20 表示固定比例")
	private String type;
	/**
	 * 结束跟单时间
	 */
	@Schema(description = "结束跟单时间")
	private LocalDateTime endTime;

	/**
	 * 状态：10=进行中  20=已结束
	 */
	@Schema(description = "状态：10=进行中  20=已结束")
	private String status;

	/**
	 * 创建时间
	 */
	@Schema(description = "创建时间")
	private LocalDateTime createTime;
	/**
	 * 更新时间
	 */
	@Schema(description = "更新时间")
	private LocalDateTime updateTime;
}
