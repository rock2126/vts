package org.springblade.plugin.email.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.core.mp.base.BaseService;
import org.springblade.plugin.email.entity.EmailPlatFrom;
import org.springblade.plugin.email.vo.EmailPlatFromVO;

/**
 * 平台发件人配置 服务类
 *
 * @author Ricky
 * @since 2020-02-23
 */
public interface IEmailPlatFromService extends BaseService<EmailPlatFrom> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param emailPlatFromVO
	 * @return
	 */
	IPage<EmailPlatFromVO> selectSenderPage(IPage<EmailPlatFromVO> page, EmailPlatFromVO emailPlatFromVO);

	/**
	 * 启动配置
	 *
	 * @param id
	 * @return
	 */
	boolean enable(Long id);

	/**
	 * 按租户获取启用发件人配置信息
	 *
	 * @param tenantId
	 * @return
	 */
	EmailPlatFrom getPlatFromByTenantId(String tenantId);
}
