package org.springblade.system.dto;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springblade.system.enums.DevieTypeEnum;
import org.springblade.system.enums.TypeSatusEnum;

import java.util.Date;

@Data
@Schema(description = "APP版本管理查询")
public class AppVersionManagementQryDTO {

	@Schema(description = "查询类型")
	private TypeSatusEnum type;

	@Schema(description = "版本号")
	private String versionNumber;

	@Schema(description = "渠道号")
	private String channelNumber;

	@Schema(description = "设备类型 (ios, android)")
	private DevieTypeEnum device;


}
