
package org.trade.agent.mapper;

import org.trade.agent.dto.UsersDTO;
import org.trade.agent.entity.UserStatisticsEntity;
import org.trade.agent.vo.AgentCommissionRecordsVO;
import org.trade.agent.vo.UserStatisticsVO;
import org.trade.agent.excel.UserStatisticsExcel;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

/**
 * 用户交易统计表 Mapper 接口
 *
 * @author BladeX
 * @since 2025-04-09
 */
public interface UserStatisticsMapper extends BaseMapper<UserStatisticsEntity> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param userStatistics
	 * @return
	 */
	List<UserStatisticsVO> selectUserStatisticsPage(IPage page, UserStatisticsVO userStatistics);


	/**
	 * 获取导出数据
	 *
	 * @param queryWrapper
	 * @return
	 */
	List<UserStatisticsExcel> exportUserStatistics(@Param("ew") Wrapper<UserStatisticsEntity> queryWrapper);


	/**
	 * 代理客户数
	 * @param usersDTO
	 * @return
	 */
    Long numberOfCustomers(@Param("dto") UsersDTO usersDTO);
}
