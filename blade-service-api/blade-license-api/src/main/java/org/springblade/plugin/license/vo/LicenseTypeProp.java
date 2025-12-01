package org.springblade.plugin.license.vo;

import lombok.Data;

import java.util.Map;

/**
 * License类型对应的属性值
 */
@Data
public class LicenseTypeProp {
	/**
	 * lie类型
	 */
	private String licenseType;
	/**
	 * lic对应属性的key/value map
	 */
	private Map<String, Object> propsMap;

	public LicenseTypeProp() {
	}

	public LicenseTypeProp(String licenseType, Map<String, Object> propsMap) {
		this.licenseType = licenseType;
		this.propsMap = propsMap;
	}
}
