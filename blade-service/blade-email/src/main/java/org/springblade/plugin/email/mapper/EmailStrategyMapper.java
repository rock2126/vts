package org.springblade.plugin.email.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.plugin.email.entity.EmailStrategy;
import org.springblade.plugin.email.vo.EmailStrategyVO;

import java.util.List;

/**
 * 邮件发送策略 Mapper 接口
 *
 * @author Ricky
 * @since 2020-02-28
 */
public interface EmailStrategyMapper extends BaseMapper<EmailStrategy> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param strategyVO
	 * @return
	 */
	List<EmailStrategyVO> selectStrategyPage(IPage page, EmailStrategyVO strategyVO);

	/**
	 * 按策略Code查询
	 *
	 * @param code
	 * @return
	 */
	EmailStrategy selectByCode(String code);
}
