package org.springblade.plugin.license.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * License校验枚举
 */
@Getter
@AllArgsConstructor
public enum LicenseCheck {
	NOT_EMPTY_LICENSE("NOT_EMPTY_LICENSE", "校验License是否已授权"),
	CHECK_MACHINE_SN("CHECK_MACHINE_SN", "校验License授权机器码"),
	CHECK_VALIDATE_DATE("CHECK_VALIDATE_DATE", "校验License授权有效期");
//	REMOTE_CHECK_LICENSE("REMOTE_CHECK_LICENSE", "调用License远程鉴权")

	/** 编码 */
	private final String code;

	/** 名称 */
	private final String name;
}
