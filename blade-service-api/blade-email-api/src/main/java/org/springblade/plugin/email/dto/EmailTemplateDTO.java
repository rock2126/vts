package org.springblade.plugin.email.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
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
@ApiModel(value = "Template对象", description = "邮件内容模版")
public class EmailTemplateDTO extends EmailTemplate {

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
	 * 发送开关
	 */
	@ApiModelProperty(value = "发送开关")
	@JsonProperty("sendSwitch")
	private Boolean sendSwitch;

	/**
	 * 消息类型
	 */
	@ApiModelProperty(value = "发送方式")
	private MessageTypeEnum type;


	@ApiModelProperty(value = "模板多语言列表")
	@JsonProperty("templateLanguageAddDTOList")
	private List<EmailTemplateLanguageAddDTO> templateLanguageAddDTOList;


}
