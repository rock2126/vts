package org.springblade.plugin.license.enmus;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 审核状态  枚举
 */
@Getter
@AllArgsConstructor
public enum AuditStatusType {

	WAIT("1", "等待审核"),
	PASS("2", "审核通过"),
	REJECT("3", "审核驳回"),
	;

	String status;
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
			dictList = Arrays.stream(AuditStatusType.values()).map(item -> {
				Map<String, Object> dict = new HashMap<>();
				dict.put("value", item.getStatus());
				dict.put("label", item.getName());
				return dict;
			}).collect(Collectors.toList());
		}
		return dictList;
	}

	/**
	 * 根据ID，获取枚举名称
	 *
	 * @param status
	 * @return
	 */
	public static String getName(String status) {
		Iterator<AuditStatusType> iterator = Arrays.stream(AuditStatusType.values()).iterator();
		while (iterator.hasNext()) {
			AuditStatusType item = iterator.next();
			if (item.getStatus().equals(status)) {
				return item.getName();
			}
		}
		return null;
	}

	/**
	 * 获取枚举对象
	 *
	 * @param status
	 * @return
	 */
	public static AuditStatusType get(String status) {
		Optional<AuditStatusType> first = Arrays.stream(AuditStatusType.values()).filter(e -> e.getStatus().equals(status)).findFirst();
		return first.orElse(null);
	}
}
