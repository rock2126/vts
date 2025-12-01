package org.trade.mt5.utils;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.nacos.common.utils.ConcurrentHashSet;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.trade.mt5.enums.EnDealAction;
import org.trade.mt5.enums.EnDealEntry;
import org.trade.mt5.enums.EnDealReason;
import org.trade.mt5.vo.TradeAccount;
import org.trade.mt5.vo.TradeRecord;
import org.trade.mt5.vo.TreeNode;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * MT5连接器
 */
@Slf4j
public class Mt5WebApiUtil {

	/** 交易账户组 */
	@Getter
	private ConcurrentHashMap<String, Set<String>> groupInfoMap = new ConcurrentHashMap<>();
	/** 交易品种 */
	@Getter
	private ConcurrentHashSet<String> symbolPathInfoSet = new ConcurrentHashSet<>();
	/** 交易账号 */
	@Getter
	private ConcurrentHashMap<String, TradeAccount> tradeAccountInfoMap = new ConcurrentHashMap<>();

	/**
	 * 初始化 单例模式
	 * 只能建立一个链接
	 * @return
	 */
	private static volatile Mt5WebApiUtil mt5WebApi;
	public static synchronized Mt5WebApiUtil getInstance() {
		if (mt5WebApi == null)
			synchronized (Mt5WebApiUtil.class) {
				if (mt5WebApi == null)
					mt5WebApi = new Mt5WebApiUtil();
			}
		return mt5WebApi;
	}

	/**
	 * 获取交易账户详情
	 * @param mt5Connector
	 * @param login
	 * @return
	 */
	public TradeAccount accountDetail(Mt5ConnectorUtil mt5Connector, String login) {
		try {
			// 根据登录名获取用户详情 https://support.metaquotes.net/zh/docs/mt5/api/webapi_main/webapi_users/webapi_user_get
			String accountUrl = "/api/user/get?login=" + login;
			String accountStr = mt5Connector.sendGet(accountUrl);
			if(!accountStr.isEmpty()) {
				JSONObject accountObj = JSONObject.parseObject(accountStr);
				String accountRetcode = accountObj.getString("retcode");
				if (accountRetcode.equals("0 Done")) {
					JSONObject answerObj = accountObj.getJSONObject("answer");
					TradeAccount tradeAccount = formatTradeAccount(answerObj);
					return tradeAccount;
				} else log.error(accountStr);
			}
		} catch (Exception e) {
			log.error("获取交易账户详情异常", e);
		}
		return null;
	}

	/**
	 * 获取交易信息
	 * @param mt5Connector
	 * @param login
	 * @param from
	 * @param to
	 * @return
	 */
	public List<TradeRecord> dealList(Mt5ConnectorUtil mt5Connector, String login, long from, long to) {
		List<TradeRecord> tradeRecordList = new ArrayList<>();
		try {
			// 获取交易数量 https://support.metaquotes.net/zh/docs/mt5/api/webapi_main/webapi_trading/webapi_deal/webapi_deal_get_total
			String dealTotal = "/api/deal/get_total?login=" + login + "&from=" + from + "&to=" + to;
			String dealTotalStr = mt5Connector.sendGet(dealTotal);
			if(!dealTotalStr.isEmpty()) {
				JSONObject dealTotalObj = JSONObject.parseObject(dealTotalStr);
				String dealTotalRetcode = dealTotalObj.getString("retcode");
				if (dealTotalRetcode.equals("0 Done")) {
					int total = dealTotalObj.getJSONObject("answer").getInteger("total");
					String dealPageUrl = "/api/deal/get_page?login=" + login + "&offset=0&total=" + total + "&from=" + from + "&to=" + to;
					// 分页获取交易 https://support.metaquotes.net/zh/docs/mt5/api/webapi_main/webapi_trading/webapi_deal/webapi_deal_get_page
					String dealPageStr = mt5Connector.sendGet(dealPageUrl);
					if(!dealPageStr.isEmpty()) {
						JSONObject dealPageObj = JSONObject.parseObject(dealPageStr);
						String dealPageRetcode = dealPageObj.getString("retcode");
						if (dealPageRetcode.equals("0 Done")) {
							JSONArray answer = dealPageObj.getJSONArray("answer");
							for (int i = 0; i < answer.size(); i++) {
								JSONObject dealObj = answer.getJSONObject(i);
								TradeRecord tradeRecord = formatTradeRecord(dealObj);
								tradeRecordList.add(tradeRecord);
							}
						} else {
							log.error(dealPageStr);
						}
					}
				} else log.error(dealTotalStr);
			}
		} catch (Exception e) {
			log.error("获取交易信息", e);
		}
		return tradeRecordList;
	}

	/**
	 * 同步交易账户组
	 */
	public void syncGroup(Mt5ConnectorUtil mt5Connector){
		try {
			ConcurrentHashMap<String, Set<String>> accountGroupSymbolMap = new ConcurrentHashMap<>();
			// 获取组数 https://support.metaquotes.net/zh/docs/mt5/api/webapi_main/webapi_config/webapi_groups/webapi_group_total
			String groupTotal = "/api/group/total";
			String groupTotalStr = mt5Connector.sendGet(groupTotal);
			if(!groupTotalStr.isEmpty()) {
				JSONObject groupTotalObj = JSONObject.parseObject(groupTotalStr);
				String groupTotalRetcode = groupTotalObj.getString("retcode");
				if (groupTotalRetcode.equals("0 Done")) {
					int total = groupTotalObj.getJSONObject("answer").getInteger("total");

					String getGroupUrl = "/api/group/next?index=0&count=" + total;
					// 按索引获取组详情 https://support.metaquotes.net/zh/docs/mt5/api/webapi_main/webapi_config/webapi_groups/webapi_group_next
					String groupDetailStr = mt5Connector.sendGet(getGroupUrl);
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
							log.error(groupDetailObj.toJSONString());
						}
					}
				} else log.error(groupTotalStr);
			}
			groupInfoMap = accountGroupSymbolMap;
		} catch (Exception e) {
			log.error("同步交易账户组异常：", e);
		}
	}

	/**
	 * 同步交易品种
	 */
	public void syncSymbol(Mt5ConnectorUtil mt5Connector){
		try {
			ConcurrentHashSet<String> symbolPathSet = new ConcurrentHashSet<>();
			String getSymbolUrl = "/api/symbol/get?mask=*";
			// 获取交易品种详情 https://support.metaquotes.net/zh/docs/mt5/api/webapi_main/webapi_config/webapi_symbols/webapi_symbol_get
			String symbolDetailStr = mt5Connector.sendGet(getSymbolUrl);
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
			symbolPathInfoSet = symbolPathSet;
		} catch (Exception e) {
			log.error("同步交易品种异常：", e);
		}
	}

	/**
	 * 同步交易账户
	 * @param mt5Connector
	 * @param group
	 */
	public void syncTradeAccount(Mt5ConnectorUtil mt5Connector, String group){
		try {
			// 获取组中的客户账户的列表 https://support.metaquotes.net/zh/docs/mt5/api/webapi_main/webapi_users/webapi_user_logins
			String accountListUrl = "/api/user/logins?group=" + group;
			String accountListStr = mt5Connector.sendGet(accountListUrl);
			if(!accountListStr.isEmpty()) {
				JSONObject accountListObj = JSONObject.parseObject(accountListStr);
				String accountListRetcode = accountListObj.getString("retcode");
				if (accountListRetcode.equals("0 Done")) {
					List<String> answer = JSONArray.parseArray(accountListObj.getString("answer"), String.class);
					for (int i = 0; i < answer.size(); i++) {
						String login = answer.get(i);
						TradeAccount tradeAccount = Mt5WebApiUtil.getInstance().accountDetail(mt5Connector, login);
						if (tradeAccount != null) tradeAccountInfoMap.put(login, tradeAccount);
					}
				} else log.error(accountListStr);
			}
		} catch (Exception e) {
			log.error("同步交易账户异常：", e);
		}
	}

	/**
	 * 树结构
	 * @param top
	 * @param paths
	 * @return
	 */
	public TreeNode convertPathsToTree(String top, Set<String> paths) {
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
	 * 转换交易账号
	 * @param accountObj
	 * @return
	 */
	private TradeAccount formatTradeAccount(JSONObject accountObj) {
		if (accountObj.size() > 0) {
			TradeAccount tradeAccount = new TradeAccount();
			tradeAccount.setLogin(accountObj.getLong("Login"));
			tradeAccount.setGroup(accountObj.getString("Group"));
			tradeAccount.setRegistration(accountObj.getLong("Registration"));
			tradeAccount.setLastAccess(accountObj.getLong("LastAccess"));
			tradeAccount.setLastIP(accountObj.getString("LastIP"));
			tradeAccount.setName(accountObj.getString("Name"));
			tradeAccount.setFirstName(accountObj.getString("FirstName"));
			tradeAccount.setLastName(accountObj.getString("LastName"));
			tradeAccount.setMiddleName(accountObj.getString("MiddleName"));
			tradeAccount.setCountry(accountObj.getString("Country"));
			tradeAccount.setCity(accountObj.getString("City"));
			tradeAccount.setState(accountObj.getString("State"));
			tradeAccount.setAddress(accountObj.getString("Address"));
			tradeAccount.setPhone(accountObj.getString("Phone"));
			tradeAccount.setEmail(accountObj.getString("Email"));
			tradeAccount.setIdCard(accountObj.getString("ID"));
			tradeAccount.setStatus(accountObj.getString("Status"));
			tradeAccount.setBalance(accountObj.getBigDecimal("Balance"));
			tradeAccount.setMqid(accountObj.getString("MQID"));
			return tradeAccount;
		}
		return null;
	}

	/**
	 * 转换交易记录
	 * @param dealObj
	 * @return
	 */
	private TradeRecord formatTradeRecord(JSONObject dealObj) {
		if (dealObj.size() > 0) {
			TradeRecord tradeRecord = new TradeRecord();
			tradeRecord.setDeal(dealObj.getString("Deal"));
			tradeRecord.setExternalID(dealObj.getString("ExternalID"));
			tradeRecord.setLogin(dealObj.getLong("Login"));
			tradeRecord.setOrder(dealObj.getLong("Order"));
			tradeRecord.setAction(EnDealAction.fromValue(dealObj.getInteger("Action")));
			tradeRecord.setEntry(EnDealEntry.fromValue(dealObj.getInteger("Entry")));
			tradeRecord.setDigits(dealObj.getInteger("Digits"));
			tradeRecord.setDigitsCurrency(dealObj.getInteger("DigitsCurrency"));
			tradeRecord.setContractSize(dealObj.getBigDecimal("ContractSize"));
			tradeRecord.setTime(dealObj.getLong("Time"));
			tradeRecord.setSymbol(dealObj.getString("Symbol"));
			tradeRecord.setPrice(dealObj.getBigDecimal("Price"));
			tradeRecord.setPriceSL(dealObj.getBigDecimal("PriceSL"));
			tradeRecord.setPriceTP(dealObj.getBigDecimal("PriceTP"));
			tradeRecord.setVolume(dealObj.getInteger("Volume"));
			tradeRecord.setProfit(dealObj.getBigDecimal("Profit"));
			tradeRecord.setValue(dealObj.getBigDecimal("Value"));
			tradeRecord.setStorage(dealObj.getBigDecimal("Storage"));
			tradeRecord.setCommission(dealObj.getBigDecimal("Commission"));
			tradeRecord.setRateProfit(dealObj.getBigDecimal("RateProfit"));
			tradeRecord.setRateMargin(dealObj.getBigDecimal("RateMargin"));
			tradeRecord.setPositionID(dealObj.getLong("PositionID"));
			tradeRecord.setPricePosition(dealObj.getBigDecimal("PricePosition"));
			tradeRecord.setVolumeClosed(dealObj.getInteger("VolumeClosed"));
			tradeRecord.setTickValue(dealObj.getBigDecimal("TickValue"));
			tradeRecord.setTickSize(dealObj.getBigDecimal("TickSize"));
			tradeRecord.setTimeMsc(dealObj.getLong("TimeMsc"));
			tradeRecord.setReason(EnDealReason.fromValue(dealObj.getInteger("Reason")));
			return tradeRecord;
		}
		return null;
	}

	/**
	 * Path路径地址
	 * @param parts
	 * @param endIndex
	 * @return
	 */
	private String buildPath(String[] parts, int endIndex) {
		StringBuilder path = new StringBuilder();
		for (int i = 0; i <= endIndex; i++) {
			if (parts[i].isEmpty()) continue;
			if (i != 0) path.append("\\");
			path.append(parts[i]);
		}
		return path.toString();
	}

}
