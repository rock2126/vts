package org.springblade.plugin.license.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Assert;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.log.exception.ServiceException;
import org.springblade.core.log.logger.BladeLogger;
import org.springblade.core.mp.base.BaseServiceImpl;
import org.springblade.core.plugin.license.common.enmus.SecretType;
import org.springblade.core.plugin.license.common.util.*;
import org.springblade.plugin.license.enmus.AuditStatusType;
import org.springblade.plugin.license.entity.PlatformLicense;
import org.springblade.plugin.license.entity.PlatformTradeAmountEntity;
import org.springblade.plugin.license.mapper.PlatformLicenseMapper;
import org.springblade.plugin.license.service.IPlatformLicenseService;
import org.springblade.plugin.license.service.IPlatformTradeAmountService;
import org.springblade.plugin.license.util.LicenseEncryptUtil;
import org.springblade.plugin.license.vo.CollectTradeAmountVO;
import org.springblade.plugin.license.vo.PlatformLicenseVO;
import org.springblade.core.secure.BladeUser;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.constant.BladeConstant;
import org.springblade.core.tool.jackson.JsonUtil;
import org.springblade.core.tool.utils.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

import static org.springblade.core.plugin.license.common.constant.UtilConstant.*;

/**
 * License管理-平台授权管理 服务实现类
 *
 * @author zhaoxz
 * @since 2022-07-03
 */
@Slf4j
@Service
public class PlatformLicenseServiceImpl extends BaseServiceImpl<PlatformLicenseMapper, PlatformLicense> implements IPlatformLicenseService {

	@Resource
	public BladeLogger bladeLogger;
	@Autowired
	public IPlatformTradeAmountService platformTradeAmountService;

	/**
	 * 是否开启审核状态（默认不开启）
	 */
	@Value("${blade.plugin.license.admin.audit-enable:#{false}}")
	public boolean enableAudit;

	/**
	 * 远程检查开启后URL
	 */
	@Value("${blade.plugin.license.admin.remote-check-url}")
	public String remoteCheckUrl;

	@Override
	public IPage<PlatformLicenseVO> selectLicensePage(IPage<PlatformLicenseVO> page, PlatformLicenseVO license) {
		return page.setRecords(baseMapper.selectLicensePage(page, license));
	}

	/**
	 * 保存或更新license
	 *
	 * @param entity
	 * @return
	 */
	@Override
	public boolean saveOrUpdate(PlatformLicense entity) {
		// 审核逻辑判断
		if (!enableAudit && Func.isEmpty(entity.getId())) {
			// 未开启审核，且新增记录
			entity.setAuditStatus(AuditStatusType.PASS.getStatus());
			entity.setAuditComment("未开启审核功能，默认审核通过");
		} else if (enableAudit) {
			// 开启审核 -- 新增记录：默认待审核，  编辑记录：重新审核，并清空审核意见
			entity.setAuditStatus(AuditStatusType.WAIT.getStatus());
			entity.setAuditComment("");
		}

		// licenseId为空，则自主生成一个
		if (Func.isEmpty(entity.getLicenseId())) {
			entity.setLicenseId(String.format("%s%s", DateUtil.format(new Date(), "yyyyMMdd"), StringUtil.randomUUID()));
		}

		// 写操作记录
		BladeUser user = AuthUtil.getUser();
		bladeLogger.info("license",
				String.format("用户[%s-%s]操作[%s]了资源授权[LicenseId:%s-%s]",
						user.getUserId(), user.getUserName(), Func.isEmpty(entity.getId()) ? "新增" : "编辑", entity.getLicenseId(), entity.getProjectName()));

		// 保存数据
		return super.saveOrUpdate(entity);
	}

	/**
	 * license审核
	 *
	 * @param id
	 * @param auditStatus  审核状态
	 * @param auditComment 审核意见
	 * @return
	 */
	@Override
	public boolean auditLicense(Long id, String auditStatus, String auditComment) {
		if (!enableAudit) {
			throw new ServiceException("审核功能未开启，请联系管理员！");
		}
		PlatformLicense license = getById(id);
		if (Func.isEmpty(license)) {
			throw new ServiceException("数据不合法！");
		}
		if (AuditStatusType.PASS.getStatus().equals(license.getAuditStatus())) {
			throw new ServiceException("数据已审核，请勿重复审核！");
		}
		// 处理机器码中特殊字符
		license.setMachineSn(Func.toStrList(license.getMachineSn()).stream()
				.map(item -> GetMachineUtil.deleteSpiceStr(item)).collect(Collectors.joining(",")));
		license.setAuditStatus(auditStatus);
		license.setAuditComment(auditComment);
		// 防止更新license参数信息，为null时不更新字段
		license.setLicenseParams(null);

		BladeUser user = AuthUtil.getUser();
		bladeLogger.info("license", String.format("用户[%s-%s]操作[%s]资源授权[LicenseId:%s-%s]，审核意见[{}]",
				user.getUserId(), user.getUserName(), AuditStatusType.get(auditStatus).getName(),
				license.getLicenseId(), license.getProjectName(), auditComment));
		return updateById(license);
	}

	/**
	 * 构建License加密参数串
	 *
	 * @param license    License对象
	 * @param privateKey
	 * @return
	 */
	public String buildLicenseEncryptParams(PlatformLicense license, String privateKey) {
		Map<String, Object> params = new HashMap<>();
		// lic基础信息
		params.put("licenseId", license.getLicenseId());
		params.put("licenseType", license.getLicenseType());
		params.put("machineSn", license.getMachineSn());
		params.put("validateDate", license.getValidateDate().getTime());
		params.put("gracePeriod", license.getGracePeriod());

		// 远程验证，把地址加到参数内容
		if ("2".equals(license.getRemoteCheckEnable())) {
			if (Func.isEmpty(remoteCheckUrl)) {
				throw new ServiceException("操作失败，远程校验配置错误！");
			}
			params.put("address", remoteCheckUrl);
		}

		// 添加校验license服务器唯一标识
		params.put("unique", "DA8E1604B20051603991DF059D752AE6");

		// lic业务属性
		params.putAll(JSON.parseObject(Func.toStr(license.getLicenseParams()), Map.class));
		log.debug("License管理，编译License文件，内容：{}", params);
		String encryptLic = "";
		try {
			if (Func.isEmpty(privateKey)) {
				privateKey = license.getPrivateKey();
			}
			if (license.getSecretType() == SecretType.SM2.getType()) {
				encryptLic = LicenseEncryptUtil.encryptLicenseStr(SecretType.SM2.getType(), privateKey, Func.toJson(params));
			} else if (license.getSecretType() == SecretType.RSA.getType()) {
				encryptLic = LicenseEncryptUtil.encryptLicenseStr(SecretType.RSA.getType(), privateKey, Func.toJson(params));
			} else {
				encryptLic = LicenseEncryptUtil.encryptLicenseStr(SecretType.DEFAULT_RSA.getType(), privateKey, Func.toJson(params));
			}
		} catch (Exception e) {
			throw new ServiceException("操作失败，授权加密失败！");
		}

		if (Func.isEmpty(encryptLic)) {
			throw new ServiceException("操作失败，授权加密失败！");
		}
		return encryptLic;
	}

	/**
	 * 构建lic文件
	 *
	 * @param license
	 * @return 文件本地临时存储地址
	 */
	@Override
	@Transactional
	public String buildLicenseFile(PlatformLicense license) {
		// 判断审核状态，开启状态下未审核通过数据不允许下载
		if (enableAudit && !AuditStatusType.PASS.getStatus().equals(license.getAuditStatus())) {
			throw new ServiceException("请在审核通过后下载资源！");
		}

		// 写操作记录
		BladeUser user = AuthUtil.getUser();
		bladeLogger.info("license",
				String.format("用户[%s-%s]下载了资源授权[%s-%s]文件",
						user.getUserId(), user.getUserName(), license.getLicenseId(), license.getProjectName()));

		// 密钥对处理
		Map<String, String> keyInfo = null;
		// TODO 首次构建生成公钥私钥
		if (license.getPrivateKey() == null || license.getPublicKey() == null) {
			if (license.getSecretType() == SecretType.SM2.getType()) {
				keyInfo = SM2Utils.genKeyPair0();
				license.setSecretType(SecretType.SM2.getType());
			} else if (license.getSecretType() == SecretType.RSA.getType()) {
				keyInfo = RSAUtil.genKeyPair0();
				license.setSecretType(SecretType.RSA.getType());
			} else {
				keyInfo = new HashMap<>();
				keyInfo.put(PUBLIC_KEY, DEFAULT_RSA_PUBLIC_KEY);
				keyInfo.put(PRIVATE_KEY, DEFAULT_RSA_PRIVATE_KEY);
				license.setSecretType(SecretType.DEFAULT_RSA.getType());
			}
			if (Func.isEmpty(keyInfo)) {
				throw new ServiceException("密钥生成失败，请重试！");
			}

			// 设置公私密钥
			license.setPublicKey(keyInfo.get(PUBLIC_KEY));
			license.setPrivateKey(keyInfo.get(PRIVATE_KEY));
//			license.setLicenseParams(null);
			// 更新数据库信息
			updateById(license);
		} else {
			keyInfo = new HashMap<>();
			keyInfo.put(PUBLIC_KEY, license.getPublicKey());
			keyInfo.put(PRIVATE_KEY, license.getPrivateKey());
		}

		// 构建加密参数串
		String encryptLic = buildLicenseEncryptParams(license, keyInfo.get(PRIVATE_KEY));

		// 组合文件内容信息（注意此处内容不要修改换行，不然会影响文件上传授权更新的解析）
		StringBuffer content = new StringBuffer("------------------------ 加密方式 ------------------------\n");
		content.append(SecretType.getName(license.getSecretType()));
		content.append("，上传时，请选择此加密类型，否则会上传失败！");
		content.append("\n");
		content.append("\n");
		content.append("------------------------ 公钥信息 ------------------------\n");
		content.append(keyInfo.get(PUBLIC_KEY));
		content.append("\n");
		content.append("\n");
		content.append("\n");
		content.append("----------------------- 授权信息 -------------------\n");
		content.append(encryptLic);
		// 临时文件路径
		String tempFilePath = String.format("%s/%s/license.mq", FileUtil.getTempDirPath(), license.getId());
		LicenseEncryptUtil.createLicFile(content.toString(), tempFilePath);

		return tempFilePath;
	}


	/**
	 * License远程校验，外部请控制licenseID的校验频次，否则容易被攻击
	 *
	 * @param nonce
	 * @param timestamp
	 * @param licenseId  LicenseId
	 * @param encryptLic 对称加密密文
	 * @return
	 * @throws Exception
	 */
	@Override
	public String checkRemoteLicense(String nonce, String timestamp, String licenseId, String encryptLic, String clientPublicKey, String sign, String encryptSymmetryKey) {

		// 根据licenseId，查询到私钥
		PlatformLicense license = this.getOne(Wrappers.<PlatformLicense>lambdaQuery().eq(PlatformLicense::getLicenseId, licenseId)
				.eq(PlatformLicense::getAuditStatus, AuditStatusType.PASS.getStatus())
				.eq(PlatformLicense::getIsDeleted, BladeConstant.DB_NOT_DELETED));

		// 根据私钥，解密对称秘钥
		String symmetryKey = license.getSecretType() == SecretType.SM2.getType() ?
				SM2Utils.decrypt(license.getPrivateKey(), encryptSymmetryKey) : RSAUtil.decrypt(license.getPrivateKey(), encryptSymmetryKey);
		if (Func.isEmpty(symmetryKey)) {
			log.warn("License，远程授权，授权校验失败，非对称数据解密失败！");
			throw new ServiceException("授权校验失败！");
		}

		// 校验签名是否合法
		if (!SignUtil.verifySign(timestamp, nonce, symmetryKey, license.getSecretType(), clientPublicKey, encryptLic, sign)) {
			log.warn("License，远程授权，授权校验失败，签名不匹配！");
			throw new ServiceException("授权校验失败！");
		}

		// 根据对称密文解密License信息
		String licStr = license.getSecretType() == SecretType.SM2.getType()
				? SM4Utils.decryptFormBase64ToString(symmetryKey, symmetryKey, encryptLic) : AesUtil.decryptFormBase64ToString(encryptLic, symmetryKey);
		Map<String, String> licMap = JsonUtil.readMap(Func.toStr(licStr, "{}"), String.class, String.class);
		if (Func.isEmpty(licMap) || licMap.size() == 0) {
			log.warn("License，远程授权，授权校验失败，License密文解密失败");
			throw new ServiceException("授权校验失败！");
		}

//		// TODO 解密License信息在licMap中获取交易量信息
//		log.info("交易额：{}", licMap.get("tradeAmount"));

		if (!"2".equals(license.getRemoteCheckEnable())) {
			log.warn("License，远程授权，授权校验失败，不支持远程授权");
			throw new ServiceException("授权校验失败！");
		}
		// 验证license参数内容，机器码、宽限天数、业务参数之类


		if (license.getSecretType() == SecretType.SM2.getType()) {
			return SM4Utils.encryptToBase64(symmetryKey, symmetryKey, String.valueOf(true));
		} else {
			return AesUtil.encryptToBase64(String.valueOf(true), symmetryKey);
		}
	}
}
