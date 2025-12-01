package org.springblade.plugin.email.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.plugin.email.entity.EmailPlatAddress;
import org.springblade.plugin.email.vo.EmailPlatAddressVO;

import java.util.List;

/**
 * 平台收件人配置 Mapper 接口
 *
 * @author Ricky
 * @since 2020-02-28
 */
public interface EmailPlatAddressMapper extends BaseMapper<EmailPlatAddress> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param emailPlatAddressVO
	 * @return
	 */
	List<EmailPlatAddressVO> selectReceiverPage(IPage page, EmailPlatAddressVO emailPlatAddressVO);


	/**
	 * 获发送人姓名
	 *
	 * @param ids
	 * @return
	 */
	List<String> getReceiverNames(Long[] ids);


	/**
	 * 根据Id获取收件人信息
	 *
	 * @param ids
	 * @return
	 */
	List<EmailPlatAddress> getReceiverByIds(Long[] ids);
}
