package org.springblade.plugin.email.wrapper;

import org.springblade.core.mp.support.BaseEntityWrapper;
import org.springblade.core.tool.utils.BeanUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.plugin.email.entity.EmailPlatAddress;
import org.springblade.plugin.email.vo.EmailPlatAddressVO;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 邮件收件人组配置包装类,返回视图层所需的字段
 *
 * @author Ricky
 * @since 2020-02-28
 */
public class EmailPlatAddressWrapper extends BaseEntityWrapper<EmailPlatAddress, EmailPlatAddressVO> {

    public static EmailPlatAddressWrapper build() {
        return new EmailPlatAddressWrapper();
    }

    @Override
    public EmailPlatAddressVO entityVO(EmailPlatAddress emailPlatAddress) {
        EmailPlatAddressVO platAddressVO = BeanUtil.copy(emailPlatAddress, EmailPlatAddressVO.class);
		platAddressVO.setGroupElements(Func.toStrArray(emailPlatAddress.getGroupElement()));
        return platAddressVO;
    }

	@Override
	public List<EmailPlatAddressVO> listVO(List<EmailPlatAddress> list) {
		List<EmailPlatAddressVO> collect = list.stream().map(receiver -> {
			EmailPlatAddressVO platAddressVO = BeanUtil.copy(receiver, EmailPlatAddressVO.class);
			platAddressVO.setGroupElements(Func.toStrArray(receiver.getGroupElement()));
			return platAddressVO;
		}).collect(Collectors.toList());

		return collect;
	}
}
