package org.trade.mt5.service.impl;

import org.trade.mt5.service.IMt5ApiService;
import org.trade.mt5.utils.Mt5ConnectorUtil;
import org.trade.mt5.utils.Mt5WebApiUtil;
import org.trade.mt5.vo.TradeAccount;
import org.trade.mt5.vo.TradeRecord;
import org.trade.mt5.vo.TreeNode;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * MT5 API 服务实现类
 */
@Service
public class Mt5ApiServiceImpl implements IMt5ApiService {

	/**
	 * 交易账户组树
	 * @return
	 */
	@Override
	public List<TreeNode> groupTree() {
		TreeNode treeNode = Mt5WebApiUtil.getInstance().convertPathsToTree("Group", Mt5WebApiUtil.getInstance().getGroupInfoMap().keySet());
		return treeNode.getChildren();
	}

	/**
	 * 根据交易账户组查询交易品种树
	 * @param groupPath
	 * @return
	 */
	@Override
	public TreeNode symbolTree(String groupPath) {
		Set<String> symbols = Mt5WebApiUtil.getInstance().getGroupInfoMap().get(groupPath);
		if (symbols != null) {
			Set<String> groupSymbolPathSet = new HashSet<>();
			for (String symbol : symbols) {
				// 匹配交易品种
				for (String symbolPath : Mt5WebApiUtil.getInstance().getSymbolPathInfoSet()) {
					if (symbolPath.matches(symbol.replace("\\", "\\\\").replace("*", "[^/]*"))) {
						groupSymbolPathSet.add(symbolPath);
					}
				}
			}
			TreeNode groupSymbolTreeNode = Mt5WebApiUtil.getInstance().convertPathsToTree("Symbol", groupSymbolPathSet);
			return groupSymbolTreeNode;
		}
		return null;
	}

	/**
	 * 交易账户列表
	 * @return
	 */
	@Override
	public List<String> tradeAccountList() {
		Enumeration<String> keys = Mt5WebApiUtil.getInstance().getTradeAccountInfoMap().keys();
		return Collections.list(keys);
	}

	/**
	 * 查询交易账户(缓存中获取)
	 * @param login
	 * @return
	 */
	@Override
	public TradeAccount getTradeAccount(String login) {
		return Mt5WebApiUtil.getInstance().getTradeAccountInfoMap().get(login);
	}

	/**
	 * 同步查询交易账户
	 * @return
	 */
	@Override
	public TradeAccount syncTradeAccount(String login) {
		Mt5ConnectorUtil mt5Connector = Mt5ConnectorUtil.getMt5Connector();
		TradeAccount tradeAccount = Mt5WebApiUtil.getInstance().accountDetail(mt5Connector, login);
		if (tradeAccount != null) Mt5WebApiUtil.getInstance().getTradeAccountInfoMap().put(login, tradeAccount);
		return tradeAccount;
	}

	/**
	 * 根据时间段查询交易记录
	 * @param from
	 * @param to
	 * @return
	 */
	@Override
	public List<TradeRecord> tradeRecords(String login, long from, long to) {
		Mt5ConnectorUtil mt5Connector = Mt5ConnectorUtil.getMt5Connector();
		List<TradeRecord> tradeRecordList = Mt5WebApiUtil.getInstance().dealList(mt5Connector, login, from, to);
		return tradeRecordList;
	}
}
