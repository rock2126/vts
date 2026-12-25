package org.trade.operation.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import org.apache.ibatis.annotations.Param;
import org.trade.operation.vo.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface TradingMapper {

	/**
	 *  查询 产品交易排行
	 * @return
	 */
	List<StatSymbolVO> findTrading(Map map);


	/**
	 * 查询 产品盈利排行
	 * @param map
	 * @return
	 */
	List<StatProfitVO> findProfit(Map map);

	/**
	 * 查询 产品亏损排行
	 * @param map
	 * @return
	 */
	List<StatProfitVO> findLoss(Map map);

	/**
	 * 查询 用户交易排行
	 * @param map
	 * @return
	 */
	List<StatUserTradingVO> findUserTradingByPage(@Param("page") IPage page,@Param("map") Map map);

	/**
	 * 查询用户留存率
	 * @param page
	 * @param map
	 * @return
	 */
	List<Map> findUserRetentionByPage(@Param("page") IPage page,@Param("map") Map map);

	/**
	 * 按月查询用户留存率
	 * @param page
	 * @param map
	 * @return
	 */
	List<Map> findUserRetentionByPageMonth(@Param("page") IPage page,@Param("map") Map map);

	/**
	 * 查询渠道报表
	 * @param page
	 * @param map
	 * @return
	 */
	List<StatChannelVO> findChannelByPage(@Param("page") IPage page, @Param("map") Map map);

	/**
	 * 头寸管理
	 * @return
	 */
	List<StatMoneyPositionVO> findMoneyPosition(@Param("symbol") String symbol);

	/**
	 * 统计账号数据
	 * @param page
	 * @param map
	 * @return
	 */
	List<StatAccountVO> findStatAccount(@Param("page") IPage page, @Param("map") Map map);

	/**
	 * 首A用户统计
	 * @param page
	 * @param map
	 * @return
	 */
	List<StatFristAUserVO> fristAUser(@Param("page") IPage page, @Param("map") Map map);

	/**
	 *  查询CRM首页资金统计
	 * @param map
	 * @return
	 */
	StatCrmMoneyVO findCrmMoney(@Param("map") Map map);

	/**
	 *  查询CRM首页品种交易额
	 * @param map
	 * @return
	 */
	List<Map> findGMV(@Param("map") Map map);

	/**
	 * 查询平台结算资金
	 * @return
	 */
	List<StatCloseMoneyVO> findCloseMoney(@Param("map") Map map);

	/**
	 * 按日期查询平台开仓量、平仓量
	 * @return
	 */
	List<Map> findTotalOpenCloseVolme(@Param("map") Map map);


	/**
	 * 按日期查询平台交易量
	 * @return
	 */
	List<Map> findTotalVolume(@Param("map") Map map);

	/**
	 * 按天查询平台注册用户用户数
	 * @param map
	 * @return
	 */
	List<Map> findTotalRegUser(@Param("map") Map map);

	/**
	 * 按日查询平台交易活跃
	 * @param map
	 * @return
	 */
	List<Map> findTotalActiveUser(@Param("map") Map map);

	/**
	 * 按日查询平台入金人数
	 * @param map
	 * @return
	 */
	List<Map> findTotalDepositUserCount(@Param("map") Map map);

	/**
	 * 按日查询平台登录活跃人数（基于 blade_user.last_login_time 聚合，与 findCrmMoney/StatUserMapper 口径一致；
	 * 历史每日快照持久化在 operation_stat_user.active_user）
	 * @param map
	 * @return
	 */
	List<Map> findTotalLoginUserCount(@Param("map") Map map);

	/**
	 * 查询渠道用户
	 * @param page
	 * @param map
	 * @return
	 */
	List<ChannelUserVO> findChannelUser(@Param("page") IPage page, @Param("map") Map map);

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
}
