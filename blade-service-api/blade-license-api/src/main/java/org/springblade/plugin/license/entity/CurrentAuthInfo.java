package org.springblade.plugin.license.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.FastjsonTypeHandler;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springblade.core.tenant.mp.TenantEntity;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;

/**
 * 平台授权管理-系统当前授权表 实体类
 *
 * @author zhaoxz
 * @since 2022-07-03
 */
@Data
@TableName(value = "license_current_auth", autoResultMap = true)
@EqualsAndHashCode(callSuper = true)
public class CurrentAuthInfo extends TenantEntity {

	@ApiModelProperty("License ID")
	private String licenseId;

	@ApiModelProperty("密钥类型")
	private Integer secretType;

	@ApiModelProperty("公钥信息")
	private String publicKey;

	@ApiModelProperty("授权信息")
	private String encryptLic;

	@ApiModelProperty("可用状态")
	private Integer available;

	@ApiModelProperty("上次导出ID")
	private Long lastExportId;

	@ApiModelProperty("上次导出时间")
	private LocalDateTime lastExportTime;

	@ApiModelProperty("交易次数")
	private Integer tradeCount;

	@ApiModelProperty("交易额")
	private BigDecimal tradeAmount;

}
