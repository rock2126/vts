package org.springblade.plugin.email.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.plugin.email.entity.EmailPlatFrom;
import org.springblade.plugin.email.vo.EmailPlatFromVO;

import java.util.List;

/**
 * 平台发件人配置 Mapper 接口
 *
 * @author Ricky
 * @since 2020-02-23
 */
public interface EmailPlatFromMapper extends BaseMapper<EmailPlatFrom> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param emailPlatFromVO
	 * @return
	 */
	List<EmailPlatFromVO> selectSenderPage(IPage page, EmailPlatFromVO emailPlatFromVO);

}
