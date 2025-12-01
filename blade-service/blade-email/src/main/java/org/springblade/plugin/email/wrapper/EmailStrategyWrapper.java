package org.springblade.plugin.email.wrapper;

import org.springblade.core.mp.support.BaseEntityWrapper;
import org.springblade.core.tool.utils.BeanUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.plugin.email.cache.EmailCache;
import org.springblade.plugin.email.entity.EmailStrategy;
import org.springblade.plugin.email.vo.EmailStrategyVO;

import java.util.List;

/**
 * 邮件发送策略包装类,返回视图层所需的字段
 *
 * @author Ricky
 * @since 2020-02-28
 */

public class EmailStrategyWrapper extends BaseEntityWrapper<EmailStrategy, EmailStrategyVO> {

	public static EmailStrategyWrapper build() {
		return new EmailStrategyWrapper();
 	}

	@Override
	public EmailStrategyVO entityVO(EmailStrategy emailStrategy) {
		EmailStrategyVO strategyVO = BeanUtil.copy(emailStrategy, EmailStrategyVO.class);
		List<String> toNames = EmailCache.getReceiverNames(emailStrategy.getToId());
		List<String> ccNames = EmailCache.getReceiverNames(emailStrategy.getCcId());
		List<String> ccToNames = EmailCache.getReceiverNames(emailStrategy.getBccToId());
		strategyVO.setToName(Func.join(toNames));
		strategyVO.setCcName(Func.join(ccNames));
		strategyVO.setBccToName(Func.join(ccToNames));
		return strategyVO;
	}

}
