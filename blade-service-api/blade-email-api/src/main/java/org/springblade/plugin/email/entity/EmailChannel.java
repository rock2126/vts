package org.springblade.plugin.email.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springblade.core.mp.base.BaseEntity;
import org.springblade.plugin.email.enums.EnableStatusEnum;

import java.util.Date;

@Data
@EqualsAndHashCode(callSuper = false)
@TableName("blade_email_channel")
@Schema(description = "EmailChannel对象")
public class EmailChannel extends BaseEntity {

	@Schema(description = "主键id")
	@TableId(value = "id", type = IdType.ASSIGN_ID)
	private Long id;

	@Schema(description = "通道名称")
	private String channelName;

//	@Schema(description = "通道类型名称")
//	private String channelTypeName;

	@Schema(description = "邮箱通道类型字典key值")
	private String channelTypeCode;

	@Schema(description = "配置信息")
	private String configInfo;

	@Schema(description = "是否删除")
	private Integer isDeleted;
}
