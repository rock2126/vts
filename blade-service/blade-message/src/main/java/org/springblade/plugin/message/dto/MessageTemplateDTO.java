
package org.springblade.plugin.message.dto;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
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
	@Schema(description = "消息模板ID")
	private Long id;


	@Schema(description = "消息触发code,字典的key,字典请求参数message_type")
	private String code;


	@Schema(description = "发送方式(SINGLE单发,ONCEADAY每天一次,ORDER_ONCEADAY相同订单每天一次)")
	private MessageTypeEnum type;


	@Schema(description = "发送开关")
	private Boolean sendSwitch;


	@Schema(description = "备注")
	private String remark;


	@Schema(description = "模板多语言列表")
	private List<MessageTemplateLanguageDTO> messageTemplateLanguageDTOList;
}
