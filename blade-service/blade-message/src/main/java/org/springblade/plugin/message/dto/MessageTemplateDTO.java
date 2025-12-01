
package org.springblade.plugin.message.dto;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springblade.plugin.message.enums.MessageTypeEnum;

import java.util.List;

/**
 * 消息模版 数据传输对象实体类
 *
 * @author trade
 * @since 2024-09-20
 */
@Data
public class MessageTemplateDTO {


	private static final long serialVersionUID = 1L;

	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "消息模板ID")
	private Long id;


	@ApiModelProperty(value = "消息触发code,字典的key,字典请求参数message_type")
	private String code;


	@ApiModelProperty(value = "发送方式(SINGLE单发,ONCEADAY每天一次,ORDER_ONCEADAY相同订单每天一次)")
	private MessageTypeEnum type;


	@ApiModelProperty(value = "发送开关")
	private Boolean sendSwitch;


	@ApiModelProperty(value = "备注")
	private String remark;


	@ApiModelProperty(value = "模板多语言列表")
	private List<MessageTemplateLanguageDTO> messageTemplateLanguageDTOList;
}
