package org.springblade.plugin.email.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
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
@Schema(description = "Template对象", description = "邮件内容模版")
public class EmailTemplate extends TenantEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 模版名称
     */
    @Schema(description = "模版名称")
    private String name;

	/**
	 * 模版Code
	 */
	@Schema(description = "模版Code")
	private String code;

    /**
     * 模版描述
     */
    @Schema(description = "模版描述")
    private String remark;

    /**
     * 模版内容
     */
    @Schema(description = "模版内容")
	@TableField(value = "content", jdbcType = JdbcType.LONGVARCHAR)
    private String content;

	@Schema(description = "发送方式")
	private MessageTypeEnum type;

	@Schema(description = "标题")
	private String title;
	/**
	 * 发送开关
	 */
	@Schema(description = "发送开关")
	private Boolean sendSwitch;

	/**
	 * 语言
	 */
	@Schema(description = "语言")
	private String language;

}
