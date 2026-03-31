package org.springblade.system.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springblade.core.mp.base.BaseEntity;
import org.springblade.system.enums.AppUpdateSatusEnum;
import org.springblade.system.enums.DevieTypeEnum;

import java.util.Date;

@Data
@TableName("app_version_management")
@Schema(description = "APP版本管理实体")
public class AppVersionManagement {

	@TableId
	@Schema(description = "唯一标识")
	private Long id;

	@Schema(description = "应用名称")
	private String name;

	@Schema(description = "平台")
	private String platform;

	@Schema(description = "版本号")
	private String versionNumber;

	@Schema(description = "渠道号")
	private String channelNumber;

	@Schema(description = "设备类型 (ios, android)")
	private DevieTypeEnum device;

	@Schema(description = "更新状态（1: 强制更新, 2: 更新提示, 3: 不提示更新）")
	private AppUpdateSatusEnum status;

	@Schema(description = "更新内容")
	private String updateContent;

	@Schema(description = "下载地址")
	private String downloadUrl;

	@Schema(description = "屏蔽地区（省市编号）")
	private String blockedRegions;

	@Schema(description = "AB面控制开关（false: 关, true: 开）")
	private Boolean abControl;

	@Schema(description = "备注")
	private String remark;

	@Schema(description = "创建时间")
	private Date createTime;

	@Schema(description = "更新时间")
	private Date updateTime;

	@Schema(description = "创建用户")
	private String createdUser;

	@Schema(description = "更新用户")
	private String updatedUser;
}
