package org.springblade.plugin.email.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springblade.plugin.email.entity.EmailTemplate;

import java.util.List;

/**
 * 邮件内容模版视图实体类
 *
 * @author Ricky
 * @since 2020-02-24
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "TemplateVO 对象", description = "邮件内容模版")
public class EmailTemplateVO extends EmailTemplate {
	private static final long serialVersionUID = 1L;
	@Schema(description = "多语言模板列表")
	private List<TemplateLanguageVO> templateLanguageVOList;
}
