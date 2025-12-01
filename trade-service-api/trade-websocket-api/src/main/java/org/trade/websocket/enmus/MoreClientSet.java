package org.trade.websocket.enmus;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.*;
import java.util.stream.Collectors;

@Getter
@AllArgsConstructor
public enum MoreClientSet {

	FORBID_CONNECTION(1, "禁止"),
	ALLOW_CONNECTION(2, "允许"),

	;
	private Integer type;

	private String name;

	private static List<Map<String, Object>> dictList = null;

	/**
	 * 获取设备类型字典
	 *
	 * @return
	 */
	public static List<Map<String, Object>> getDict() {
		if (dictList == null) {
			// 根据 枚举值，遍历为字典信息
			dictList = Arrays.stream(MoreClientSet.values()).map(item -> {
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
		Iterator<MoreClientSet> iterator = Arrays.stream(MoreClientSet.values()).iterator();
		while (iterator.hasNext()) {
			MoreClientSet typeObj = iterator.next();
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
	public static MoreClientSet get(Integer type) {
		Optional<MoreClientSet> first = Arrays.stream(MoreClientSet.values()).filter(e -> e.type.intValue() == type.intValue()).findFirst();
		return first.orElse(null);
	}
}
