package org.trade.operation.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import org.trade.operation.vo.*;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 统计交易 service
 */
public interface ITradingService {

	/**
	 * 产品交易排行
	 * @return
	 */
	List<StatSymbolVO> findTrading(Map map);

	/**
	 * 查询产品盈利排行
	 * @return
	 */
	List<StatProfitVO> findProfit(Map map);

	/**
	 * 查询产品亏损排行
	 * @return
	 */
	List<StatProfitVO> findLoss(Map map);

	/**
	 * 分页查询 用户交易排行
	 * @return
	 */
	IPage<StatUserTradingVO> findUserTradingByPage(IPage<StatUserTradingVO> page, Map map);

	/**
	 * 查询所有 用户交易排行
	 * @param map
	 * @return
	 */
	List<StatUserTradingVO> findAllUserTrading(Map map);


	/**
	 * 分页查询用户留存率
	 * @param page
	 * @param map
	 * @return
	 */
	IPage<Map>  findUserRetentionByPage(IPage<Map> page, Map map);

	/**
	 * 按月分页查询用户留存率
	 * @param page
	 * @param map
	 * @return
	 */
	IPage<Map> findUserRetentionByPageMonth(IPage<Map> page, Map map);


	/**
	 * 分页查询渠道报表
	 * @param page
	 * @param map
	 * @return
	 */
	IPage<StatChannelVO>  findChannelByPage(IPage<StatChannelVO> page, Map map);

	/**
	 * 头寸管理
	 * @return
	 */
	List<StatMoneyPositionVO>  findMoneyPosition(String symbol);

	/**
	 * 统计客户数据
	 * @param page
	 * @param map
	 * @return
	 */
	IPage<StatAccountVO>  findStatAccount(IPage<StatAccountVO> page, Map map);

	/**
	 * 统计首A用户明细
	 * @param page
	 * @param map
	 * @return
	 */
	IPage<StatFristAUserVO>  findFristAUser(IPage<StatFristAUserVO> page, Map map);

	/**
	 *  查询CRM首页资金统计
	 * @param map
	 * @return
	 */
	StatCrmMoneyVO findCrmMoney(Map map);

	/**
	 *  查询CRM首页品种交易额
	 * @param map
	 * @return
	 */
	List<Map> findGMV(Map map);

	/**
	 * 查询平台结算资金
	 * @return
	 */
	List<StatCloseMoneyVO> findCloseMoney(Date startTime, int size);

	/**
	 * 查询crm首页交易数据开产量
	 * @param startTime
	 * @param size
	 * @return
	 */
	List<StatCrmTradingVO> findCrmTrading(Date startTime, int size);

	/**
	 * 查询crm首页 运营数据
	 * @param startTime
	 * @param size
	 * @return
	 */
	List<StatCrmMoneyLineVO> findCrmMoneyLineVO(Date startTime, int size);

	/**
	 * 分页查询渠道用户列表
	 * @param page
	 * @param map
	 * @return
	 */
	IPage<ChannelUserVO>  findChannelUser(IPage<ChannelUserVO> page, Map map);

	/**
	 * 查询所有用户余额
	 * @return
	 */
	BigDecimal findStatAllMoney();

	/**
	 * 查询所有保证金
	 * @return
	 */
	BigDecimal findStatAllOrderMargin();

	/**
	 * 查询所有用户渠道
	 * @return
	 */
	List<StatCrmClientGroup> findAllClientGroup();

	void activeUserReportJob(String param);


}
