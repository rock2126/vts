package org.trade.operation.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * Created by lwb on 2024/9/7.
 */
@Data
@Schema(description = "客户交易活跃时间统计对象", description = "客户交易活跃时间统计")
public class UserDealHourVO {

	@Schema(description = "时间")
	private List<String> hourArr;

	@Schema(description = "次数")
	private List<Integer> hourCountArr;

}
