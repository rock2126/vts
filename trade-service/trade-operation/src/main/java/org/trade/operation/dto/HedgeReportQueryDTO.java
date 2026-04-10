package org.trade.operation.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * A-Book 对冲报表查询参数
 */
@Data
@Schema(description = "对冲报表查询参数")
public class HedgeReportQueryDTO {

	@Schema(description = "交易品种")
	private String symbol;

	@Schema(description = "LP 名称/数据源编码")
	private String lpName;

	@Schema(description = "对冲状态")
	private String hedgeStatus;

	@Schema(description = "开始时间")
	@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private Date startDate;

	@Schema(description = "结束时间")
	@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private Date endDate;
}
