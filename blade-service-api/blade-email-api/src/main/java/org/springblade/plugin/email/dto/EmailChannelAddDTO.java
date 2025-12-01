package org.springblade.plugin.email.dto;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springblade.plugin.email.enums.RecipientTypeEnum;
import org.springblade.plugin.email.enums.SendTimeEnum;

import java.util.Date;

@Data
public class EmailChannelAddDTO {


	@ApiModelProperty("主键id")
	private Long id;

	@ApiModelProperty(value = "配置信息")
	private String configInfo;

	@ApiModelProperty(value = "通道名称")
	private String channelName;

	@ApiModelProperty(value = "字典通道类型key(email_channel_type)")
	private String channelTypeCode;

}
