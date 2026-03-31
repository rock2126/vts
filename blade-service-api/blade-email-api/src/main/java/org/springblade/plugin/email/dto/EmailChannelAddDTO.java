package org.springblade.plugin.email.dto;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springblade.plugin.email.enums.RecipientTypeEnum;
import org.springblade.plugin.email.enums.SendTimeEnum;

import java.util.Date;

@Data
public class EmailChannelAddDTO {


	@Schema(description = "主键id")
	private Long id;

	@Schema(description = "配置信息")
	private String configInfo;

	@Schema(description = "通道名称")
	private String channelName;

	@Schema(description = "字典通道类型key(email_channel_type)")
	private String channelTypeCode;

}
