package org.trade.listener.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "更新static持仓单", description = "更新static持仓单 ")
public class StaticUpdateBagOrderVO implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * redis key
	 */
	@ApiModelProperty(value = "redis key", required = true)
	private String redisKey;
	/**
	 * hashMap key
	 */
	@ApiModelProperty(value = "hashMap key", required = true)
	private String hashKey;
	/**
	 * bagOrder JSON字符串
	 */
	@ApiModelProperty(value = "bagOrder JSON字符串", required = true)
	private String bagOrder;

}
