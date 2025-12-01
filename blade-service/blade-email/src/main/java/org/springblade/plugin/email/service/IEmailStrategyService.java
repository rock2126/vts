package org.springblade.plugin.email.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.core.mp.base.BaseService;
import org.springblade.plugin.email.entity.EmailStrategy;
import org.springblade.plugin.email.vo.EmailStrategyVO;

/**
 * 邮件发送策略 服务类
 *
 * @author Ricky
 * @since 2020-02-28
 */
public interface IEmailStrategyService extends BaseService<EmailStrategy> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param strategyVO
	 * @return
	 */
	IPage<EmailStrategyVO> selectStrategyPage(IPage<EmailStrategyVO> page, EmailStrategyVO strategyVO);

}
