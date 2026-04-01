package org.springblade.plugin.email.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springblade.plugin.email.entity.EmailSendRecordsEntity;

@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "EmailSendRecordsVO对象")
public class EmailSendRecordsVO extends EmailSendRecordsEntity {
	private static final long serialVersionUID = 1L;

	@Schema(description = "操作人")
	private String account;
}


