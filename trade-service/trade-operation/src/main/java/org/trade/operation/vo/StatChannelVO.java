package org.trade.operation.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springblade.common.serialize.BigDecimalSerialize;

import java.math.BigDecimal;

/**
 * Created by lwb on 2024/8/25.
 */
@Data
@ApiModel(value = "渠道报表", description = "渠道报表")
public class StatChannelVO {

	@ApiModelProperty(value = "日期")
	private String dateStr;

	@ApiModelProperty(value = "渠道id")
	private String channelId;

	@ApiModelProperty(value = "渠道NAME")
	private String channelName;

	@ApiModelProperty(value = "活动")
	private String active;

	@ApiModelProperty(value = "组")
	private String group;

	@ApiModelProperty(value = "注册人数")
	private Integer regUserCount;


	@ApiModelProperty(value = "实名人数")
	private Integer kycAuthCount;


	@ApiModelProperty(value = "首次入金总额")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal totalFirstAMoney;

	@ApiModelProperty(value = "客单价")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal customerPrice;


	@ApiModelProperty(value = "首金人数")
	private Integer firstDepositUserCount;


	public BigDecimal GustomerPrice(){
		if(regUserCount == 0 || totalFirstAMoney.compareTo(BigDecimal.ZERO) == 0){
			return new BigDecimal(0);
		}
		return this.totalFirstAMoney.divide(new BigDecimal(regUserCount));
	}
}
