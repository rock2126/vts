package org.trade.mt5.vo;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 树结构
 */
@Data
public class TreeNode {

    /** 名称 */
    private String name;

    /** 路径 */
    private String path;

    /** 子集 */
    private List<TreeNode> children;

    /** 构造函数 */
    public TreeNode(String name, String path) {
        this.name = name;
        this.path = path;
        this.children = new ArrayList<>();
    }

    /** 添加子节点 */
    public void addChild(TreeNode child) {
        this.children.add(child);
    }

    /** 查找子节点 */
    public TreeNode findChild(String name) {
        for (TreeNode child : children) {
            if (child.getName().equals(name)) {
                return child;
            }
        }
        return null;
    }
}
