package org.springblade.plugin.email.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.core.mp.base.BaseServiceImpl;
import org.springblade.core.tool.utils.Func;
import org.springblade.plugin.email.entity.EmailPlatAddress;
import org.springblade.plugin.email.mapper.EmailPlatAddressMapper;
import org.springblade.plugin.email.service.IEmailPlatAddressService;
import org.springblade.plugin.email.vo.EmailPlatAddressVO;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 平台收件人配置 服务实现类
 *
 * @author Ricky
 * @since 2020-02-28
 */
@Service
public class EmailPlatAddressServiceImpl extends BaseServiceImpl<EmailPlatAddressMapper, EmailPlatAddress> implements
	IEmailPlatAddressService {

	@Override
	public IPage<EmailPlatAddressVO> selectReceiverPage(IPage<EmailPlatAddressVO> page, EmailPlatAddressVO emailPlatAddressVO) {
		return page.setRecords(baseMapper.selectReceiverPage(page, emailPlatAddressVO));
	}

	@Override
	public List<String> getReceiverNames(String receiveIds) {
		return baseMapper.getReceiverNames(Func.toLongArray(receiveIds));
	}

	@Override
	public List<EmailPlatAddress> getReceiverByIds(String ids) {
		return baseMapper.getReceiverByIds(Func.toLongArray(ids));
	}

}
