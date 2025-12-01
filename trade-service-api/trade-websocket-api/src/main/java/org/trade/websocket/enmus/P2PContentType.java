package org.trade.websocket.enmus;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.*;
import java.util.stream.Collectors;

/**
 * P2P 消息类型
 */

@Getter
@AllArgsConstructor
public enum P2PContentType {
	/**
	 * 通知端侧主动下线，不一定能成功
	 */
	FORCE_LOGOUT(1, "强制下线"),
	CHAT(2, "聊天信息"),
	PARAM_SET(3, "参数设置"),

	;
	/**
	 * 状态码
	 */
	final int id;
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
			dictList = Arrays.stream(P2PContentType.values()).map(item -> {
				Map<String, Object> dict = new HashMap<>();
				dict.put("value", item.getId());
				dict.put("label", item.getName());
				return dict;
			}).collect(Collectors.toList());
		}
		return dictList;
	}

	/**
	 * 根据ID，获取枚举名称
	 *
	 * @param id
	 * @return
	 */
	public static String getName(int id) {
		Iterator<P2PContentType> iterator = Arrays.stream(P2PContentType.values()).iterator();
		while (iterator.hasNext()) {
			P2PContentType typeObj = iterator.next();
			if (typeObj.id == id) {
				return typeObj.name;
			}
		}
		return null;
	}

	/**
	 * 获取枚举对象
	 *
	 * @param id
	 * @return
	 */
	public static P2PContentType get(int id) {
		Optional<P2PContentType> first = Arrays.stream(P2PContentType.values()).filter(e -> e.id == id).findFirst();
		return first.orElse(null);
	}
}
