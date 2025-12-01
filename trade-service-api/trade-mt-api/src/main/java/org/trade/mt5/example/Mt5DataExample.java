package org.trade.mt5.example;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import org.trade.mt5.utils.Mt5ConnectorUtil;
import org.trade.mt5.vo.TreeNode;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class Mt5DataExample {

    //+------------------------------------------------------------------+
    //| Call authentication function                                     |
    //+------------------------------------------------------------------+
    public static void main(String[] args) {
        Mt5ConnectorUtil restClient = new Mt5ConnectorUtil();
        restClient.initConnection("8.208.99.4:443");
        if(restClient.sendAuth("1030","Aa123123!","484","WebManager")) {
            System.out.println("auth success");

            // 获取交易账户组、交易品种组、交易品种 树结构
            Mt5DataExample mt5DataExample = new Mt5DataExample();
            mt5DataExample.accountGroupSymbolTree(restClient);

        } else
            System.out.println("auth failed");
    }


    /**
     * 获取交易账户组、交易品种组、交易品种 树结构
     * @param restClient
     */
    private void accountGroupSymbolTree(Mt5ConnectorUtil restClient) {
        try {
            // TODO 获取交易账户组的交易品种配置
            Map<String, Set<String>> accountGroupSymbolMap = new HashMap<>();
            // 获取组数 https://support.metaquotes.net/zh/docs/mt5/api/webapi_main/webapi_config/webapi_groups/webapi_group_total
            String groupTotal = "/api/group/total";
            String groupTotalStr = restClient.sendGet(groupTotal);
            System.out.println(groupTotal + "：" + groupTotalStr);
            if(!groupTotalStr.isEmpty()) {
                JSONObject groupTotalObj = JSONObject.parseObject(groupTotalStr);
                String groupTotalRetcode = groupTotalObj.getString("retcode");
                if (groupTotalRetcode.equals("0 Done")) {
                    int total = groupTotalObj.getJSONObject("answer").getInteger("total");

                    String getGroupUrl = "/api/group/next?index=0&count=" + total;
                    // 按索引获取组详情 https://support.metaquotes.net/zh/docs/mt5/api/webapi_main/webapi_config/webapi_groups/webapi_group_next
                    String groupDetailStr = restClient.sendGet(getGroupUrl);
                    if(!groupDetailStr.isEmpty()) {
                        JSONObject groupDetailObj = JSONObject.parseObject(groupDetailStr);
                        String groupDetailRetcode = groupDetailObj.getString("retcode");
                        if (groupDetailRetcode.equals("0 Done")) {
                            JSONArray answer = groupDetailObj.getJSONArray("answer");
                            for (int i = 0; i < answer.size(); i++) {
                                JSONObject groupObj = answer.getJSONObject(i);

                                // 获取组配置的交易品种
                                Set<String> symbolList = new HashSet<>();
                                JSONArray symbols = groupObj.getJSONArray("Symbols");
                                for (int j = 0; j < symbols.size(); j++) {
                                    symbolList.add(symbols.getJSONObject(j).getString("Path"));
                                }
                                accountGroupSymbolMap.put(groupObj.getString("Group"), symbolList);
                            }
                        } else {
                            System.err.println(groupDetailObj);
                        }
                    }
                } else System.err.println(groupTotalStr);
            }

            // TODO 获取所有交易品种详情
            Set<String> symbolPathSet = new HashSet<>();
            String getSymbolUrl = "/api/symbol/get?mask=*";
            // 获取交易品种详情 https://support.metaquotes.net/zh/docs/mt5/api/webapi_main/webapi_config/webapi_symbols/webapi_symbol_get
            String symbolDetailStr = restClient.sendGet(getSymbolUrl);
            if(!symbolDetailStr.isEmpty()) {
                JSONObject symbolDetailObj = JSONObject.parseObject(symbolDetailStr);
                String symbolDetailRetcode = symbolDetailObj.getString("retcode");
                if (symbolDetailRetcode.equals("0 Done")) {
                    JSONArray symbolAnswer = symbolDetailObj.getJSONArray("answer");
                    for (int k = 0; k < symbolAnswer.size(); k++) {
                        symbolPathSet.add(symbolAnswer.getJSONObject(k).getString("Path"));
                    }
                }
            }

            // TODO 交易账户组树结构
            TreeNode treeNode = convertPathsToTree("Group", accountGroupSymbolMap.keySet());
            System.out.println(JSONObject.toJSONString(treeNode));
//            printTree(treeNode, 0);

            // TODO 交易账户组下交易品种树结构
            for (String key : accountGroupSymbolMap.keySet()) {
                System.out.println("交易账户组：" + key);
                Set<String> symbols = accountGroupSymbolMap.get(key);
                Set<String> groupSymbolPathSet = new HashSet<>();
                for (String symbol : symbols) {
                    System.out.println("\t" + symbol);
                    // 匹配交易品种
                    for (String symbolPath : symbolPathSet) {
                        if (symbolPath.matches(symbol.replace("\\", "\\\\").replace("*", "[^/]*"))) {
                            groupSymbolPathSet.add(symbolPath);
							System.out.println("\t\t" + symbolPath);
                        }
                    }
                }
                System.out.println("-------------------------------------------------------------------");
                TreeNode groupSymbolTreeNode = convertPathsToTree(key, groupSymbolPathSet);
                System.out.println(JSONObject.toJSONString(groupSymbolTreeNode));
//                printTree(groupSymbolTreeNode, 0);

            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 树结构
     * @param top
     * @param paths
     * @return
     */
    public static TreeNode convertPathsToTree(String top, Set<String> paths) {
        TreeNode root = new TreeNode(top, "");

        for (String path : paths) {
            // 统一替换路径分隔符为正斜杠
            String[] parts = path.split("\\\\");
            TreeNode current = root;

            for (int i = 0; i < parts.length; i++) {
                if (parts[i].isEmpty()) continue;

                TreeNode child = current.findChild(parts[i]);
                if (child == null) {
                    String nodePath = buildPath(parts, i);
                    child = new TreeNode(parts[i], nodePath);
                    current.addChild(child);
                }
                current = child;
            }
        }

        return root;
    }

    /**
     * Path路径地址
     * @param parts
     * @param endIndex
     * @return
     */
    private static String buildPath(String[] parts, int endIndex) {
        StringBuilder path = new StringBuilder();
        for (int i = 0; i <= endIndex; i++) {
            if (parts[i].isEmpty()) continue;
            if (i != 0) path.append("\\");
            path.append(parts[i]);
        }
        return path.toString();
    }

    /**
     * 打印树结构的辅助方法
     * @param node
     * @param level
     */
    private static void printTree(TreeNode node, int level) {
        StringBuilder indent = new StringBuilder();
        for (int i = 0; i < level; i++) {
            indent.append("  ");
        }

        System.out.println(indent + "- " + node.getName() + " (" + node.getPath() + ")");

        for (TreeNode child : node.getChildren()) {
            printTree(child, level + 1);
        }
    }

}
