package org.trade.social.vo.detail;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springblade.common.serialize.BigDecimalSerialize;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class ProfitSharingDetailVO {
	@Schema(description = "跟单人UUID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long followerId;
	@Schema(description = "交易账户Id")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long tradeAccountId;

	/**
	 * 订单方向
	 */
	@Schema(description = "订单方向")
	private String buySell;

	/**
	 * 订单模式
	 */
	@Schema(description = "订单模式")
	private String mode;


	@Schema(description = "交易品种")
	private String symbol;
	/**
	 * 订单数量
	 */
	@Schema(description = "订单数量")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal orderVolume;
	/**
	 * 杠杆倍数
	 */
	@Schema(description = "杠杆倍数")
	private Integer leverageMultiple;
	/**
	 * 别名
	 */
	@Schema(description = "别名")
	private String alias;
	/**
	 * 品种组ID
	 */
	@JsonSerialize(using = ToStringSerializer.class)
	@Schema(description = "品种组ID")
	private Long symbolGroupId;
	/**
	 * 品种配置ID
	 */
	@JsonSerialize(using = ToStringSerializer.class)
	@Schema(description = "品种组配置ID")
	private Long symbolConfId;
	/**
	 * 数据源code
	 */
	@Schema(description = "数据源code")
	private String dataSourceCode;
	/**
	 * 数据源Symbol
	 */
	@Schema(description = "数据源Symbol")
	private String dataSourceSymbol;
	/**
	 * 品种小数位
	 */
	@Schema(description = "品种小数位")
	private Integer symbolDecimal;
	/**
	 * 分类
	 */
	@Schema(description = "分类")
	private String classify;
	/**
	 * 图标
	 */
	@Schema(description = "图标")
	private String imgUrl;


	@Schema(description = "分润时间")
	private LocalDateTime profitSharingTime;

	@Schema(description = "分润金额")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal profitSharingAmount;

	@Schema(description = "交易账户名称")
	private String tradeAccountName;

}
