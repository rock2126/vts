package org.springblade.core.plugin.license.common.enmus;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 密钥类型
 */
@Getter
@AllArgsConstructor
public enum SecretType {

	DEFAULT_RSA(0, "默认密钥"),
	RSA(1, "商密(RSA2048)"),
	SM2(2, "国密(SM2)"),

	;
	/**
	 * 加密类型ID
	 */
	Integer type;
	/**
	 * 加密名称
	 */
	String name;

	private static List<Map<String, Object>> dictList = null;

	/**
	 * 获取设备类型字典
	 *
	 * @return
	 */
	public static List<Map<String, Object>> getDict() {
		if (dictList == null) {
			// 根据 枚举值，遍历为字典信息
			dictList = Arrays.stream(SecretType.values()).map(item -> {
				Map<String, Object> dict = new HashMap<>();
				dict.put("value", item.getType());
				dict.put("label", item.getName());
				return dict;
			}).collect(Collectors.toList());
		}
		return dictList;
	}

	/**
	 * 根据ID，获取枚举名称
	 *
	 * @param type
	 * @return
	 */
	public static String getName(Integer type) {
		Iterator<SecretType> iterator = Arrays.stream(SecretType.values()).iterator();
		while (iterator.hasNext()) {
			SecretType typeObj = iterator.next();
			if (typeObj.type.intValue() == type.intValue()) {
				return typeObj.name;
			}
		}
		return null;
	}

	/**
	 * 获取枚举对象
	 *
	 * @param type
	 * @return
	 */
	public static SecretType get(Integer type) {
		Optional<SecretType> first = Arrays.stream(SecretType.values()).filter(e -> e.type.intValue() == type.intValue()).findFirst();
		return first.orElse(null);
	}
}
