package org.springblade.plugin.email.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 邮件内容模版实体类
 *
 * @author Ricky
 * @since 2020-02-24
 */
@Data
@Schema(description = "邮件多语言", description = "邮件多语言模板")
public class EmailTemplateLanguageAddDTO {

    private static final long serialVersionUID = 1L;


	@Schema(description = "标题")
	private String title;


	/**
	 * 语言
	 */
	@Schema(description = "语言")
	private String language;

	/**
	 * 模版内容
	 */
	@Schema(description = "模版内容")
	private String content;

}
