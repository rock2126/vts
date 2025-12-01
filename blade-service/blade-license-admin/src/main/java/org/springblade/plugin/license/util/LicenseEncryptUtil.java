package org.springblade.plugin.license.util;

import lombok.extern.slf4j.Slf4j;
import org.springblade.core.plugin.license.common.enmus.SecretType;
import org.springblade.core.plugin.license.common.util.RSAUtil;
import org.springblade.core.plugin.license.common.util.SM2Utils;
import org.springblade.core.plugin.license.common.util.SM4Utils;
import org.springblade.core.tool.utils.AesUtil;
import org.springblade.core.tool.utils.FileUtil;
import org.springblade.core.tool.utils.Func;

import java.io.File;

/**
 * License工具类，负责生成文件和加密JSON串
 */
@Slf4j
public class LicenseEncryptUtil {

	/**
	 * 生成lic文件
	 *
	 * @param encryptLic
	 * @param filePath
	 * @return
	 */
	public static boolean createLicFile(String encryptLic, String filePath) {
		// 将密钥对写入到文件
		File writeFile = new File(filePath);
		log.debug("Lic管理，创建文件，地址：{}", writeFile.getAbsolutePath());
		// 获取父级目录，创建目录结构（避免目录结构不存在失败）
		File parentFileDir = writeFile.getParentFile();
		if (parentFileDir != null && !parentFileDir.exists()) {
			parentFileDir.mkdirs();
		}
		FileUtil.writeToFile(writeFile, encryptLic);
		return true;
	}

	public static String encryptLicenseStr(Integer secretType, String privateKey, String licenseJsonStr) throws Exception {

		// 生成32位随机对称密钥
		String key = null;
		// 对称加密license的json字符串
		String encData = null;
		// 密文 HEX 长度
		String encDataLength = null;
		// 签名，通过非对称私钥进行签名
		String sign = null;

		if (SecretType.SM2.getType() == secretType) {
			key = SM4Utils.generateKey();
			encData = SM4Utils.encryptToBase64(key, key, licenseJsonStr);
			encDataLength = Integer.toHexString(encData.length());
			sign = SM2Utils.sign(SM2Utils.loadPrivateKeyByStr(privateKey), encData);
		} else if (SecretType.RSA.getType() == secretType) {
			key = AesUtil.genAesKey();
			encData = AesUtil.encryptToBase64(licenseJsonStr, key);
			encDataLength = Integer.toHexString(encData.length());
			sign = RSAUtil.sign(RSAUtil.loadPrivateKeyByStr(privateKey), encData);
		} else {
			key = AesUtil.genAesKey();
			encData = AesUtil.encryptToBase64(licenseJsonStr, key);
			encDataLength = Integer.toHexString(encData.length());
			sign = RSAUtil.sign(RSAUtil.loadPrivateKeyByStr(privateKey), encData);
		}

		// 16进制字符串长度大于最大值（保证是个位数）
		if (Func.isEmpty(encDataLength) || encDataLength.length() >= 10) {
			throw new IllegalArgumentException("字符串长度超限");
		}

		// 拼接 aes密钥、aes密文长度下标、aes密文长度、aes密文、签名
		return new StringBuffer(key)
				.append(encDataLength.length()).append("==")
				.append(encDataLength)
				.append(encData)
				.append(sign).toString();
	}
}
