package org.trade.social.vo.save;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;

@Data
public class LeadSaveVO implements Serializable {

	/**
	 * 客户Id
	 */
	@Schema(description = "客户Id")
	@NotNull(message = "客户Id不能为空")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long clientId;
	/**
	 * 交易分组Id
	 */
	@Schema(description = "交易账户分组Id")
	@JsonSerialize(using = ToStringSerializer.class)
	@NotNull(message = "交易账户分组Id不能为空")
	private Long accountGroupId;
	/**
	 * 交易账户Id
	 */
	@NotNull(message = "交易账户Id不能为空")
	@Schema(description = "交易账户Id")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long tradeAccountId;

	@Schema(description = "项目名称")
	@NotBlank(message = "项目名称不能为空")
	private String projectName;

	@NotBlank(message = "描述不能为空")
	@Schema(description = "描述")
	private String desc;

	@Schema(description = "合约证明")
	private String contractProof;

	@NotBlank(message = "头像不能为空")
	@Schema(description = "头像")
	private String imageUrl;
}
