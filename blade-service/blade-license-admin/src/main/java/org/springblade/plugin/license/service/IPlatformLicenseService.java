package org.springblade.plugin.license.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.core.mp.base.BaseService;
import org.springblade.plugin.license.entity.PlatformLicense;
import org.springblade.plugin.license.vo.PlatformLicenseVO;

/**
 * License管理-平台授权管理 服务类
 *
 * @author zhaoxz
 * @since 2022-07-03
 */
public interface IPlatformLicenseService extends BaseService<PlatformLicense> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param license
	 * @return
	 */
	IPage<PlatformLicenseVO> selectLicensePage(IPage<PlatformLicenseVO> page, PlatformLicenseVO license);

	/**
	 * license审核
	 *
	 * @param id
	 * @param auditStatus  审核状态
	 * @param auditComment 审核意见
	 * @return
	 */
	boolean auditLicense(Long id, String auditStatus, String auditComment);

	/**
	 * 构建lic文件
	 *
	 * @param license
	 * @return 本地存储路径
	 */
	String buildLicenseFile(PlatformLicense license);

	/**
	 * License远程校验，外部请控制licenseID的校验频次，否则容易被攻击
	 *
	 * @param nonce
	 * @param timestamp
	 * @param licenseId  LicenseId
	 * @param encryptLic 非对称密文
	 * @return
	 * @throws Exception
	 */
	String checkRemoteLicense(String nonce, String timestamp, String licenseId, String encryptLic, String clientPublicKey, String sign, String encryptSymmetryKey);

}
