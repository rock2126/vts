package org.trade.crm.service;

import org.springblade.core.tool.api.R;
import org.trade.crm.vo.ExamineVO;
import org.trade.crm.vo.save.BaseAuthSubmitVO;

/**
 * 基础认证 服务类
 *
 * @author trade
 * @since 2024-05-11
 */
public interface IBaseAuthService {

	/**
	 * 腾讯云手机三要素认证
	 * @param baseAuthSubmitVO
	 */
	R tencentPhoneVerify(BaseAuthSubmitVO baseAuthSubmitVO);

}
