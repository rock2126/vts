package org.springblade.plugin.email.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.core.mp.base.BaseServiceImpl;
import org.springblade.plugin.email.entity.EmailStrategy;
import org.springblade.plugin.email.mapper.EmailStrategyMapper;
import org.springblade.plugin.email.service.IEmailStrategyService;
import org.springblade.plugin.email.vo.EmailStrategyVO;
import org.springframework.stereotype.Service;

/**
 * 邮件发送策略 服务实现类
 *
 * @author Ricky
 * @since 2020-02-28
 */
@Service
public class EmailStrategyServiceImpl extends BaseServiceImpl<EmailStrategyMapper, EmailStrategy> implements
	IEmailStrategyService {

	@Override
	public IPage<EmailStrategyVO> selectStrategyPage(IPage<EmailStrategyVO> page, EmailStrategyVO strategyVO) {
		return page.setRecords(baseMapper.selectStrategyPage(page, strategyVO));
	}

}
