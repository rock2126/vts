package org.springblade.plugin.email.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.apache.ibatis.annotations.Param;
import org.springblade.plugin.email.dto.EmailTemplateQueryDTO;
import org.springblade.plugin.email.entity.EmailTemplate;
import org.springblade.plugin.email.vo.EmailTemplateVO;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.List;

/**
 * 邮件内容模版 Mapper 接口
 *
 * @author Ricky
 * @since 2020-02-24
 */
public interface EmailTemplateMapper extends BaseMapper<EmailTemplate> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param emailTemplateQueryDTO
	 * @return
	 */
	List<EmailTemplateVO> selectTemplatePage(IPage page, @Param("dto") EmailTemplateQueryDTO emailTemplateQueryDTO);

}
