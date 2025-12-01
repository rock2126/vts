package org.springblade.plugin.email.vo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springblade.plugin.email.entity.EmailChannel;
import org.springblade.plugin.email.enums.StatusTypeEnum;

import java.util.Date;

@Data
public class EmailChannelVO {

	@ApiModelProperty("主键id")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long id;

	@ApiModelProperty(value = "通道名称")
	private String channelName;

	@ApiModelProperty(value = "邮箱通道类型字典key值")
	private String channelTypeCode;

	@ApiModelProperty(value = "配置信息")
	private String configInfo;

	@ApiModelProperty("创建时间")
	private Date createTime;

	@ApiModelProperty("ENABLE启用，DISABLE停用")
	private StatusTypeEnum status;

}
