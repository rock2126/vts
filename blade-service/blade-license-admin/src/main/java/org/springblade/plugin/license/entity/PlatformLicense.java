package org.springblade.plugin.license.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.FastjsonTypeHandler;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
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
	@Schema(description = "License ID")
	private String licenseId;
	/**
	 * 机器码
	 */
	@Schema(description = "机器码")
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
	@Schema(description = "有效期")
	private Date validateDate;

	/**
	 * 宽限天数
	 */
	@Schema(description = "宽限天数")
	private Integer gracePeriod;

	/**
	 * license类型
	 */
	@Schema(description = "license类型")
	private String licenseType;
	/**
	 * License参数
	 */
	@Schema(description = "License参数")
	@TableField(typeHandler = FastjsonTypeHandler.class)
	private Object licenseParams;

	@Schema(description = "项目名称")
	private String projectName;
	/**
	 * 备注
	 */
	@Schema(description = "备注")
	private String remark;

	@Schema(description = "密钥类型")
	private Integer secretType;

	@Schema(description = "公钥")
	private String publicKey;

	@Schema(description = "私钥")
	private String privateKey;

	/**
	 * 审核状态，1 待审核，2 审核通过， 3 驳回
	 */
	@Schema(description = "审核状态")
	private String auditStatus;

	@Schema(description = "审核意见")
	private String auditComment;
	/**
	 * 远程授权，1否，2是
	 */
	@Schema(description = "远程授权")
	private String remoteCheckEnable;
}
