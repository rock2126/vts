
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
import lombok.EqualsAndHashCode;
import org.springblade.core.tenant.mp.TenantEntity;
import org.trade.agent.enums.LevelTypeEnum;
import org.trade.agent.enums.SettlementAccountEnum;
import org.trade.agent.enums.WithdrawAuditModeEnum;
import org.trade.agent.enums.WithdrawFrequencyEnum;

/**
 * 代理商设置表 实体类
 *
 * @author BladeX
 * @since 2025-04-09
 */
@Data
@TableName("agent_settings")
@ApiModel(value = "Settings对象", description = "代理商设置表")
public class SettingsEntity {


	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "主键")
	@TableId(value = "id", type = IdType.ASSIGN_ID)
	private Long id;
	/**
	 * 代理商等级模式 (0: 单等级, 1: 多等级)
	 */
	@ApiModelProperty(value = "代理商等级模式")
	private LevelTypeEnum levelMode;

	/**
	 * 结算到账账户 (0: MT账户, 1: 平台钱包)
	 */
	@ApiModelProperty(value = "结算到账账户 (MT: MT账户, PLATFORM: 平台钱包)")
	private SettlementAccountEnum settlementAccount;
	/**
	 * 提现频率 (0: 一天一次, 1: 一周一次, 2: 每月一次)
	 */
	@ApiModelProperty(value = "提现频率 (DAYONE: 一天一次, WEEKONE一周一次, MONTHONE 每月一次)")
	private WithdrawFrequencyEnum withdrawFrequency;
	/**
	 * 提现审核模式 (0: 自动审核, 1: 手动审核)
	 */
	@ApiModelProperty(value = "提现审核模式 (AUTOAUDIT: 自动审核, MANUALAUDIT: 手动审核)")
	private WithdrawAuditModeEnum withdrawAuditMode;
	/**
	 * 自动审核最大金额
	 */
	@ApiModelProperty(value = "自动审核最大金额")
	private BigDecimal maxAutoAuditAmount;
	/**
	 * 最低提现金额
	 */
	@ApiModelProperty(value = "最低提现金额")
	private BigDecimal minWithdrawAmount;

}
