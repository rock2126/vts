package org.springblade.plugin.email.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.springblade.core.mp.base.BaseServiceImpl;
import org.springblade.plugin.email.entity.EmailPlatFrom;
import org.springblade.plugin.email.enums.EnableStatusEnum;
import org.springblade.plugin.email.mapper.EmailPlatFromMapper;
import org.springblade.plugin.email.service.IEmailPlatFromService;
import org.springblade.plugin.email.vo.EmailPlatFromVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 平台发件人配置 服务实现类
 *
 * @author Ricky
 * @since 2020-02-23
 */
@Service
public class EmailPlatFromServiceImpl extends BaseServiceImpl<EmailPlatFromMapper, EmailPlatFrom> implements
	IEmailPlatFromService {

	@Override
	public IPage<EmailPlatFromVO> selectSenderPage(IPage<EmailPlatFromVO> page, EmailPlatFromVO emailPlatFromVO) {
		return page.setRecords(baseMapper.selectSenderPage(page, emailPlatFromVO));
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public boolean enable(Long id) {
		// 先禁用
		boolean temp1 = this.update(Wrappers.<EmailPlatFrom>update().lambda().set(EmailPlatFrom::getStatus, EnableStatusEnum.DISABLE.getNum()));
		// 在启用
		boolean temp2 = this.update(
			Wrappers.<EmailPlatFrom>update().lambda().set(EmailPlatFrom::getStatus, EnableStatusEnum.ENABLE.getNum()).eq(
				EmailPlatFrom::getId, id));
		return temp1 && temp2;
	}

	@Override
	public EmailPlatFrom getPlatFromByTenantId(String tenantId) {
		EmailPlatFrom emailPlatFrom = baseMapper.selectOne(Wrappers.<EmailPlatFrom>query().lambda()
			.eq(EmailPlatFrom::getStatus, EnableStatusEnum.ENABLE.getNum())
			.eq(EmailPlatFrom::getTenantId, tenantId));
		return emailPlatFrom;
	}

}
