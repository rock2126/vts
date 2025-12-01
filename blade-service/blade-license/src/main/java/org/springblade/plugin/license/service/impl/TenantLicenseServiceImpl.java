package org.springblade.plugin.license.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.log.exception.ServiceException;
import org.springblade.core.mp.base.BaseServiceImpl;
import org.springblade.plugin.license.util.LicenseDictUtil;
import org.springblade.plugin.license.vo.LicenseTypeProp;
import org.springblade.core.tool.utils.Func;
import org.springblade.plugin.license.entity.TenantLicense;
import org.springblade.plugin.license.mapper.TenantLicenseMapper;
import org.springblade.plugin.license.service.ITenantLicenseService;
import org.springblade.plugin.license.vo.TenantLicenseVO;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * License管理-租户授权 服务实现类
 *
 * @author zhaoxz
 * @since 2022-07-03
 */
@Slf4j
@Service
public class TenantLicenseServiceImpl extends BaseServiceImpl<TenantLicenseMapper, TenantLicense> implements ITenantLicenseService {

	@Override
	public IPage<TenantLicenseVO> selectLicensePage(IPage<TenantLicenseVO> page, TenantLicenseVO license) {
		return page.setRecords(baseMapper.selectLicensePage(page, license));
	}

	@Override
	public boolean saveOrUpdate(TenantLicense entity) {
		// 验证重复
		LambdaQueryWrapper<TenantLicense> queryWrapper = Wrappers.<TenantLicense>lambdaQuery()
				.eq(TenantLicense::getLimitTenantId, entity.getLimitTenantId())
				.eq(TenantLicense::getLicenseType, entity.getLicenseType());
		if (Func.isNotEmpty(entity.getId())) {
			// 更新时排除自身
			queryWrapper.ne(TenantLicense::getId, entity.getId());
		}
		long count = this.count(queryWrapper);
		if (count > 0) {
			throw new ServiceException("已添加授权，请勿重复添加！");
		}
		// 验证大小限制
		validateLicenseParams(entity);
		// 保存记录
		return super.saveOrUpdate(entity);
	}

	/**
	 * 验证授权总数
	 *
	 * @param entity
	 */
	private void validateLicenseParams(TenantLicense entity) {
		// 其余给定租户的总大小（先查询当前授权的所有记录 + 当前记录大小，汇总大小求和）
		LambdaQueryWrapper<TenantLicense> queryWrapper = Wrappers.<TenantLicense>lambdaQuery()
				.eq(TenantLicense::getLicenseType, entity.getLicenseType());
		if (Func.isNotEmpty(entity.getId())) { // 更新时排除自身
			queryWrapper.ne(TenantLicense::getId, entity.getId());
		}
		List<TenantLicense> licenseTypeList = this.list(queryWrapper);
		licenseTypeList.add(entity); // 放入list，一起记录总和，最后比大小
		// 汇总记录总和
		Map<String, Long> totalPropValue = new HashMap<>();
		licenseTypeList.forEach(item -> {
			if (Func.isEmpty(item.getLicenseParams())) {
				return;
			}

			Iterator iterator = JSONObject.parseObject(Func.toJson(item.getLicenseParams())).entrySet().iterator();
			while (iterator.hasNext()) {
				Map.Entry<String, Object> entry = (Map.Entry) iterator.next();
				if (totalPropValue.containsKey(entry.getKey())) {
					totalPropValue.put(entry.getKey(), totalPropValue.get(entry.getKey()) + Func.toLong(entry.getValue()));
				} else {
					totalPropValue.put(entry.getKey(), Func.toLong(entry.getValue()));
				}
			}
		});


		// 先获取下当前的参数
		List<LicenseTypeProp> currentLicensePropsList = LicenseDictUtil.authorizationInfoByLicType(entity.getLicenseType());
		if (Func.isEmpty(currentLicensePropsList)) {
			throw new ServiceException("授权信息获取失败！");
		}
		// 总平台授权的参数大小
		Map<String, Object> propsMap = currentLicensePropsList.get(0).getPropsMap();
		// 比大小值
		for (Map.Entry<String, Long> entry : totalPropValue.entrySet()) {
			if (entry.getValue() > Func.toLong(propsMap.get(entry.getKey()))) {
				throw new ServiceException("所有租户授权之和超出平台授权！");
			}
		}
	}

	/**
	 * 查询租户授权
	 *
	 * @param tenantId 租户ID
	 * @param licType  业务类型
	 * @return
	 */
	@Override
	public TenantLicense getTenantLicense(String tenantId, String licType) {
		LambdaQueryWrapper<TenantLicense> queryWrapper = Wrappers.<TenantLicense>lambdaQuery()
				.eq(TenantLicense::getLimitTenantId, tenantId)
				.eq(TenantLicense::getLicenseType, licType);
		TenantLicense tenantLicense = baseMapper.selectOne(queryWrapper);
		if (Func.isEmpty(tenantLicense)) {
			throw new ServiceException("未查询到租户授权！");
		}
		return tenantLicense;
	}
}
