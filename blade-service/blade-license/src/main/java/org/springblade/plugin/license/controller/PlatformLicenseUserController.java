package org.springblade.plugin.license.controller;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Assert;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.plugin.license.common.enmus.SecretType;
import org.springblade.core.plugin.license.common.vo.BaseLicenseVO;
import org.springblade.core.redis.cache.BladeRedis;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.constant.BladeConstant;
import org.springblade.core.tool.jackson.JsonUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.plugin.license.constant.AppConstant;
import org.springblade.plugin.license.entity.CurrentAuthInfo;
import org.springblade.plugin.license.entity.TradeAmountRecordsEntity;
import org.springblade.plugin.license.service.ICurrentAuthInfoService;
import org.springblade.plugin.license.service.ITradeAmountRecordsService;
import org.springblade.plugin.license.util.LicenseDictUtil;
import org.springblade.plugin.license.util.LicenseManage;
import org.springblade.system.cache.DictCache;
import org.springblade.system.entity.Dict;
import org.springblade.system.vo.DictVO;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import springfox.documentation.annotations.ApiIgnore;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * License管理-平台授权管理 用户控制器
 *
 * @author zhaoxz
 * @since 2022-07-03
 */
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/platform-license-user")
@Api(value = "License管理-平台授权用户管理", tags = "License管理-平台授权用户管理")
public class PlatformLicenseUserController {

	private ITradeAmountRecordsService tradeAmountRecordsService;
	private ICurrentAuthInfoService currentAuthInfoService;
	private BladeRedis bladeRedis;

	/**
	 * 查询详情
	 *
	 * @return
	 */
	@PostMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "")
	public R detail() {
		String currentLicense = LicenseManage.getCurrentLicense();
		if (Func.isEmpty(currentLicense)) {
			return R.fail("请上传有效授权");
		}
		// 构建返回内容结构
		JSONObject result = new JSONObject();

		// 获取当前授权信息
		JSONObject licenseObj = JSONObject.parseObject(currentLicense);
		BaseLicenseVO baseLicenseVO = JSONObject.toJavaObject(licenseObj, BaseLicenseVO.class);
		// 读取数据库中license的状态
		CurrentAuthInfo currentAuthInfo = currentAuthInfoService.getOne(Wrappers.<CurrentAuthInfo>lambdaQuery()
				.eq(CurrentAuthInfo::getLicenseId, baseLicenseVO.getLicenseId())
				.eq(CurrentAuthInfo::getStatus, 1) // 状态，有效
				.eq(CurrentAuthInfo::getIsDeleted, BladeConstant.DB_NOT_DELETED));
		licenseObj.put("available", currentAuthInfo.getAvailable());
		licenseObj.put("tradeCount", currentAuthInfo.getTradeCount());
		licenseObj.put("tradeAmount", currentAuthInfo.getTradeAmount());
		licenseObj.put("lastExportId", currentAuthInfo.getLastExportId());
		licenseObj.put("lastExportTime", currentAuthInfo.getLastExportTime());
		result.put("params", licenseObj); // 授权信息

		// 根据授权类型，返回字段属性信息，避免前端获取全量，过度泄露控制信息
		List<Dict> dictList = DictCache.getList(AppConstant.LIC_DICT_KEY);
		List<Dict> licTypeList = new ArrayList<>();
		Func.toStrList(baseLicenseVO.getLicenseType()).forEach(item -> {
			// 获取当前字典节点
			DictVO dict = LicenseDictUtil.GetLicenseDictByType(dictList, item);
			licTypeList.add(dict);
		});
		result.put("dictData", licTypeList); // 属性字段
		return R.data(result);
	}

	/**
	 * 更新系统授权
	 *
	 * @param currentAuthInfo
	 * @return
	 */
	@PostMapping("/update")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "更新授权", notes = "传入CurrentAuthInfo对象")
	public R updateLicense(@ApiIgnore @RequestBody CurrentAuthInfo currentAuthInfo) {
		return updateAuthInfo(currentAuthInfo);
	}

	@PostMapping("/update-file")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "更新授权", notes = "文件")
	public R updateLicenseByFile(MultipartFile file) {
		// 验证文件后缀[mq]，如果此处更改格式，请同步修改前端格式限制
		String fileName = file.getOriginalFilename();
		if (Func.isEmpty(fileName) || !"mq".equalsIgnoreCase(fileName.substring(fileName.lastIndexOf(".") + 1))) {
			return R.fail("文件格式非法！");
		}
		// 验证文件大小，此处限制500KB上限，由于文件大小为字节，此处乘以1024转为字节，注意此处如果更改，请同步更改前端限制大小
		if (file.getSize() > 500 * 1024) {
			return R.fail("文件大小超过上限！");
		}
		try {
			// 解析授权文件
			CurrentAuthInfo currentAuthInfo = currentAuthInfoService.parseAuthFile(file.getInputStream());
			// 密钥信息非空
			if (Func.isNotEmpty(currentAuthInfo) && Func.isNotEmpty(currentAuthInfo.getEncryptLic())) {
				return updateAuthInfo(currentAuthInfo);
			}
		} catch (IOException e) {
		}

		return R.fail("授权解析失败");
	}

	/**
	 * 更新授权信息
	 *
	 * @param newAuthInfo
	 * @return
	 */
	private R updateAuthInfo(CurrentAuthInfo newAuthInfo) {
		if (Func.isAnyBlank(newAuthInfo.getPublicKey(), newAuthInfo.getEncryptLic())
				|| Func.isEmpty(SecretType.get(newAuthInfo.getSecretType()))
				|| !AuthUtil.getTenantId().equals(BladeConstant.ADMIN_TENANT_ID)) {
			return R.fail("请求参数非法或无权限");
		}

		// 数据状态，有效
		List<CurrentAuthInfo> list = currentAuthInfoService.list(Wrappers.<CurrentAuthInfo>lambdaQuery().eq(CurrentAuthInfo::getStatus, 1));
		CurrentAuthInfo currentAuthInfo = Func.isEmpty(list) ? null : list.get(0);
		if (Func.isNotEmpty(currentAuthInfo)) {
			// 授权密文相同为同一个授权
			if (currentAuthInfo.getEncryptLic().equals(newAuthInfo.getEncryptLic())) {
				return R.fail("授权文件请勿重复上传！");
			}

			// 解密 lic 密文信息获取licenseId
			String licenseId = LicenseManage.decryptLicenseId(newAuthInfo.getSecretType(), newAuthInfo.getPublicKey(), newAuthInfo.getEncryptLic());
			// 本次授权和上次授权不一致
			if (!currentAuthInfo.getLicenseId().equals(licenseId)) {
				return R.fail("授权信息不一致，更新授权失败！");
			}
		}
		// 先校验授权，通过后更新数据库（验证通过会覆盖redis缓存）
		if (!LicenseManage.decryptAndVerifyLicense(newAuthInfo.getSecretType(), newAuthInfo.getPublicKey(), newAuthInfo.getEncryptLic())) {
			return R.fail("授权验证失败，请确认数据正确性！");
		}

		// 插入当前lic
		newAuthInfo.setLicenseId(LicenseManage.getBaseLicenseVO().getLicenseId());
		return R.status(currentAuthInfoService.updateCurrentAuth(currentAuthInfo, newAuthInfo));
	}

	/**
	 * 清理缓存
	 *
	 * @return
	 */
	@GetMapping("/clear-cache")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "清理缓存", notes = "清理授权缓存")
	public R forceClearCache() {
		if (!AuthUtil.getTenantId().equals(BladeConstant.ADMIN_TENANT_ID)) {
			return R.data("无权限操作！");
		}
		// 清理系统缓存license信息
		bladeRedis.del(AppConstant.LICENSE_CACHE_KEY_JSON_STR);
		// 清理平台信息
		Set<String> keys = bladeRedis.keys(AppConstant.LICENSE_CACHE.concat("license:params:*"));
		bladeRedis.del(keys);
		return R.status(true);
	}

	/**
	 * 加密类型字典
	 *
	 * @return
	 */
	@GetMapping("/secret-type-select")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "加密类型 字典", notes = "")
	public R secretTypeSelect() {
		return R.data(SecretType.getDict());
	}


	/**
	 * 导出交易额文件
	 * @return
	 */
	@GetMapping("/export-trade-amount-file")
	@ApiOperationSupport(order = 100)
	@ApiOperation(value = "导出交易额文件", notes = "文件")
	public String exportTradeAmountFile() {
		// 查询授权信息
		List<CurrentAuthInfo> list = currentAuthInfoService.list(Wrappers.<CurrentAuthInfo>lambdaQuery().eq(CurrentAuthInfo::getStatus, 1));
		Assert.isTrue(Func.isNotEmpty(list) || list.size()==1, "没有找到授权信息，请上传有效授权！");
		CurrentAuthInfo currentAuthInfo = list.get(0);

		// 根据上次导出ID，查询本次导出信息
		QueryWrapper<TradeAmountRecordsEntity> tarQw = new QueryWrapper<>();
		tarQw.eq("license_id", currentAuthInfo.getLicenseId());
		tarQw.gt("id", currentAuthInfo.getLastExportId());
		tarQw.orderByAsc("id");
		List<TradeAmountRecordsEntity> tarList = tradeAmountRecordsService.list(tarQw);
		Assert.isTrue(tarList != null && tarList.size() > 0, "没有可导出信息，上次导出ID为" + currentAuthInfo.getLastExportId());

		// 组装数据
		List<String> cipherTextList = tarList.stream().map(TradeAmountRecordsEntity::getCipherText).collect(Collectors.toList());
		String licenseId = tarList.get(0).getLicenseId();
		Long id = tarList.get(tarList.size() - 1).getId();
		JSONObject tradeAmountInfo = new JSONObject();
		tradeAmountInfo.put("licenseId", licenseId);
		tradeAmountInfo.put("info", cipherTextList);

		// 记录导出ID
		CurrentAuthInfo currentAuthInfoUpdate = new CurrentAuthInfo();
		currentAuthInfoUpdate.setId(currentAuthInfo.getId());
		currentAuthInfoUpdate.setLastExportId(id);
		currentAuthInfoUpdate.setLastExportTime(LocalDateTime.now());
		boolean updateBl = currentAuthInfoService.updateById(currentAuthInfoUpdate);

		return tradeAmountInfo.toJSONString();
	}
}
