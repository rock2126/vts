package org.trade.operation.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * Created by lwb on 2024/9/7.
 */
@Data
@ApiModel(value = "统计合约订单时长VO", description = "统计合约订单时长")
public class AccountCloseMinisVO {

	@ApiModelProperty(value = "时长")
	private List<String> minis;

	@ApiModelProperty(value = "交易次数")
	private List<Integer> minisCount;

}
