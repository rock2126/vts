package org.springblade.plugin.email.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.apache.ibatis.type.JdbcType;
import org.springblade.core.tenant.mp.TenantEntity;
import org.springblade.plugin.email.enums.MessageTypeEnum;

/**
 * 邮件内容模版实体类
 *
 * @author Ricky
 * @since 2020-02-24
 */
@Data
@TableName("blade_email_template")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "Template对象", description = "邮件内容模版")
public class EmailTemplate extends TenantEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 模版名称
     */
    @ApiModelProperty(value = "模版名称")
    private String name;

	/**
	 * 模版Code
	 */
	@ApiModelProperty(value = "模版Code")
	private String code;

    /**
     * 模版描述
     */
    @ApiModelProperty(value = "模版描述")
    private String remark;

    /**
     * 模版内容
     */
    @ApiModelProperty(value = "模版内容")
	@TableField(value = "content", jdbcType = JdbcType.LONGVARCHAR)
    private String content;

	@ApiModelProperty(value = "发送方式")
	private MessageTypeEnum type;

	@ApiModelProperty(value = "标题")
	private String title;
	/**
	 * 发送开关
	 */
	@ApiModelProperty(value = "发送开关")
	private Boolean sendSwitch;

	/**
	 * 语言
	 */
	@ApiModelProperty(value = "语言")
	private String language;

}
