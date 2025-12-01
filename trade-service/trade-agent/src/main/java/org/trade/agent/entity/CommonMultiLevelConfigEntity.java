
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
import org.trade.agent.enums.RebateTypeEnum;
import org.trade.agent.enums.StatisticPeriodEnum;

/**
 * 代理商公共多层级配置表 实体类
 *
 * @author BladeX
 * @since 2025-04-09
 */
@Data
@TableName("agent_common_multi_level_config")
@ApiModel(value = "CommonMultiLevelConfig对象", description = "代理商公共多层级配置表")
public class CommonMultiLevelConfigEntity{


	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "主键")
	@TableId(value = "id", type = IdType.ASSIGN_ID)
	private Long id;
	/**
	 * 账户组
	 */
	@ApiModelProperty(value = "账户组Id")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long accountGroupId;

	@ApiModelProperty(value = "账户组名称")
	private String accountGroupName;
	/**
	 * 交易品种
	 */
	@ApiModelProperty(value = "交易品种")
	private String symbol;

	@ApiModelProperty(value = "排序索引")
	private Integer sortIndex;

	/**
	 * 类型（0-固定金额；1-净入金百分比；2-手续费百分比；3-盈亏百分比）
	 */
	@ApiModelProperty(value = "类型（FIXED_AMOUNT-固定金额；NET_DEPOSIT_PERCENTAGE-净入金百分比；FEE_PERCENTAGE-手续费百分比；PROFIT_LOSS_PERCENTAGE-盈亏百分比）")
	private RebateTypeEnum rebateType;
	/**
	 * 统计周期（0-天；1-周；2-月；3-季度）
	 */
	@ApiModelProperty(value = "统计周期（DAY-天；WEEK-周；MONTH-月；QUARTER-季度）")
	private StatisticPeriodEnum statisticPeriod;
	/**
	 * 值
	 */
	@ApiModelProperty(value = "值")
	private BigDecimal rebateValue;
	/**
	 * 备注
	 */
	@ApiModelProperty(value = "备注")
	private String remark;

}
