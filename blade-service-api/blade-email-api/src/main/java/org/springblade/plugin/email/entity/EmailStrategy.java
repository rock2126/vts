package org.springblade.plugin.email.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springblade.core.tenant.mp.TenantEntity;

/**
 * 邮件发送策略实体类
 *
 * @author Ricky
 * @since 2020-02-28
 */
@Data
@TableName("blade_email_strategy")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "Strategy对象", description = "邮件发送策略")
public class EmailStrategy extends TenantEntity {

	private static final long serialVersionUID = 1L;


	/**
	 * 邮件接收人Id
	 */
	@ApiModelProperty(value = "邮件接收人Id")
	private String toId;

	/**
	 * 邮件抄送收人Id
	 */
	@ApiModelProperty(value = "邮件抄送收人Id")
	private String ccId;

	/**
	 * 邮件密送人Id
	 */
	@ApiModelProperty(value = "邮件密送人Id")
	private String bccToId;

	/**
	 * 发送类型，0短信，1邮件
	 */
	@ApiModelProperty(value = "发送类型，0短信，1邮件")
	private Integer type;

	/**
	 * 邮件主题
	 */
	@ApiModelProperty(value = "邮件主题")
	private String subject;

	/**
	 * 策略code
	 */
	@ApiModelProperty(value = "策略code")
	private String code;

	/**
	 * 模版
	 */
	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "模版内容ID")
	private Long templateId;


}
