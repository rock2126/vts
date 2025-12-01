package org.trade.websocket.enmus;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 系统回调事件类型
 * 相关事件的消息内容，请自行定义，在此处标明，便于其他开发人员查看
 */

@Getter
@AllArgsConstructor
public enum SystemEventCallback {
	// 用户上线，消息体：{租户ID}|{用户ID}|{连接数量}
	USER_ONLINE("userOnline", "用户上线"),
	// 用户离线，消息体：{租户ID}|{用户ID}|{连接数量}
	USER_OFFLINE("userOffline", "用户离线"),

	;
	/**
	 * 状态码
	 */
	final String type;
	/**
	 * 状态描述
	 */
	final String desc;


	private static List<Map<String, Object>> dictList = null;

	/**
	 * 获取设备类型字典
	 *
	 * @return
	 */
	public static List<Map<String, Object>> getDict() {
		if (dictList == null) {
			// 根据 枚举值，遍历为字典信息
			dictList = Arrays.stream(SystemEventCallback.values()).map(item -> {
				Map<String, Object> dict = new HashMap<>();
				dict.put("value", item.getType());
				dict.put("label", item.getDesc());
				return dict;
			}).collect(Collectors.toList());
		}
		return dictList;
	}

	/**
	 * 根据type，获取枚举名称
	 *
	 * @param type
	 * @return
	 */
	public static String getName(String type) {
		Iterator<SystemEventCallback> iterator = Arrays.stream(SystemEventCallback.values()).iterator();
		while (iterator.hasNext()) {
			SystemEventCallback typeObj = iterator.next();
			if (typeObj.getType().equals(type)) {
				return typeObj.getDesc();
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
	public static SystemEventCallback get(String type) {
		return Arrays.stream(SystemEventCallback.values()).filter(e -> e.getType().equals(type)).findFirst().orElse(null);
	}
}
