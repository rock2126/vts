package org.trade.operation.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springblade.common.serialize.BigDecimalSerialize;

import java.math.BigDecimal;

/**
 * Created by lwb on 2024/8/25.
 */
@Data
@Schema(description = "渠道报表", description = "渠道报表")
public class StatChannelVO {

	@Schema(description = "日期")
	private String dateStr;

	@Schema(description = "渠道id")
	private String channelId;

	@Schema(description = "渠道NAME")
	private String channelName;

	@Schema(description = "活动")
	private String active;

	@Schema(description = "组")
	private String group;

	@Schema(description = "注册人数")
	private Integer regUserCount;


	@Schema(description = "实名人数")
	private Integer kycAuthCount;


	@Schema(description = "首次入金总额")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal totalFirstAMoney;

	@Schema(description = "客单价")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal customerPrice;


	@Schema(description = "首金人数")
	private Integer firstDepositUserCount;


	public BigDecimal GustomerPrice(){
		if(regUserCount == 0 || totalFirstAMoney.compareTo(BigDecimal.ZERO) == 0){
			return new BigDecimal(0);
		}
		return this.totalFirstAMoney.divide(new BigDecimal(regUserCount));
	}
}
