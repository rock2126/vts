package org.springblade.plugin.license.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Date;

import com.baomidou.mybatisplus.extension.handlers.FastjsonTypeHandler;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import org.springblade.core.mp.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springblade.core.tenant.mp.TenantEntity;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * 平台授权管理-租户授权表实体类
 *
 * @author zhaoxz
 * @since 2022-07-03
 */
@Data
@TableName(value = "license_tenant", autoResultMap = true)
@EqualsAndHashCode(callSuper = true)
public class TenantLicense extends TenantEntity {

	private static final long serialVersionUID = 1L;

	@ApiModelProperty("授权租户ID")
	private String limitTenantId;

	/**
	 * license类型
	 */
	@ApiModelProperty("license类型")
	private String licenseType;

	/**
	 * 有效期
	 */
	@DateTimeFormat(
			pattern = "yyyy-MM-dd HH:mm:ss"
	)
	@JsonFormat(
			pattern = "yyyy-MM-dd HH:mm:ss"
	)
	@ApiModelProperty("有效期")
	private Date validateDate;

	/**
	 * 机构限制
	 */
	@ApiModelProperty("机构限制")
	private String limitDept;

	/**
	 * License参数
	 */
	@ApiModelProperty("License参数")
	@TableField(typeHandler = FastjsonTypeHandler.class)
	private Object licenseParams;

	/**
	 * 备注
	 */
	@ApiModelProperty("备注")
	private String remark;


}
