package org.trade.operation.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import org.apache.ibatis.annotations.Param;
import org.trade.operation.vo.*;

import java.util.List;
import java.util.Map;

public interface IClientService {

	/**
	 * 根据用户id查询客户信息
	 * @param clientId
	 * @return
	 */
	UserClientInfoVO findClient(String clientId);

	/**
	 * 查询账号信息
	 * @param map
	 * @return
	 */
	List<StatAccountVO> findAccount(Map map);

	/**
	 * 查询账号用户信息
	 * @param map
	 * @return
	 */
	IPage<StatUserAccountVO> findUserAccount(IPage<StatUserAccountVO> page, Map map);

	/**
	 * 统计用户时间段的交易次数
	 * @param clientId
	 * @return
	 */
	UserDealHourVO userDealHour(String clientId);

	/**
	 * 查询客户的交易品种次数
	 * @param map
	 * @return
	 */
	List<Map> findOrderBySymbol(Map map);

	/**
	 * 查询每一笔交易的时间间隔
	 * @param map
	 * @return
	 */
	AccountCloseMinisVO findOrderCloseMinis(Map map);

	/**
	 * 分页查询用户入金情况
	 * @param page
	 * @param map
	 * @return
	 */
	IPage<UserIncominInfo> findUserIncoinInfo(IPage<UserIncominInfo> page, Map map);
}
