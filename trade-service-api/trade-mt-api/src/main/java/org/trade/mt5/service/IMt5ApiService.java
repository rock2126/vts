package org.trade.mt5.service;

import org.trade.mt5.vo.TradeAccount;
import org.trade.mt5.vo.TradeRecord;
import org.trade.mt5.vo.TreeNode;

import java.util.List;

/**
 * MT5 API 服务类
 */
public interface IMt5ApiService {


	/**
	 * 交易账户组树
	 * @return
	 */
	List<TreeNode> groupTree();

	/**
	 * 根据交易账户组查询交易品种树
	 * @param groupPath
	 * @return
	 */
	TreeNode symbolTree(String groupPath);

	/**
	 * 交易账户列表
	 * @return
	 */
	List<String> tradeAccountList();

	/**
	 * 查询交易账户
	 * @return
	 */
	TradeAccount getTradeAccount(String login);

	/**
	 * 同步查询交易账户
	 * @return
	 */
	TradeAccount syncTradeAccount(String login);

	/**
	 * 根据时间段查询交易记录
	 * @param from
	 * @param to
	 * @return
	 */
	List<TradeRecord> tradeRecords(String login, long from, long to);
}
