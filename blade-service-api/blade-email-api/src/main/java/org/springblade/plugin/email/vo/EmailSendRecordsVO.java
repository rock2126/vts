package org.springblade.plugin.email.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springblade.plugin.email.entity.EmailSendRecordsEntity;

@Data
@Schema(description = "EmailSendRecordsVO对象", description = "发送邮箱")
public class EmailSendRecordsVO extends EmailSendRecordsEntity {
	private static final long serialVersionUID = 1L;

	@Schema(description = "操作人")
	private String account;
}


