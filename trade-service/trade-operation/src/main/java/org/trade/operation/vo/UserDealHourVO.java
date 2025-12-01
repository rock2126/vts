package org.trade.operation.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * Created by lwb on 2024/9/7.
 */
@Data
@ApiModel(value = "客户交易活跃时间统计对象", description = "客户交易活跃时间统计")
public class UserDealHourVO {

	@ApiModelProperty(value = "时间")
	private List<String> hourArr;

	@ApiModelProperty(value = "次数")
	private List<Integer> hourCountArr;

}
