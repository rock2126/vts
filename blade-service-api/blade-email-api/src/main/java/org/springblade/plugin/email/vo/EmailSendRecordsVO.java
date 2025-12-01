package org.springblade.plugin.email.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springblade.plugin.email.entity.EmailSendRecordsEntity;

@Data
@ApiModel(value = "EmailSendRecordsVO对象", description = "发送邮箱")
public class EmailSendRecordsVO extends EmailSendRecordsEntity {
	private static final long serialVersionUID = 1L;

	@ApiModelProperty(value = "操作人")
	private String account;
}


