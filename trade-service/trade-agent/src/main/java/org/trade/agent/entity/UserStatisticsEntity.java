
package org.trade.agent.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import java.math.BigDecimal;
import java.util.Date;
import lombok.EqualsAndHashCode;
import org.springblade.core.tenant.mp.TenantEntity;

/**
 * 用户交易统计表 实体类
 *
 * @author BladeX
 * @since 2025-04-09
 */
@Data
@TableName("agent_user_statistics")
@ApiModel(value = "UserStatistics对象", description = "用户交易统计表")
public class UserStatisticsEntity{
	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "主键")
	@TableId(value = "id", type = IdType.ASSIGN_ID)
	private Long id;
	/**
	 * 代理商用户ID
	 */
	@ApiModelProperty(value = "代理商用户ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long agentId;
	/**
	 * 交易手数
	 */
	@ApiModelProperty(value = "交易手数")
	private Integer tradeVolume;
	/**
	 * 总入金
	 */
	@ApiModelProperty(value = "总入金")
	private BigDecimal totalDeposit;
	/**
	 * 总出金
	 */
	@ApiModelProperty(value = "总出金")
	private BigDecimal totalWithdrawal;
	/**
	 * 净入金
	 */
	@ApiModelProperty(value = "净入金")
	private BigDecimal netDeposit;

}
