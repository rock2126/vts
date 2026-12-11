package org.trade.social.vo.detail;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.Data;
import org.trade.core.enums.OrderMode;
import org.springblade.common.serialize.BigDecimalSerialize;

import java.math.BigDecimal;

@Data
public class TradeAccountVO {

	/**
	 * 交易账户名称
	 */
	private String name;
	/**
	 * 账户余额
	 */
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal money;
	/**
	 * 保证金
	 */
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal margin;
	/**
	 * 货币单位
	 */
	private String currencyUnit;
	/**
	 * 组名称
	 */
	private String groupName;
	/**
	 * 组别
	 */
	private String groupCode;
	/**
	 * 订单模式
	 *
	 * @see OrderMode
	 */
	private String orderMode;

	/**
	 * 是否模拟账户
	 */
	private Boolean isSimulate;
}
