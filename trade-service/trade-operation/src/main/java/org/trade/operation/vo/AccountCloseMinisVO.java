package org.trade.operation.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * Created by lwb on 2024/9/7.
 */
@Data
@Schema(description = "统计合约订单时长VO", description = "统计合约订单时长")
public class AccountCloseMinisVO {

	@Schema(description = "时长")
	private List<String> minis;

	@Schema(description = "交易次数")
	private List<Integer> minisCount;

}
