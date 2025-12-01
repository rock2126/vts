package org.springblade.system.dto;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springblade.system.enums.DevieTypeEnum;
import org.springblade.system.enums.TypeSatusEnum;

import java.util.Date;

@Data
@ApiModel(description = "APP版本管理查询")
public class AppVersionManagementQryDTO {

	@ApiModelProperty(value = "查询类型")
	private TypeSatusEnum type;

	@ApiModelProperty(value = "版本号")
	private String versionNumber;

	@ApiModelProperty(value = "渠道号")
	private String channelNumber;

	@ApiModelProperty(value = "设备类型 (ios, android)")
	private DevieTypeEnum device;


}
