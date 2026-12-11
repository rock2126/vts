package org.trade.crm.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class ResetGoogleDTO {

	@Schema(description = "用户ID")
	private Long userId;

	@Schema(description = "谷歌验证码（本人解绑时必填）")
	private String googleCode;
}
