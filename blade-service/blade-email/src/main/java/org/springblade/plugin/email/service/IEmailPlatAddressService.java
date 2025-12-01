package org.springblade.plugin.email.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.core.mp.base.BaseService;
import org.springblade.plugin.email.entity.EmailPlatAddress;
import org.springblade.plugin.email.vo.EmailPlatAddressVO;

import java.util.List;

/**
 * 平台收件人配置 服务类
 *
 * @author Ricky
 * @since 2020-02-28
 */
public interface IEmailPlatAddressService extends BaseService<EmailPlatAddress> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param emailPlatAddressVO
	 * @return
	 */
	IPage<EmailPlatAddressVO> selectReceiverPage(IPage<EmailPlatAddressVO> page, EmailPlatAddressVO emailPlatAddressVO);


	/**
	 * 获发送人姓名
	 *
	 * @param receiveIds
	 * @return
	 */
	List<String> getReceiverNames(String receiveIds);


	/**
	 * 根据Id获取收件人信息
	 *
	 * @param ids
	 * @return
	 */
	List<EmailPlatAddress> getReceiverByIds(String ids);
}
