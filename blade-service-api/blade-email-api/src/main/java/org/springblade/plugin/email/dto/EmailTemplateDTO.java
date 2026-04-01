package org.springblade.plugin.email.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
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
@EqualsAndHashCode(callSuper = false)
@Schema(description = "Template对象")
public class EmailTemplateDTO extends EmailTemplate {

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
	 * 发送开关
	 */
	@Schema(description = "发送开关")
	@JsonProperty("sendSwitch")
	private Boolean sendSwitch;

	/**
	 * 消息类型
	 */
	@Schema(description = "发送方式")
	private MessageTypeEnum type;


	@Schema(description = "模板多语言列表")
	@JsonProperty("templateLanguageAddDTOList")
	private List<EmailTemplateLanguageAddDTO> templateLanguageAddDTOList;


}
