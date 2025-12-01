package org.trade.operation.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * Created by lwb on 2024/9/11.
 */
@Data
@ApiModel(value = "crm首页运营数据图表", description = "crm首页运营数据图表")
public class StatCrmMoneyLineVO {

	@ApiModelProperty(value = "日期时间")
	private String showDateStr;

	@ApiModelProperty(value = "注册人数")
	private Integer regUserCount;

	@ApiModelProperty(value = "入金人数")
	private Integer depositUserCount;

	@ApiModelProperty(value = "登录活跃")
	private Integer loginUserCount;

	@ApiModelProperty(value = "交易活跃")
	private Integer activeUserCount;

}
