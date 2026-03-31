package org.trade.crm.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class GoogleSecretVo {

	@Schema(description = "二维码")
	private String qrCode;

	@Schema(description = "谷歌秘钥")
	private String secret;

	@Schema(description = "谷歌绑定状态：0-未绑定；1-已绑定")
	private Integer googleStatus;
}


