package org.trade.market.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 保存K线
 */
@Data
@NoArgsConstructor
@Schema(description = "保存K线")
public class SaveKlineVO implements Serializable {
	private static final long serialVersionUID = 1L;

    public SaveKlineVO(Long timestamp, BigDecimal open, BigDecimal high, BigDecimal low, BigDecimal close) {
        this.timestamp = timestamp;
        this.open = open;
        this.high = high;
        this.low = low;
        this.close = close;
    }

    /** 本地 tick 的时间边界；外部 OHLC 和升级前的纯价格列表可能缺少该信息。 */
    private Long firstTick;
    private Long lastTick;

	/** 时间戳 */
	@Schema(description = "时间戳")
	private Long timestamp;

	/** 本阶段开盘价 */
	@Schema(description = "本阶段开盘价")
	private BigDecimal open;

	/** 本阶段最高价 */
	@Schema(description = "本阶段最高价")
	private BigDecimal high;

	/** 本阶段最低价 */
	@Schema(description = "本阶段最低价")
	private BigDecimal low;

	/** 本阶段收盘价 */
	@Schema(description = "本阶段收盘价")
	private BigDecimal close;
}
