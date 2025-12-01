package org.springblade.core.plugin.license.common.vo;

import lombok.Data;

@Data
public class BaseLicenseVO {
	/**
	 * licenseID，预留
	 */
	private String licenseId;

	/**
	 * 机器KEY
	 */
	private String machineSn;

	/**
	 * 有效截止日期（时间戳）
	 */
	private long validateDate;

	/**
	 * 宽限期（单位：天）
	 */
	private int gracePeriod;

	/**
	 * lic类型
	 */
	private String licenseType;

	/**
	 * 远程校验地址
	 */
	private String address;

}
