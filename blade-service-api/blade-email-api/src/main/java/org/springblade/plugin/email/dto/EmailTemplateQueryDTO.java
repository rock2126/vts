package org.springblade.plugin.email.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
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
@ApiModel(value = "Template对象", description = "邮件内容查询模版")
public class EmailTemplateQueryDTO{

    private static final long serialVersionUID = 1L;


    @ApiModelProperty(value = "触发事件字典key")
    private String code;


	@ApiModelProperty(value = "模板标题")
	private String title;





}
