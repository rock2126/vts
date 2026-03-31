package org.springblade.plugin.license.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springblade.plugin.license.entity.PlatformLicense;

import java.math.BigDecimal;

/**
 * License管理-基础License表视图实体类
 *
 * @author zhaoxz
 * @since 2022-07-03
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class PlatformLicenseVO extends PlatformLicense {
	private static final long serialVersionUID = 1L;

	/**
	 * 交易次数
	 */
	@Schema(description = "交易次数")
	private Integer tradeCount = 0;

	/**
	 * 交易额
	 */
	@Schema(description = "交易额")
	private BigDecimal tradeAmount = BigDecimal.ZERO;

}
