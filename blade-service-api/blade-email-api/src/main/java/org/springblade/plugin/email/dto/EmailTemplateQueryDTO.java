package org.springblade.plugin.email.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springblade.plugin.email.entity.EmailTemplate;
import org.springblade.plugin.email.enums.MessageTypeEnum;

import java.util.List;

/**
 * 邮件内容模版实体类
 *
 * @author Ricky
 * @since 2020-02-24
 */
@Data
@Schema(description = "Template对象", description = "邮件内容查询模版")
public class EmailTemplateQueryDTO{

    private static final long serialVersionUID = 1L;


    @Schema(description = "触发事件字典key")
    private String code;


	@Schema(description = "模板标题")
	private String title;





}
