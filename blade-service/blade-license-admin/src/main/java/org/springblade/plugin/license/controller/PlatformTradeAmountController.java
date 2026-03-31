/*
 *      Copyright (c) 2018-2028, Chill Zhuang All rights reserved.
 *
 *  Redistribution and use in source and binary forms, with or without
 *  modification, are permitted provided that the following conditions are met:
 *
 *  Redistributions of source code must retain the above copyright notice,
 *  this list of conditions and the following disclaimer.
 *  Redistributions in binary form must reproduce the above copyright
 *  notice, this list of conditions and the following disclaimer in the
 *  documentation and/or other materials provided with the distribution.
 *  Neither the name of the dreamlu.net developer nor the names of its
 *  contributors may be used to endorse or promote products derived from
 *  this software without specific prior written permission.
 *  Author: Chill 庄骞 (smallchill@163.com)
 */
package org.springblade.plugin.license.controller;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import lombok.AllArgsConstructor;
import jakarta.validation.Valid;

import lombok.extern.slf4j.Slf4j;
import org.springblade.core.log.exception.ServiceException;
import org.springblade.core.plugin.license.common.enmus.SecretType;
import org.springblade.core.plugin.license.common.util.RSAUtil;
import org.springblade.core.plugin.license.common.util.SM2Utils;
import org.springblade.core.plugin.license.common.util.SM4Utils;
import org.springblade.core.secure.BladeUser;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.constant.BladeConstant;
import org.springblade.core.tool.utils.*;
import org.springblade.plugin.license.enmus.AuditStatusType;
import org.springblade.plugin.license.entity.PlatformLicense;
import org.springblade.plugin.license.service.IPlatformLicenseService;
import org.springframework.util.Assert;
import org.springframework.util.FileCopyUtils;
import org.springframework.web.bind.annotation.*;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.plugin.license.entity.PlatformTradeAmountEntity;
import org.springblade.plugin.license.vo.PlatformTradeAmountVO;
import org.springblade.plugin.license.excel.PlatformTradeAmountExcel;
import org.springblade.plugin.license.wrapper.PlatformTradeAmountWrapper;
import org.springblade.plugin.license.service.IPlatformTradeAmountService;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.excel.util.ExcelUtil;
import org.springframework.web.multipart.MultipartFile;
import springfox.documentation.annotations.ApiIgnore;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Map;
import java.util.List;
import jakarta.servlet.http.HttpServletResponse;

/**
 * 平台交易额记录 控制器
 *
 * @author BladeX
 * @since 2025-02-28
 */
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("license/platformTradeAmount")
@Tag(name = "平台交易额记录", name = "平台交易额记录接口")
public class PlatformTradeAmountController extends BladeController {

	private final IPlatformTradeAmountService platformTradeAmountService;
	private final IPlatformLicenseService platformLicenseService;

	/**
	 * 平台交易额记录 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@Operation(summary = "详情", description = "传入platformTradeAmount")
	public R<PlatformTradeAmountVO> detail(PlatformTradeAmountEntity platformTradeAmount) {
		PlatformTradeAmountEntity detail = platformTradeAmountService.getOne(Condition.getQueryWrapper(platformTradeAmount));
		return R.data(PlatformTradeAmountWrapper.build().entityVO(detail));
	}
	/**
	 * 平台交易额记录 分页
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@Operation(summary = "分页", description = "传入platformTradeAmount")
	public R<IPage<PlatformTradeAmountVO>> list(@ApiIgnore @RequestParam Map<String, Object> platformTradeAmount, Query query) {
		IPage<PlatformTradeAmountEntity> pages = platformTradeAmountService.page(Condition.getPage(query), Condition.getQueryWrapper(platformTradeAmount, PlatformTradeAmountEntity.class));
		return R.data(PlatformTradeAmountWrapper.build().pageVO(pages));
	}

	/**
	 * 平台交易额记录 自定义分页
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@Operation(summary = "分页", description = "传入platformTradeAmount")
	public R<IPage<PlatformTradeAmountVO>> page(PlatformTradeAmountVO platformTradeAmount, Query query) {
		IPage<PlatformTradeAmountVO> pages = platformTradeAmountService.selectPlatformTradeAmountPage(Condition.getPage(query), platformTradeAmount);
		return R.data(pages);
	}

	/**
	 * 平台交易额记录 新增
	 */
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@Operation(summary = "新增", description = "传入platformTradeAmount")
	public R save(@Valid @RequestBody PlatformTradeAmountEntity platformTradeAmount) {
		return R.status(platformTradeAmountService.save(platformTradeAmount));
	}

	/**
	 * 平台交易额记录 修改
	 */
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@Operation(summary = "修改", description = "传入platformTradeAmount")
	public R update(@Valid @RequestBody PlatformTradeAmountEntity platformTradeAmount) {
		return R.status(platformTradeAmountService.updateById(platformTradeAmount));
	}

	/**
	 * 平台交易额记录 新增或修改
	 */
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@Operation(summary = "新增或修改", description = "传入platformTradeAmount")
	public R submit(@Valid @RequestBody PlatformTradeAmountEntity platformTradeAmount) {
		return R.status(platformTradeAmountService.saveOrUpdate(platformTradeAmount));
	}

	/**
	 * 平台交易额记录 删除
	 */
	@PostMapping("/remove")
	@ApiOperationSupport(order = 7)
	@Operation(summary = "删除", description = "传入ids")
	public R remove(@Parameter(description = "主键集合", required = true) @RequestParam String ids) {
		return R.status(platformTradeAmountService.removeByIds(Func.toLongList(ids)));
	}


	/**
	 * 导出数据
	 */
	@GetMapping("/export-platformTradeAmount")
	@ApiOperationSupport(order = 9)
	@Operation(summary = "导出数据", description = "传入platformTradeAmount")
	public void exportPlatformTradeAmount(@ApiIgnore @RequestParam Map<String, Object> platformTradeAmount, BladeUser bladeUser, HttpServletResponse response) {
		QueryWrapper<PlatformTradeAmountEntity> queryWrapper = Condition.getQueryWrapper(platformTradeAmount, PlatformTradeAmountEntity.class);
		//if (!AuthUtil.isAdministrator()) {
		//	queryWrapper.lambda().eq(PlatformTradeAmount::getTenantId, bladeUser.getTenantId());
		//}
//		queryWrapper.lambda().eq(PlatformTradeAmountEntity::getIsDeleted, BladeConstant.DB_NOT_DELETED);
		List<PlatformTradeAmountExcel> list = platformTradeAmountService.exportPlatformTradeAmount(queryWrapper);
		ExcelUtil.export(response, "平台交易额记录数据" + DateUtil.time(), "平台交易额记录数据表", list, PlatformTradeAmountExcel.class);
	}

	/**
	 * 上传交易额
	 * @param file
	 * @return
	 */
	@PostMapping("/tradeAmountFile")
	@ApiOperationSupport(order = 20)
	@Operation(summary = "上传交易额", description = "文件")
	public R tradeAmountFile(MultipartFile file) {
		// 验证文件后缀[mq]，如果此处更改格式，请同步修改前端格式限制
		String fileName = file.getOriginalFilename();
		if (Func.isEmpty(fileName) || !"mq".equalsIgnoreCase(fileName.substring(fileName.lastIndexOf(".") + 1))) {
			return R.fail("文件格式非法！");
		}
		// 验证文件大小，此处限制500KB上限，由于文件大小为字节，此处乘以1024转为字节，注意此处如果更改，请同步更改前端限制大小
		if (file.getSize() > 500 * 1024) {
			return R.fail("文件大小超过上限！");
		}

		// 解析文件
		StringBuilder stringBuilder = new StringBuilder();
		try (BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream()))) {
			String line;
			while ((line = reader.readLine()) != null) {
				stringBuilder.append(line).append("\n");
			}
		} catch (IOException e) { }
		String fileInfoStr = stringBuilder.toString();
		log.info("上传交易额文件内容：{}", fileInfoStr);

		try {
			if (JSON.isValidObject(fileInfoStr)) {
				JSONObject fileInfoJson = JSON.parseObject(fileInfoStr);
				if (fileInfoJson.containsKey("licenseId") && fileInfoJson.containsKey("info")) {
					String licenseId = fileInfoJson.getString("licenseId");
					log.info("licenseId: {}", licenseId);

					// 最后一次上传记录
					QueryWrapper<PlatformTradeAmountEntity> tarQw = new QueryWrapper<>();
					tarQw.eq("license_id", licenseId);
					tarQw.orderByDesc("id");
					tarQw.last("limit 1");
					PlatformTradeAmountEntity lastRecord = platformTradeAmountService.getOne(tarQw);
					log.info("上一次上传交易额记录：{}", JSON.toJSONString(lastRecord));
					String lastSign = null;
					if (lastRecord != null) lastSign = lastRecord.getSign();

					// 解析验证加密内容
					List<PlatformTradeAmountEntity> tradeAmountList = new ArrayList<>();
					JSONArray tradeAmountArray = fileInfoJson.getJSONArray("info");
					for (int i = 0; i < tradeAmountArray.size(); i++) {
						String tradeAmountEncrypt = tradeAmountArray.getString(i);
						log.info("{} 密文: {}", i, tradeAmountEncrypt);

						// 根据licenseId，查询到私钥
						PlatformLicense license = platformLicenseService.getOne(Wrappers.<PlatformLicense>lambdaQuery().eq(PlatformLicense::getLicenseId, licenseId)
							.eq(PlatformLicense::getAuditStatus, AuditStatusType.PASS.getStatus())
							.eq(PlatformLicense::getIsDeleted, BladeConstant.DB_NOT_DELETED));
						if (license == null) return R.fail("没有找到平台授权管理信息！");

						// 根据私钥，解密交易额信息
						String tradeAmountInfo = license.getSecretType() == SecretType.SM2.getType() ?
							SM2Utils.decrypt(license.getPrivateKey(), tradeAmountEncrypt) : RSAUtil.decrypt(license.getPrivateKey(), tradeAmountEncrypt);
						if (tradeAmountInfo == null) return R.fail("解密失败！");
						log.info("{}  明文: {}", i, tradeAmountInfo);
						String[] tradeAmountSplit = tradeAmountInfo.split(",");

						if (tradeAmountSplit.length == 5) {
							if (lastSign != null) {
								// TODO 将采集记录加密  交易次数 + 交易额 + 开始时间 + 结束时间 + 上次hash
								String signStr = tradeAmountInfo.substring(0, tradeAmountInfo.lastIndexOf(",") + 1);
								signStr = signStr + lastSign;
								log.info("签名字符串：{}", signStr);
								String signText = DigestUtil.sha256Hex(signStr);
								log.info("签名：{}", signText);
								if (!tradeAmountSplit[4].equals(signText) && lastRecord != null)
									return R.fail("签名验证失败, 上次上传时间为：" + DateUtil.formatDateTime(lastRecord.getEndTime()));
							}
						} else return R.fail("文件解析失败");

						// 收集数据
						PlatformTradeAmountEntity platformTradeAmount = new PlatformTradeAmountEntity();
						platformTradeAmount.setTradeCount(Integer.valueOf(tradeAmountSplit[0]));
						platformTradeAmount.setTradeAmount(new BigDecimal(tradeAmountSplit[1]));
						platformTradeAmount.setSign(tradeAmountSplit[4]);
						platformTradeAmount.setStartTime(DateUtil.parse(tradeAmountSplit[2], DateUtil.PATTERN_DATETIME));
						platformTradeAmount.setEndTime(DateUtil.parse(tradeAmountSplit[3], DateUtil.PATTERN_DATETIME));
						platformTradeAmount.setLicenseId(licenseId);
						tradeAmountList.add(platformTradeAmount);
						lastSign = tradeAmountSplit[4];
					}

					// 存储数据
					for (PlatformTradeAmountEntity platformTradeAmount : tradeAmountList) {
						boolean save = platformTradeAmountService.save(platformTradeAmount);
						Assert.isTrue(save, "保存失败！");
					}
					return R.success("导入成功！");
				}
			}
		} catch (Exception e) {
			throw new RuntimeException(e);
		}

		return R.fail("文件解析失败");
	}

	/**
	 * 通过服务器公钥对参数做加密
	 * @return
	 */
	private String encryptInfo(String plainText, Integer secretType, String serverPublicKey) throws Exception {
		// 通过服务器公钥对参数做加密
		String encryptText = null;
		if (secretType == SecretType.SM2.getType()) encryptText = SM2Utils.encrypt(serverPublicKey, plainText); // 非对称加密，交易额内容
		else encryptText = RSAUtil.encrypt(serverPublicKey, plainText); // 非对称加密，交易额内容
		return encryptText;
	}

}
