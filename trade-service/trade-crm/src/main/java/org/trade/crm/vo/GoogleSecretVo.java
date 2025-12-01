package org.trade.crm.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class GoogleSecretVo {

	@ApiModelProperty(value = "二维码")
	private String qrCode;

	@ApiModelProperty(value = "谷歌秘钥")
	private String secret;

	@ApiModelProperty(value = "谷歌绑定状态：0-未绑定；1-已绑定")
	private Integer googleStatus;
}


