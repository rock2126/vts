package org.trade.follow.vo.save;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Data
public class LeadSaveVO implements Serializable {

	/**
	 * 客户Id
	 */
	@ApiModelProperty(value = "客户Id")
	@NotNull(message = "客户Id不能为空")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long clientId;
	/**
	 * 交易分组Id
	 */
	@ApiModelProperty(value = "交易账户分组Id")
	@JsonSerialize(using = ToStringSerializer.class)
	@NotNull(message = "交易账户分组Id不能为空")
	private Long accountGroupId;
	/**
	 * 交易账户Id
	 */
	@NotNull(message = "交易账户Id不能为空")
	@ApiModelProperty(value = "交易账户Id")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long tradeAccountId;

	@ApiModelProperty(value = "项目名称")
	@NotBlank(message = "项目名称不能为空")
	private String projectName;

	@NotBlank(message = "描述不能为空")
	@ApiModelProperty(value = "描述")
	private String desc;

	@ApiModelProperty(value = "合约证明")
	private String contractProof;

	@NotBlank(message = "头像不能为空")
	@ApiModelProperty(value = "头像")
	private String imageUrl;
}
