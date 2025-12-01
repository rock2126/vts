package org.springblade.system.service.impl;

import com.alibaba.cloud.commons.lang.StringUtils;
import com.alibaba.nacos.client.naming.utils.CollectionUtils;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.system.dto.AppVersionManagementDTO;
import org.springblade.system.dto.AppVersionManagementQryDTO;
import org.springblade.system.dto.AppVersionManagementSearchDTO;
import org.springblade.system.entity.AppVersionManagement;
import org.springblade.system.entity.Region;
import org.springblade.system.entity.UserInfo;
import org.springblade.system.enums.AppUpdateSatusEnum;
import org.springblade.system.enums.DevieTypeEnum;
import org.springblade.system.enums.TypeSatusEnum;
import org.springblade.system.mapper.AppVersionManagementMapper;
import org.springblade.system.service.IAppVersionManagementService;
import org.springblade.system.service.IRegionService;
import org.springblade.system.service.IUserService;
import org.springblade.system.vo.AppVersionManagementVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

import static java.util.Collections.max;

@Service
public class AppVersionManagementServiceImpl extends ServiceImpl<AppVersionManagementMapper, AppVersionManagement> implements IAppVersionManagementService {

	@Autowired
	private AppVersionManagementMapper versionMapper;

	@Autowired
	private IUserService userService;

	@Override
	public List<AppVersionManagement> getAllVersions() {
		return versionMapper.selectList(null);
	}

	@Override
	public AppVersionManagementVO getVersionById(Long id) {
		AppVersionManagement appVersionManagement = versionMapper.selectById(id);
		AppVersionManagementVO appVersionManagementVO = new AppVersionManagementVO();
		BeanUtils.copyProperties(appVersionManagement, appVersionManagementVO);
		appVersionManagementVO.setStatus(appVersionManagement.getStatus());
		appVersionManagementVO.setDevice(appVersionManagement.getDevice());
		return appVersionManagementVO;
	}

	@Override
	public Boolean addVersion(AppVersionManagementDTO appVersionManagementDTO) {
		try {
			AppVersionManagement version = new AppVersionManagement();
			BeanUtils.copyProperties(appVersionManagementDTO, version);
			UserInfo userInfo = userService.userInfo(AuthUtil.getUserId());
			version.setCreatedUser(userInfo.getUser().getAccount());
			version.setStatus(appVersionManagementDTO.getStatus());
			version.setDevice(appVersionManagementDTO.getDevice());
			version.setCreateTime(new Date());
			return versionMapper.insert(version) > 0;
		} catch (Exception e) {
			throw new IllegalArgumentException("渠道:" + appVersionManagementDTO.getChannelNumber() + ",设备:" + appVersionManagementDTO.getDevice() + "已存在");
		}
	}

	@Override
	public Boolean updateVersion(AppVersionManagementDTO appVersionManagementDTO) {
		try {
			AppVersionManagement version = new AppVersionManagement();
			BeanUtils.copyProperties(appVersionManagementDTO, version);
			UserInfo userInfo = userService.userInfo(AuthUtil.getUserId());
			version.setCreatedUser(userInfo.getUser().getAccount());
			version.setStatus(appVersionManagementDTO.getStatus());
			version.setDevice(appVersionManagementDTO.getDevice());
			return versionMapper.updateById(version) > 0;
		} catch (Exception e) {
			throw new IllegalArgumentException("渠道:" + appVersionManagementDTO.getChannelNumber() + ",设备:" + appVersionManagementDTO.getDevice() + "已存在");
		}
	}

	@Override
	public Boolean deleteVersion(Long id) {
		return versionMapper.deleteById(id) > 0;
	}

	@Override
	public Boolean addRemark(Long id, String remark) {
		AppVersionManagement version = versionMapper.selectById(id);
		if (version != null) {
			version.setRemark(remark);
			return versionMapper.updateById(version) > 0;
		}
		return false;
	}

	@Override
	public AppVersionManagement getAppVersion(AppVersionManagementQryDTO appVersionManagementQryDTO) {
		if (appVersionManagementQryDTO.getType().equals(TypeSatusEnum.APP)) {
			// 创建QueryWrapper对象
			QueryWrapper<AppVersionManagement> queryWrapper = new QueryWrapper<>();
			queryWrapper
				.eq("channel_number", appVersionManagementQryDTO.getChannelNumber())
				.eq("device", appVersionManagementQryDTO.getDevice().getType());
			List<AppVersionManagement> allVersions = versionMapper.selectList(queryWrapper);
			// 获取当前版本号
			String currentVersion = appVersionManagementQryDTO.getVersionNumber();
			// 1. 找出所有比当前版本新的版本
			List<AppVersionManagement> newerVersions = allVersions.stream()
				.filter(v -> compareVersions(v.getVersionNumber(), currentVersion) > 0)
				.collect(Collectors.toList());
			// 2. 找出所有强制更新版本（无论版本高低）
			List<AppVersionManagement> forceUpdates = newerVersions.stream()
				.filter(v -> v.getStatus() == AppUpdateSatusEnum.mandatory_update)
				.collect(Collectors.toList());
			// 3. 如果有强制更新版本，返回其中最大的
			if (!forceUpdates.isEmpty()) {
				return forceUpdates.stream()
					.max(Comparator.comparing(
						AppVersionManagement::getVersionNumber,
						this::compareVersions
					))
					.orElse(null);
			}
			// 4. 没有强制更新版本，则返回所有新版本中的最大版本
			return newerVersions.stream()
				.max(Comparator.comparing(
					AppVersionManagement::getVersionNumber,
					this::compareVersions
				))
				.orElse(null);
		}
		if (appVersionManagementQryDTO.getType().equals(TypeSatusEnum.AB)) {
			QueryWrapper<AppVersionManagement> queryWrapper = new QueryWrapper<>();
			queryWrapper.eq("channel_number", appVersionManagementQryDTO.getChannelNumber())
				.eq("device", appVersionManagementQryDTO.getDevice().getType());
			List<AppVersionManagement> allVersions = versionMapper.selectList(queryWrapper);
			if (org.springframework.util.CollectionUtils.isEmpty(allVersions)) {
				return null;
			}
			return allVersions.get(0);
		}
		return null;
	}

	@Override
	public Boolean setAbControl(Long id, Boolean abControl) {
		AppVersionManagement appVersionManagement = super.getById(id);
		appVersionManagement.setAbControl(abControl);
		return super.updateById(appVersionManagement);
	}

	@Resource
	private IRegionService regionService;

	@Override
	public IPage<AppVersionManagementVO> selectPage(IPage<AppVersionManagementVO> page, AppVersionManagementSearchDTO appVersionManagementSearchDTO) {
		IPage<AppVersionManagementVO> resultPage = baseMapper.selectPages(page, appVersionManagementSearchDTO);
		List<AppVersionManagementVO> records = resultPage.getRecords();
		if (!CollectionUtils.isEmpty(records)) {
			// 收集所有需要查询的regionCode
			Set<String> allCodes = records.stream()
				.filter(vo -> StringUtils.isNotBlank(vo.getBlockedRegions()))
				.flatMap(vo -> Arrays.stream(vo.getBlockedRegions().split(",")))
				.collect(Collectors.toSet());
			Map<String, String> codeToFullNameMap = new HashMap<>();
			if (!allCodes.isEmpty()) {
				// 查询包含省名和市名的完整信息
				List<Region> regions = regionService.getBaseMapper().selectList(new QueryWrapper<Region>()
					.select("code", "province_name", "city_name", "region_level")
					.in("code", allCodes)
				);
				// 构建code到"省-市"名称的映射
				regions.forEach(r -> {
					String fullName = "";
					if (r.getRegionLevel() == 1) {
						// 省级：只显示省名
						fullName = r.getProvinceName();
					} else if (r.getRegionLevel() == 2) {
						// 市级：显示"省名-市名"
						fullName = r.getProvinceName() + "-" + r.getCityName();
					} else {
						// 其他层级：使用默认格式
						fullName = r.getProvinceName() + "-" + r.getCityName();
					}
					codeToFullNameMap.put(r.getCode(), fullName);
				});
			}
			// 为每个VO设置组合名称
			records.forEach(vo -> {
				if (StringUtils.isNotBlank(vo.getBlockedRegions())) {
					String names = Arrays.stream(vo.getBlockedRegions().split(","))
						.map(code -> codeToFullNameMap.getOrDefault(code, "未知区域(" + code + ")"))
						.collect(Collectors.joining(","));
					vo.setBlockedRegionsName(names);
				} else {
					vo.setBlockedRegionsName("");
				}
			});
		}
		return resultPage;
	}

	// 自定义版本比较方法
	public int compareVersions(String v1, String v2) {
		// 移除所有非数字和点的字符（保留数字和点）
		String cleanV1 = v1.replaceAll("[^\\d.]", "");
		String cleanV2 = v2.replaceAll("[^\\d.]", "");
		String[] parts1 = cleanV1.split("\\.");
		String[] parts2 = cleanV2.split("\\.");
		int maxLength = Math.max(parts1.length, parts2.length);
		for (int i = 0; i < maxLength; i++) {
			int num1 = 0;
			int num2 = 0;
			try {
				num1 = i < parts1.length ? Integer.parseInt(parts1[i]) : 0;
				num2 = i < parts2.length ? Integer.parseInt(parts2[i]) : 0;
			} catch (NumberFormatException e) {
				// 处理无效数字部分
				if (i < parts1.length) num1 = 0;
				if (i < parts2.length) num2 = 0;
			}
			if (num1 != num2) {
				return Integer.compare(num1, num2);
			}
		}
		return 0;
	}
}
