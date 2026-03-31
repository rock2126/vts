package org.springblade.plugin.email.vo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springblade.plugin.email.entity.EmailChannel;
import org.springblade.plugin.email.enums.StatusTypeEnum;

import java.util.Date;

@Data
public class EmailChannelVO {

	@Schema(description = "主键id")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long id;

	@Schema(description = "通道名称")
	private String channelName;

	@Schema(description = "邮箱通道类型字典key值")
	private String channelTypeCode;

	@Schema(description = "配置信息")
	private String configInfo;

	@Schema(description = "创建时间")
	private Date createTime;

	@Schema(description = "ENABLE启用，DISABLE停用")
	private StatusTypeEnum status;

}
