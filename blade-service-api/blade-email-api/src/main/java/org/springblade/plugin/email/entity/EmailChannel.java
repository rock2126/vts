package org.springblade.plugin.email.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springblade.core.mp.base.BaseEntity;
import org.springblade.plugin.email.enums.EnableStatusEnum;

import java.util.Date;

@Data
@TableName("blade_email_channel")
@ApiModel(value = "EmailChannel对象", description = "邮箱通道配置")
public class EmailChannel extends BaseEntity {

	@ApiModelProperty("主键id")
	@TableId(value = "id", type = IdType.ASSIGN_ID)
	private Long id;

	@ApiModelProperty(value = "通道名称")
	private String channelName;

//	@ApiModelProperty(value = "通道类型名称")
//	private String channelTypeName;

	@ApiModelProperty(value = "邮箱通道类型字典key值")
	private String channelTypeCode;

	@ApiModelProperty(value = "配置信息")
	private String configInfo;

	@ApiModelProperty(value = "是否删除")
	private Integer isDeleted;
}
