package org.trade.market.signal.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * Standardized trading signals list response.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "交易信号列表响应")
public class TradingSignalListResponseVO implements Serializable {

	private static final long serialVersionUID = 1L;

	@Schema(description = "当前生效的数据源适配器代码")
	private String provider;

	@Schema(description = "是否降级为本地演示数据")
	private Boolean fallback;

	@Schema(description = "当前资产分类")
	private String category;

	@Schema(description = "服务端当前时间戳（毫秒）")
	private Long serverTime;

	@Schema(description = "交易信号列表")
	private List<TradingSignalVO> items;
}
