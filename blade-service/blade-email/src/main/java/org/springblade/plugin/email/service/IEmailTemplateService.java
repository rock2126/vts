package org.springblade.plugin.email.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.core.mp.base.BaseService;
import org.springblade.plugin.email.dto.EmailTemplateQueryDTO;
import org.springblade.plugin.email.dto.EmailTemplateUpdateDTO;
import org.springblade.plugin.email.entity.EmailTemplate;
import org.springblade.plugin.email.vo.EmailTemplateVO;
import org.springblade.plugin.email.dto.EmailTemplateDTO;
/**
 * 邮件内容模版 服务类
 *
 * @author Ricky
 * @since 2020-02-24
 */
public interface IEmailTemplateService extends BaseService<EmailTemplate> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param emailTemplateQueryDTO
	 * @return
	 */
	IPage<EmailTemplateVO> selectTemplatePage(IPage<EmailTemplateVO> page, EmailTemplateQueryDTO emailTemplateQueryDTO);

	/**
	 * 根据Code获取模版
	 * @param code
	 * @param language
	 * @return
	 */
	EmailTemplate getTemplate(String code, String language);

	/**
	 * 新增模板
	 *
	 * @param emailTemplateDTO
	 * @return
	 */
	boolean submit(EmailTemplateDTO emailTemplateDTO);

	/**
	 * 修改模板
	 *
	 * @param emailTemplateDTO
	 * @return
	 */
	boolean updateTemplate(EmailTemplateDTO emailTemplateDTO);

	/**
	 * 删除模板
	 *
	 * @param templateIds
	 * @return
	 */
	boolean removeUser(String templateIds);

	Boolean updateSwitch(EmailTemplateUpdateDTO emailTemplateUpdateDTO);
}
