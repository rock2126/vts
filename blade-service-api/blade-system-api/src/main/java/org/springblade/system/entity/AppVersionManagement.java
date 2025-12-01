package org.springblade.system.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springblade.core.mp.base.BaseEntity;
import org.springblade.system.enums.AppUpdateSatusEnum;
import org.springblade.system.enums.DevieTypeEnum;

import java.util.Date;

@Data
@TableName("app_version_management")
@ApiModel(description = "APP版本管理实体")
public class AppVersionManagement {

	@TableId
	@ApiModelProperty(value = "唯一标识")
	private Long id;

	@ApiModelProperty(value = "应用名称")
	private String name;

	@ApiModelProperty(value = "平台")
	private String platform;

	@ApiModelProperty(value = "版本号")
	private String versionNumber;

	@ApiModelProperty(value = "渠道号")
	private String channelNumber;

	@ApiModelProperty(value = "设备类型 (ios, android)")
	private DevieTypeEnum device;

	@ApiModelProperty(value = "更新状态（1: 强制更新, 2: 更新提示, 3: 不提示更新）")
	private AppUpdateSatusEnum status;

	@ApiModelProperty(value = "更新内容")
	private String updateContent;

	@ApiModelProperty(value = "下载地址")
	private String downloadUrl;

	@ApiModelProperty(value = "屏蔽地区（省市编号）")
	private String blockedRegions;

	@ApiModelProperty(value = "AB面控制开关（false: 关, true: 开）")
	private Boolean abControl;

	@ApiModelProperty(value = "备注")
	private String remark;

	@ApiModelProperty(value = "创建时间")
	private Date createTime;

	@ApiModelProperty(value = "更新时间")
	private Date updateTime;

	@ApiModelProperty(value = "创建用户")
	private String createdUser;

	@ApiModelProperty(value = "更新用户")
	private String updatedUser;
}
