package org.trade.mt5.example;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import org.trade.mt5.utils.Mt5ConnectorUtil;


public class Mt5OrderExample {

    //+------------------------------------------------------------------+
    //| Call authentication function                                     |
    //+------------------------------------------------------------------+
    public static void main(String[] args) {
        Mt5ConnectorUtil restClient = new Mt5ConnectorUtil();
        restClient.initConnection("8.208.99.4:443");
        if(restClient.sendAuth("1030","Aa123123!","484","WebManager")) {
            System.out.println("auth success");

            // 获取未结订单（委托单：未成交）
//            orderUnfinished(restClient, "60316650");
            // 获取已关闭订单（委托单：已成交）
//            orderClose(restClient, "60316650");
            // 获取交易信息（成交记录、结余单）
            dealList(restClient, "60316650", 1745840399L, 1745840399L);
            // 获取持仓信息（持仓单）
//            positionList(restClient, "60316650");

        } else
            System.out.println("auth failed");
    }

    /**
     * 获取未结订单
     * @param restClient
     * @param login
     */
    private static void orderUnfinished(Mt5ConnectorUtil restClient, String login) {
        try {
            // 获取未结订单数 https://support.metaquotes.net/zh/docs/mt5/api/webapi_main/webapi_trading/webapi_orders/webapi_order_get_total
            String orderTotal = "/api/order/get_total?login=" + login;
            String orderTotalStr = restClient.sendGet(orderTotal);
            System.out.println(orderTotal + "：" + orderTotalStr);
            if(!orderTotalStr.isEmpty()) {
                JSONObject orderTotalObj = JSONObject.parseObject(orderTotalStr);
                String orderTotalRetcode = orderTotalObj.getString("retcode");
                if (orderTotalRetcode.equals("0 Done")) {
                    int total = orderTotalObj.getJSONObject("answer").getInteger("total");
                    String orderPageUrl = "/api/order/get_page?login=" + login + "&offset=0&total=" + total;
                    // 分页获取未结订单 https://support.metaquotes.net/zh/docs/mt5/api/webapi_main/webapi_trading/webapi_orders/webapi_order_get_page
                    String orderPageStr = restClient.sendGet(orderPageUrl);
                    if(!orderPageStr.isEmpty()) {
                        JSONObject orderPageObj = JSONObject.parseObject(orderPageStr);
                        String orderPageRetcode = orderPageObj.getString("retcode");
                        if (orderPageRetcode.equals("0 Done")) {
                            JSONArray answer = orderPageObj.getJSONArray("answer");
                            for (int i = 0; i < answer.size(); i++) {
                                System.out.println(answer.get(i));
                            }
                        } else {
                            System.err.println(orderPageStr);
                        }
                    }
                } else System.err.println(orderTotalStr);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 获取已关闭订单
     * @param restClient
     * @param login
     */
    private static void orderClose(Mt5ConnectorUtil restClient, String login) {
        try {
            // 获取已关闭订单的数量 https://support.metaquotes.net/zh/docs/mt5/api/webapi_main/webapi_trading/webapi_orders/webapi_history_get_total
            String orderTotal = "/api/history/get_total?login=" + login;
            String orderTotalStr = restClient.sendGet(orderTotal);
            System.out.println(orderTotal + "：" + orderTotalStr);
            if(!orderTotalStr.isEmpty()) {
                JSONObject orderTotalObj = JSONObject.parseObject(orderTotalStr);
                String orderTotalRetcode = orderTotalObj.getString("retcode");
                if (orderTotalRetcode.equals("0 Done")) {
                    int total = orderTotalObj.getJSONObject("answer").getInteger("total");
                    String orderPageUrl = "/api/history/get_page?login=" + login + "&offset=0&total=" + total;
                    // 分页获取已关闭订单 https://support.metaquotes.net/zh/docs/mt5/api/webapi_main/webapi_trading/webapi_orders/webapi_order_get_page
                    String orderPageStr = restClient.sendGet(orderPageUrl);
                    if(!orderPageStr.isEmpty()) {
                        JSONObject orderPageObj = JSONObject.parseObject(orderPageStr);
                        String orderPageRetcode = orderPageObj.getString("retcode");
                        if (orderPageRetcode.equals("0 Done")) {
                            JSONArray answer = orderPageObj.getJSONArray("answer");
                            for (int i = 0; i < answer.size(); i++) {
                                System.out.println(answer.get(i));
                            }
                        } else {
                            System.err.println(orderPageStr);
                        }
                    }
                } else System.err.println(orderTotalStr);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

	/**
	 * 获取交易信息
	 * @param restClient
	 * @param login
	 * @param startTime
	 * @param endTime
	 */
	private static void dealList(Mt5ConnectorUtil restClient, String login, Long startTime, Long endTime) {
        try {
			// 获取交易数量 https://support.metaquotes.net/zh/docs/mt5/api/webapi_main/webapi_trading/webapi_deal/webapi_deal_get_total
            String dealTotal = "/api/deal/get_total?login=" + login + "&from=" + startTime + "&to=" + endTime;
            String dealTotalStr = restClient.sendGet(dealTotal);
            System.out.println(dealTotal + "：" + dealTotalStr);
            if(!dealTotalStr.isEmpty()) {
                JSONObject dealTotalObj = JSONObject.parseObject(dealTotalStr);
                String dealTotalRetcode = dealTotalObj.getString("retcode");
                if (dealTotalRetcode.equals("0 Done")) {
                    int total = dealTotalObj.getJSONObject("answer").getInteger("total");
                    String dealPageUrl = "/api/deal/get_page?login=" + login + "&offset=0&total=" + total + "&from=" + startTime + "&to=" + endTime;
					// 分页获取交易 https://support.metaquotes.net/zh/docs/mt5/api/webapi_main/webapi_trading/webapi_deal/webapi_deal_get_page
                    String dealPageStr = restClient.sendGet(dealPageUrl);
                    if(!dealPageStr.isEmpty()) {
                        JSONObject dealPageObj = JSONObject.parseObject(dealPageStr);
                        String dealPageRetcode = dealPageObj.getString("retcode");
                        if (dealPageRetcode.equals("0 Done")) {
                            JSONArray answer = dealPageObj.getJSONArray("answer");
                            for (int i = 0; i < answer.size(); i++) {
                                System.out.println(answer.get(i));
                            }
                        } else {
                            System.err.println(dealPageStr);
                        }
                    }
                } else System.err.println(dealTotalStr);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 获取持仓信息
     * @param restClient
     * @param login
     */
    private static void positionList(Mt5ConnectorUtil restClient, String login) {
        try {
            // 获取持仓数量 https://support.metaquotes.net/zh/docs/mt5/api/webapi_main/webapi_trading/webapi_positions/webapi_position_get_total
            String positionTotal = "/api/position/get_total?login=" + login;
            String positionTotalStr = restClient.sendGet(positionTotal);
            System.out.println(positionTotal + "：" + positionTotalStr);
            if(!positionTotalStr.isEmpty()) {
                JSONObject positionTotalObj = JSONObject.parseObject(positionTotalStr);
                String positionTotalRetcode = positionTotalObj.getString("retcode");
                if (positionTotalRetcode.equals("0 Done")) {
                    int total = positionTotalObj.getJSONObject("answer").getInteger("total");
                    String positionPageUrl = "/api/position/get_page?login=" + login + "&offset=0&total=" + total;
                    // 分页获取持仓 https://support.metaquotes.net/zh/docs/mt5/api/webapi_main/webapi_trading/webapi_positions/webapi_position_get_page
                    String positionPageStr = restClient.sendGet(positionPageUrl);
                    if(!positionPageStr.isEmpty()) {
                        JSONObject positionPageObj = JSONObject.parseObject(positionPageStr);
                        String positionPageRetcode = positionPageObj.getString("retcode");
                        if (positionPageRetcode.equals("0 Done")) {
                            JSONArray answer = positionPageObj.getJSONArray("answer");
                            for (int i = 0; i < answer.size(); i++) {
                                System.out.println(answer.get(i));
                            }
                        } else {
                            System.err.println(positionPageStr);
                        }
                    }
                } else System.err.println(positionTotalStr);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
