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

import java.util.Date;

/**
 * 平台授权管理-基础License表实体类
 *
 * @author zhaoxz
 * @since 2022-07-03
 */
@Data
@TableName("license_platform")
@EqualsAndHashCode(callSuper = true)
public class PlatformLicense extends TenantEntity {

	private static final long serialVersionUID = 1L;

	/**
	 * licenseID
	 */
	@ApiModelProperty("License ID")
	private String licenseId;
	/**
	 * 机器码
	 */
	@ApiModelProperty("机器码")
	private String machineSn;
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
	 * 宽限天数
	 */
	@ApiModelProperty("宽限天数")
	private Integer gracePeriod;

	/**
	 * license类型
	 */
	@ApiModelProperty("license类型")
	private String licenseType;
	/**
	 * License参数
	 */
	@ApiModelProperty("License参数")
	@TableField(typeHandler = FastjsonTypeHandler.class)
	private Object licenseParams;

	@ApiModelProperty("项目名称")
	private String projectName;
	/**
	 * 备注
	 */
	@ApiModelProperty("备注")
	private String remark;

	@ApiModelProperty("密钥类型")
	private Integer secretType;

	@ApiModelProperty("公钥")
	private String publicKey;

	@ApiModelProperty("私钥")
	private String privateKey;

	/**
	 * 审核状态，1 待审核，2 审核通过， 3 驳回
	 */
	@ApiModelProperty("审核状态")
	private String auditStatus;

	@ApiModelProperty("审核意见")
	private String auditComment;
	/**
	 * 远程授权，1否，2是
	 */
	@ApiModelProperty("远程授权")
	private String remoteCheckEnable;
}
