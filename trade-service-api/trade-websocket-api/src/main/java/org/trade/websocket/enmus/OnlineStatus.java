package org.trade.websocket.enmus;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 在线状态 枚举
 * 注意：轻易不要修改 ID，数据库中有存储
 */
@Getter
@AllArgsConstructor
public enum OnlineStatus {
	OFFLINE(1, "离线"),
	ONLINE(2, "在线");

	/**
	 * 状态码
	 */
	final int code;
	/**
	 * 状态描述
	 */
	final String name;


	private static List<Map<String, Object>> dictList = null;

	/**
	 * 获取设备类型字典
	 *
	 * @return
	 */
	public static List<Map<String, Object>> getDict() {
		if (dictList == null) {
			// 根据 枚举值，遍历为字典信息
			dictList = Arrays.stream(OnlineStatus.values()).map(item -> {
				Map<String, Object> dict = new HashMap<>();
				dict.put("value", item.getCode());
				dict.put("label", item.getName());
				return dict;
			}).collect(Collectors.toList());
		}
		return dictList;
	}

	/**
	 * 根据ID，获取枚举名称
	 *
	 * @param code
	 * @return
	 */
	public static String getName(int code) {
		Iterator<OnlineStatus> iterator = Arrays.stream(OnlineStatus.values()).iterator();
		while (iterator.hasNext()) {
			OnlineStatus typeObj = iterator.next();
			if (typeObj.code == code) {
				return typeObj.name;
			}
		}
		return null;
	}

	/**
	 * 获取枚举对象
	 *
	 * @param code
	 * @return
	 */
	public static OnlineStatus get(int code) {
		Optional<OnlineStatus> first = Arrays.stream(OnlineStatus.values()).filter(e -> e.code == code).findFirst();
		return first.orElse(null);
	}
}
