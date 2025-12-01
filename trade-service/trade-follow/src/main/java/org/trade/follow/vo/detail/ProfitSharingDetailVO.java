package org.trade.follow.vo.detail;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springblade.common.serialize.BigDecimalSerialize;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class ProfitSharingDetailVO {
	@ApiModelProperty(value = "跟单人UUID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long followerId;
	@ApiModelProperty(value = "交易账户Id")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long tradeAccountId;

	/**
	 * 订单方向
	 */
	@ApiModelProperty(value = "订单方向")
	private String buySell;

	/**
	 * 订单模式
	 */
	@ApiModelProperty(value = "订单模式")
	private String mode;


	@ApiModelProperty(value = "交易品种")
	private String symbol;
	/**
	 * 订单数量
	 */
	@ApiModelProperty(value = "订单数量")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal orderVolume;
	/**
	 * 杠杆倍数
	 */
	@ApiModelProperty(value = "杠杆倍数")
	private Integer leverageMultiple;
	/**
	 * 别名
	 */
	@ApiModelProperty(value = "别名")
	private String alias;
	/**
	 * 品种组ID
	 */
	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "品种组ID")
	private Long symbolGroupId;
	/**
	 * 品种配置ID
	 */
	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "品种组配置ID")
	private Long symbolConfId;
	/**
	 * 数据源code
	 */
	@ApiModelProperty(value = "数据源code")
	private String dataSourceCode;
	/**
	 * 数据源Symbol
	 */
	@ApiModelProperty(value = "数据源Symbol")
	private String dataSourceSymbol;
	/**
	 * 品种小数位
	 */
	@ApiModelProperty(value = "品种小数位")
	private Integer symbolDecimal;
	/**
	 * 分类
	 */
	@ApiModelProperty(value = "分类")
	private String classify;
	/**
	 * 图标
	 */
	@ApiModelProperty(value = "图标")
	private String imgUrl;


	@ApiModelProperty(value = "分润时间")
	private LocalDateTime profitSharingTime;

	@ApiModelProperty(value = "分润金额")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal profitSharingAmount;

	@ApiModelProperty(value = "交易账户名称")
	private String tradeAccountName;

}
