package org.trade.operation.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import org.apache.ibatis.annotations.Param;
import org.trade.operation.vo.StatUserAccountVO;
import org.trade.operation.vo.UserClientInfoVO;
import org.trade.operation.vo.UserIncominInfo;

import java.util.List;
import java.util.Map;

public interface ClientMapper {

	/**
	 * 根据用户id查询用户信息
	 * @param clientId
	 * @return
	 */
	UserClientInfoVO findClient(@Param("clientId") String clientId);

	/**
	 * 查询客户的交易时间段
	 * @param clientId
	 * @return
	 */
	List<Map> userDealHour(@Param("clientId") String clientId);

	/**
	 * 统计账号用户数据
	 * @param page
	 * @param map
	 * @return
	 */
	List<StatUserAccountVO> findUserAccount(@Param("page") IPage<StatUserAccountVO> page, @Param("map") Map map);

	/**
	 * 查询客户的交易品种次数
	 * @param map
	 * @return
	 */
	List<Map> findOrderBySymbol(@Param("map") Map map);

	/**
	 * 查询每一笔交易的时间间隔
	 * @param map
	 * @return
	 */
	List<Integer> findOrderCloseMinis(@Param("map") Map map);

	/**
	 * 查询入金明细
	 * @param map
	 * @return
	 */
	List<UserIncominInfo> findUserIncoinInfo( @Param("page") IPage<UserIncominInfo> page, @Param("map") Map map);


}
