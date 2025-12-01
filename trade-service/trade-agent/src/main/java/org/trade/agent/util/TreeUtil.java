package org.trade.agent.util;

import org.trade.agent.vo.UsersVO;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class TreeUtil {

	public static List<UsersVO> buildTrees(List<UsersVO> usersList) {
		// 1. 创建快速查找的Map，并初始化children列表
		Map<Long, UsersVO> userMap = new HashMap<>();
		for (UsersVO user : usersList) {
			user.setChildren(new ArrayList<>());
			userMap.put(user.getId(), user);
		}

		// 2. 找出所有顶级代理商（根节点）
		List<UsersVO> roots = usersList.stream()
			.filter(user -> {
				// 根节点条件：parent_id为null或等于自身id
				Long parentId = user.getAgentId();
				return parentId == null || parentId.equals(user.getId());
			})
			.collect(Collectors.toList());

		// 3. 构建树结构
		for (UsersVO user : usersList) {
			Long parentId = user.getAgentId();
			if (parentId == null || parentId.equals(user.getId())) {
				continue; // 跳过根节点自身
			}
			UsersVO parent = userMap.get(parentId);
			if (parent != null) {
				parent.getChildren().add(user);
			} else {
				// 若父节点不在当前分页结果中，暂时挂到根节点（根据业务需求调整）
				roots.forEach(root -> root.getChildren().add(user));
			}
		}

		return roots;
	}
}
