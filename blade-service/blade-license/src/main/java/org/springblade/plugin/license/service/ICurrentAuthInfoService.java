package org.springblade.plugin.license.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.SneakyThrows;
import org.springblade.core.mp.base.BaseService;
import org.springblade.core.plugin.license.common.vo.BaseLicenseVO;
import org.springblade.plugin.license.entity.CurrentAuthInfo;
import org.springblade.plugin.license.entity.TenantLicense;
import org.springblade.plugin.license.vo.CurrentAuthInfoVO;
import org.springblade.plugin.license.vo.TenantLicenseVO;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStream;

/**
 * License管理-租户授权 服务类
 *
 * @author zhaoxz
 * @since 2022-07-03
 */
public interface ICurrentAuthInfoService extends BaseService<CurrentAuthInfo> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param license
	 * @return
	 */
	IPage<CurrentAuthInfoVO> selectLicensePage(IPage<CurrentAuthInfoVO> page, CurrentAuthInfoVO license);

	/**
	 * 更新当前授权
	 *
	 * @param oldAuthInfo 老授权
	 * @param newAuthInfo 新授权
	 * @return
	 */
	boolean updateCurrentAuth(CurrentAuthInfo oldAuthInfo, CurrentAuthInfo newAuthInfo);

	/**
	 * 解析授权文件
	 *
	 * @param inputStream
	 * @return
	 */
	@SneakyThrows
	CurrentAuthInfo parseAuthFile(InputStream inputStream);

	/**
	 * 检查授权可用状态
	 * @param vo
	 * @param id
	 */
	void checkAuthAvailable(BaseLicenseVO vo, Long id);
}
