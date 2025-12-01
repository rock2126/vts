package org.springblade.plugin.license.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.log.exception.ServiceException;
import org.springblade.core.mp.base.BaseServiceImpl;
import org.springblade.core.plugin.license.common.enmus.SecretType;
import org.springblade.core.plugin.license.common.vo.BaseLicenseVO;
import org.springblade.core.tool.constant.BladeConstant;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.plugin.license.cache.LicenseCache;
import org.springblade.plugin.license.entity.CurrentAuthInfo;
import org.springblade.plugin.license.mapper.CurrentAuthInfoMapper;
import org.springblade.plugin.license.service.ICurrentAuthInfoService;
import org.springblade.plugin.license.util.LicenseManage;
import org.springblade.plugin.license.vo.CurrentAuthInfoVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

/**
 * License管理-当前系统授权 服务实现类
 *
 * @author zhaoxz
 * @since 2022-07-03
 */
@Slf4j
@Service
public class CurrentAuthInfoServiceImpl extends BaseServiceImpl<CurrentAuthInfoMapper, CurrentAuthInfo> implements ICurrentAuthInfoService {

	@Override
	public IPage<CurrentAuthInfoVO> selectLicensePage(IPage<CurrentAuthInfoVO> page, CurrentAuthInfoVO license) {
		return page.setRecords(baseMapper.selectLicensePage(page, license));
	}

	/**
	 * 更新当前授权
	 *
	 * @param oldAuthInfo 老授权
	 * @param newAuthInfo 新授权
	 * @return
	 */
	@Override
	@Transactional(rollbackFor = Exception.class)
	public boolean updateCurrentAuth(CurrentAuthInfo oldAuthInfo, CurrentAuthInfo newAuthInfo) {
		log.info("更新当前授权信息！");
		log.info("旧授权信息：{}", JSON.toJSONString(oldAuthInfo));
//		if (Func.isNotEmpty(oldAuthInfo)) {
//			// 破坏原有授权信息
//			oldAuthInfo.setEncryptLic(randomDelChar(oldAuthInfo.getEncryptLic()));
//			oldAuthInfo.setPublicKey(randomDelChar(oldAuthInfo.getEncryptLic()));
//			// 数据状态，1 有效，2无效
//			oldAuthInfo.setStatus(2);
//			// 设置状态失效 1 合法可用，2 非法不可用， 3 非法可用
//			oldAuthInfo.setAvailable(2);
//			this.updateById(oldAuthInfo);
//		}

		// 使用旧ID更新
		if (oldAuthInfo != null) newAuthInfo.setId(oldAuthInfo.getId());
		// 设置状态失效 1 合法可用，2 非法不可用， 3 非法可用
		newAuthInfo.setAvailable(1);
		// 插入新授权
		newAuthInfo.setStatus(1);
		log.info("新授权信息：{}", JSON.toJSONString(newAuthInfo));
		return this.saveOrUpdate(newAuthInfo);
	}

	/**
	 * 随机删除三个字符
	 *
	 * @param str
	 * @return
	 */
	private String randomDelChar(String str) {
		if (Func.isEmpty(str) || str.length() <= 10) {
			return str;
		}
		// 随机删除三位字符
		Random random = new Random();
		for (int i = 0; i < 10; i++) {
			int num = random.nextInt(str.length() - 1);
			StringBuilder item = new StringBuilder();
			item.append(str.substring(0, num));
			if (str.length() > num) {
				item.append(str.substring(num + 1));
			}
			str = item.toString();
		}
		return str;
	}


	/**
	 * 解析授权文件
	 *
	 * @param inputStream
	 * @return
	 */
	@SneakyThrows
	@Override
	public CurrentAuthInfo parseAuthFile(InputStream inputStream) {
		CurrentAuthInfo currentAuthInfo = new CurrentAuthInfo();
		BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(inputStream));
		String line;
		// 行内容标识，
		int currentLineNum = 0;

		while ((line = bufferedReader.readLine()) != null) {
			currentLineNum++;
			if (Func.isEmpty(line)) {
				continue;
			}
			if (currentLineNum == 9) {
				// 授权信息
				currentAuthInfo.setEncryptLic(line);
			} else if (currentLineNum == 5) {
				// 公钥信息
				currentAuthInfo.setPublicKey(line);
			} else if (currentLineNum == 2) {
				// 加密方式
				String finalLine = line;
				SecretType secretType = Arrays.stream(SecretType.values()).filter(item -> finalLine.contains(item.getName())).findFirst().orElse(null);
				if (Func.isNotEmpty(secretType)) {
					currentAuthInfo.setSecretType(secretType.getType());
				}
			}
		}
		return currentAuthInfo;
	}

	/**
	 * 检查授权可用状态
	 *
	 * @param vo
	 * @param id
	 */
	@Override
	public void checkAuthAvailable(BaseLicenseVO vo, Long id) {
		// 校验截止时间
		Date validateTime = new Date(vo.getValidateDate());
		// 有效期小于当前时间了，则为非法状态了
		if (vo.getValidateDate() < System.currentTimeMillis()) {
			CurrentAuthInfo currentAuthInfo = new CurrentAuthInfo();
			currentAuthInfo.setId(id);
			currentAuthInfo.setAvailable(1);

			if (vo.getGracePeriod() == 0 || DateUtil.plusDays(validateTime, vo.getGracePeriod()).getTime() - System.currentTimeMillis() < 0) {
				// 超过宽限期
				currentAuthInfo.setAvailable(2); // 非法可用
			} else {
				// 宽限期内，非法可用
				currentAuthInfo.setAvailable(3); // 非法可用
			}
			updateById(currentAuthInfo);
		}
	}


}
