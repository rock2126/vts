package org.springblade.plugin.email.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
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
@ApiModel(value = "TemplateVO 对象", description = "邮件内容模版")
public class EmailTemplateVO extends EmailTemplate {
	private static final long serialVersionUID = 1L;
	@ApiModelProperty(value = "多语言模板列表")
	private List<TemplateLanguageVO> templateLanguageVOList;
}
