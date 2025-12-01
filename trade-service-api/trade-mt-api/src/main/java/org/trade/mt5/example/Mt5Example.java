package org.trade.mt5.example;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import org.trade.mt5.utils.Mt5ConnectorUtil;

import java.util.List;

public class Mt5Example {

    //+------------------------------------------------------------------+
    //| Call authentication function                                     |
    //+------------------------------------------------------------------+
    public static void main(String[] args) {
        Mt5ConnectorUtil restClient = new Mt5ConnectorUtil();
        restClient.initConnection("8.208.99.4:443");
        if(restClient.sendAuth("1030","Aa123123!","484","WebManager")) {
            System.out.println("auth success");

            // 获取交易品种及详情
//            symbol(restClient);
            // 获取交易品种组
//            symbolGroup(restClient);
            // 获取交易账户组
//            accountGroup(restClient);
            // 根据组名获取交易账户列表
            accountList(restClient, "*");
            // 获取交易账户详情
//            accountDetail(restClient, "60316648");
        } else
            System.out.println("auth failed");
    }

    /**
     * 获取交易品种及详情
     * @param restClient
     */
    private static void symbol(Mt5ConnectorUtil restClient) {
        try {
            // 获取交易品种列表 https://support.metaquotes.net/zh/docs/mt5/api/webapi_main/webapi_config/webapi_symbols/webapi_symbol_list
            String symbolListStr = restClient.sendGet("/api/symbol/list");
            System.out.println("/api/symbol/list：" + symbolListStr);
            if(!symbolListStr.isEmpty()) {
                JSONObject symbolListObj = JSONObject.parseObject(symbolListStr);
                String symbolListRetcode = symbolListObj.getString("retcode");
                if (symbolListRetcode.equals("0 Done")) {
                    List<String> answer = JSONArray.parseArray(symbolListObj.getString("answer"), String.class);
                    for (int i = 0; i < answer.size(); i++) {
                        String getSymbolUrl = "/api/symbol/get?symbol=" + answer.get(i);
                        // 获取交易品种详情 https://support.metaquotes.net/zh/docs/mt5/api/webapi_main/webapi_config/webapi_symbols/webapi_symbol_get
                        String symbolDetailStr = restClient.sendGet(getSymbolUrl);
                        if(!symbolDetailStr.isEmpty()) {
                            JSONObject symbolDetailObj = JSONObject.parseObject(symbolDetailStr);
                            String symbolDetailRetcode = symbolDetailObj.getString("retcode");
                            if (symbolDetailRetcode.equals("0 Done")) {
                                System.out.println(symbolDetailObj.getString("answer"));
                            } else {
                                System.err.println(symbolDetailStr);
                            }
                        }
                    }
                } else System.err.println(symbolListStr);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 获取交易品种组
     * @param restClient
     */
    private static void symbolGroup(Mt5ConnectorUtil restClient) {
        try {
            // 获取交易品种组列表 https://support.metaquotes.net/zh/docs/mt5/api/webapi_main/webapi_config/webapi_symbols/webapi_symbol_group_exist
            String symbolGroupListStr = restClient.sendGet("/api/symbol_group/list");
            System.out.println("/api/symbol_group/list：" + symbolGroupListStr);
            if(!symbolGroupListStr.isEmpty()) {
                JSONObject symbolGroupListObj = JSONObject.parseObject(symbolGroupListStr);
                String symbolGroupListRetcode = symbolGroupListObj.getString("retcode");
                if (symbolGroupListRetcode.equals("0 Done")) {
                    List<String> answer = JSONArray.parseArray(symbolGroupListObj.getString("answer"), String.class);
                    for (int i = 0; i < answer.size(); i++) {
                        System.out.println(answer.get(i));
                    }
                } else System.err.println(symbolGroupListStr);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 获取交易账户详情
     * @param restClient
     */
    private static void accountDetail(Mt5ConnectorUtil restClient, String login) {
        try {
            // 根据登录名获取用户详情 https://support.metaquotes.net/zh/docs/mt5/api/webapi_main/webapi_users/webapi_user_get
            String accountUrl = "/api/user/get?login=" + login;
            String accountStr = restClient.sendGet(accountUrl);
            System.out.println(accountUrl + "：" + accountStr);
            if(!accountStr.isEmpty()) {
                JSONObject accountObj = JSONObject.parseObject(accountStr);
                String accountRetcode = accountObj.getString("retcode");
                if (accountRetcode.equals("0 Done")) {
                    System.out.println(accountObj.getString("answer"));
//                    List<String> answer = JSONArray.parseArray(accountObj.getString("answer"), String.class);
                } else System.err.println(accountStr);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 根据组名获取交易账户列表
     * @param restClient
     * @param group
     */
    private static void accountList(Mt5ConnectorUtil restClient, String group) {
        try {
            // 获取组中的客户账户的列表 https://support.metaquotes.net/zh/docs/mt5/api/webapi_main/webapi_users/webapi_user_logins
            String accountListUrl = "/api/user/logins?group=" + group;
            String accountListStr = restClient.sendGet(accountListUrl);
            System.out.println(accountListUrl + "：" + accountListStr);
            if(!accountListStr.isEmpty()) {
                JSONObject accountListObj = JSONObject.parseObject(accountListStr);
                String accountListRetcode = accountListObj.getString("retcode");
                if (accountListRetcode.equals("0 Done")) {
                    List<String> answer = JSONArray.parseArray(accountListObj.getString("answer"), String.class);
                    for (int i = 0; i < answer.size(); i++) {
                        System.out.println(answer.get(i));
                    }
                } else System.err.println(accountListStr);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 获取交易账户组
     * @param restClient
     */
    private static void accountGroup(Mt5ConnectorUtil restClient) {
        try {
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
                                System.out.println(answer.getString(i));
                                // 查询组中的账户信息
//                                account(restClient, answer.getJSONObject(i).getString("Group"));
                            }
                        } else {
                            System.err.println(groupDetailObj);
                        }
                    }
                } else System.err.println(groupTotalStr);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
