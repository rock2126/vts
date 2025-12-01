
package org.springblade.plugin.email.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.core.mp.base.BaseServiceImpl;
import org.springblade.plugin.email.dto.EmailChannelAddDTO;
import org.springblade.plugin.email.dto.EmailChannelDTO;
import org.springblade.plugin.email.dto.EmailChannelUpdateDTO;
import org.springblade.plugin.email.entity.EmailChannel;
import org.springblade.plugin.email.enums.StatusTypeEnum;
import org.springblade.plugin.email.mapper.EmailChannelMapper;
import org.springblade.plugin.email.service.IEmailChannelService;
import org.springblade.plugin.email.vo.EmailChannelVO;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EmailChannelServiceImpl extends BaseServiceImpl<EmailChannelMapper, EmailChannel> implements IEmailChannelService {


	@Override
	public Boolean saveOrUpdate(EmailChannelAddDTO emailChannelAddDTO) {
		EmailChannel emailChannel = new EmailChannel();
		BeanUtils.copyProperties(emailChannelAddDTO, emailChannel);
		return saveOrUpdate(emailChannel);
	}

	@Override
	public IPage<EmailChannelVO> selectEmailChannelPage(IPage<EmailChannelVO> page, EmailChannelDTO emailSendRecordDTO) {
		return page.setRecords(baseMapper.selectEmailChannelPage(page, emailSendRecordDTO));
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public Boolean updateStatus(EmailChannelUpdateDTO emailChannelUpdateDTO) {
		// 获取当前更新的通道
		EmailChannel emailChannel = super.getById(emailChannelUpdateDTO.getId());
		// 如果要启用
		if (emailChannelUpdateDTO.getStatus().equals(StatusTypeEnum.ENABLE)) {
			// 先停用其他启用的通道
			baseMapper.updateStatusToDisabled(emailChannel.getId());
		}
		// 更新当前通道的状态
		emailChannel.setStatus(emailChannelUpdateDTO.getStatus().getStatus());
		baseMapper.updateById(emailChannel);
		return Boolean.TRUE;
	}
}
