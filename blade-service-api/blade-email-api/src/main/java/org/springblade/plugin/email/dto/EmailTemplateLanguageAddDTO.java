package org.springblade.plugin.email.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 邮件内容模版实体类
 *
 * @author Ricky
 * @since 2020-02-24
 */
@Data
@ApiModel(value = "邮件多语言", description = "邮件多语言模板")
public class EmailTemplateLanguageAddDTO {

    private static final long serialVersionUID = 1L;


	@ApiModelProperty(value = "标题")
	private String title;


	/**
	 * 语言
	 */
	@ApiModelProperty(value = "语言")
	private String language;

	/**
	 * 模版内容
	 */
	@ApiModelProperty(value = "模版内容")
	private String content;

}
