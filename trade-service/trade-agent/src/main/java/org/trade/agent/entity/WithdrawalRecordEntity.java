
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
import org.springblade.core.tenant.mp.TenantEntity;
import org.trade.agent.enums.ReviewMethodEnum;
import org.trade.agent.enums.TransactionTypeEnum;
import org.trade.agent.enums.WithdrawalRecordSatusEnum;

/**
 * 提现记录表 实体类
 *
 * @author BladeX
 * @since 2025-04-09
 */
@Data
@TableName("agent_withdrawal_record")
@Schema(description = "WithdrawalRecord对象", description = "提现记录表")
public class WithdrawalRecordEntity{

	@JsonSerialize(using = ToStringSerializer.class)
	@Schema(description = "主键")
	@TableId(value = "id", type = IdType.ASSIGN_ID)
	private Long id;
	/**
	 * 用户UID
	 */
	@Schema(description = "用户UID")
	private String userUid;
	/**
	 * 代理编号
	 */
	@Schema(description = "代理编号")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long agentId;
	/**
	 * 姓名
	 */
	@Schema(description = "姓名")
	private String userName;
	/**
	 * 转入交易账户
	 */
	@Schema(description = "转入交易账户")
	private Long tradeAccountId;
	/**
	 * 金额
	 */
	@Schema(description = "金额")
	private BigDecimal amount;
	/**
	 * 时间
	 */
	@Schema(description = "时间")
	private Date withdrawalTime;
	/**
	 * 剩余钱包余额
	 */
	@Schema(description = "剩余钱包余额")
	private BigDecimal remainingBalance;
	/**
	 * 审核方式（1人工审核，2自动审核）
	 */
	@Schema(description = "审核方式（人工审核，自动审核）")
	private ReviewMethodEnum reviewMethod;

	@Schema(description = "订单状态(待处理,成功，拒绝)")
	private WithdrawalRecordSatusEnum status;

	@Schema(description = "类型IN转入，OUT提现")
	private TransactionTypeEnum transactionType ;

	@Schema(description = "是否已删除")
	private Integer isDeleted;
	/**
	 * 备注
	 */
	@Schema(description = "备注")
	private String remark;

	@Schema(description = "创建时间")
	private Date createTime;

}
