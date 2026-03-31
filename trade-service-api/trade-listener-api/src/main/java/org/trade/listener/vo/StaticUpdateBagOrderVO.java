package org.trade.listener.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "更新static持仓单", description = "更新static持仓单 ")
public class StaticUpdateBagOrderVO implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * redis key
	 */
	@Schema(description = "redis key", requiredMode = Schema.RequiredMode.REQUIRED)
	private String redisKey;
	/**
	 * hashMap key
	 */
	@Schema(description = "hashMap key", requiredMode = Schema.RequiredMode.REQUIRED)
	private String hashKey;
	/**
	 * bagOrder JSON字符串
	 */
	@Schema(description = "bagOrder JSON字符串", requiredMode = Schema.RequiredMode.REQUIRED)
	private String bagOrder;

}
