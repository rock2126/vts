package org.trade.operation.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * Created by lwb on 2024/9/11.
 */
@Data
@Schema(description = "crm首页运营数据图表", description = "crm首页运营数据图表")
public class StatCrmMoneyLineVO {

	@Schema(description = "日期时间")
	private String showDateStr;

	@Schema(description = "注册人数")
	private Integer regUserCount;

	@Schema(description = "入金人数")
	private Integer depositUserCount;

	@Schema(description = "登录活跃")
	private Integer loginUserCount;

	@Schema(description = "交易活跃")
	private Integer activeUserCount;

}
