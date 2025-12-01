package org.springblade.plugin.email.wrapper;

import org.springblade.core.mp.support.BaseEntityWrapper;
import org.springblade.core.tool.utils.BeanUtil;
import org.springblade.plugin.email.entity.EmailPlatFrom;
import org.springblade.plugin.email.vo.EmailPlatFromVO;
import org.springblade.system.cache.DictCache;
import org.springblade.system.constant.DictConstant;

/**
 * @author Ricky
 * @description 发送信息配置包装类,返回视图层所需的字段
 * @since 2020/3/18 15:23
 */
public class EmailPlatFromWrapper extends BaseEntityWrapper<EmailPlatFrom, EmailPlatFromVO> {

    public static EmailPlatFromWrapper build() {
        return new EmailPlatFromWrapper();
    }

    @Override
    public EmailPlatFromVO entityVO(EmailPlatFrom emailPlatFrom) {
        EmailPlatFromVO platFromVO = BeanUtil.copy(emailPlatFrom, EmailPlatFromVO.class);
        String statusName = DictCache.getValue(DictConstant.YES_NO_CODE, emailPlatFrom.getStatus());
		platFromVO.setStatusName(statusName);
        return platFromVO;
    }
}
