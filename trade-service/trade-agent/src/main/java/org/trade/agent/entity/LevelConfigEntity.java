
package org.trade.agent.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.util.Date;
import lombok.EqualsAndHashCode;
import org.springblade.core.mp.base.BaseEntity;
import org.springblade.core.tenant.mp.TenantEntity;
import org.trade.agent.enums.EvaluationPeriodEnum;
import org.trade.agent.enums.LevelTypeEnum;

/**
 * 代理商等级配置表 实体类
 *
 * @author BladeX
 * @since 2025-04-09
 */
@Data
@TableName("agent_level_config")
@Schema(description = "LevelConfig对象", description = "代理商等级配置表")
public class LevelConfigEntity{

	@JsonSerialize(using = ToStringSerializer.class)
	@Schema(description = "主键")
	@TableId(value = "id", type = IdType.ASSIGN_ID)
	private Long id;
	/**
	 * 等级名称
	 */
	@Schema(description = "等级名称")
	private String levelName;

	@Schema(description = "交易手数值")
	private BigDecimal tradeVolume;


	@Schema(description = "交易人数")
	private Integer userCount;

	@Schema(description = "净入金值")
	private BigDecimal netDeposit;


	@Schema(description = "净值")
	private BigDecimal netValue;

	@Schema(description = "序号")
	private Integer levelIndex;



	/**
	 * 等级评估周期（0-每月；1-每半年；2-每季度；3-累计）
	 */
	@Schema(description = "等级评估周期（MONTHLY-每月；SEMIANNUALLY-每半年；QUARTERLY-每季度；CUMULATIVE-累计）")
	private EvaluationPeriodEnum evaluationPeriod;

}
