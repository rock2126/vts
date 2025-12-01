package org.springblade.plugin.license.util;

import lombok.extern.slf4j.Slf4j;
import org.springblade.core.log.exception.ServiceException;
import org.springblade.core.tool.utils.AesUtil;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * 授权信息加密
 */
@Slf4j
public class LicenseEncrypt {

	/**
	 * 授权信息加密
	 * @param licenseInfoStr 授权信息字符串
	 * @return
	 */
	public static String licenseEncrypt(String licenseInfoStr, Duration licenseCacheEx) {
		// 截止有效时间戳
		long nowSecond = Instant.now().getEpochSecond();// 获取秒级时间戳
		long validSecond = nowSecond + licenseCacheEx.getSeconds();
		// 加密 （有效时间戳 + 加密字符串）
		String aesKey = AesUtil.genAesKey();	// 生成秘钥
		String licenseDecryptStr = AesUtil.encryptToBase64(validSecond + licenseInfoStr, aesKey);
		// 密文和秘钥混淆
		String confuseStr = mixStrings(licenseDecryptStr, aesKey);
		return confuseStr;
	}

	/**
	 * 授权信息解密
	 * @param licenseEncryptStr
	 * @return
	 */
	public static String licenseDecrypt(String licenseEncryptStr) {
		// 验证、分解密文和秘钥混淆信息
		if (licenseEncryptStr.length() <= 32) throw new ServiceException("授权信息有误！");
		String[] licenseStr = separateStrings(licenseEncryptStr, licenseEncryptStr.length() - 32, 32);
		if (licenseStr.length != 2) throw new ServiceException("授权信息有误！");
		String licenseDecryptStr = licenseStr[0];
		String aesKey = licenseStr[1];
		// 解密、分解有效时间戳和加密字符串
		String validSecondLicenseInfo = AesUtil.decryptFormBase64ToString(licenseDecryptStr, aesKey);
		if (validSecondLicenseInfo.length() <= 10) throw new ServiceException("授权信息有误！");
		String validSecond = validSecondLicenseInfo.substring(0, 10);
		String licenseInfo = validSecondLicenseInfo.substring(10);
		// 校验授权加密有效时间戳
		long nowSecond = Instant.now().getEpochSecond();// 获取秒级时间戳
		if (nowSecond > Long.parseLong(validSecond)) throw new ServiceException("授权信息失效！");
		return licenseInfo;
	}

	/**
	 * 混淆多个字符串
	 * @param str1
	 * @param str2
	 * @return
	 */
	public static String mixStrings(String str1, String str2) {
		StringBuilder mixedString = new StringBuilder();
		int maxLength = Math.max(str1.length(), str2.length());

		for (int i = 0; i < maxLength; i++) {
			if (i < str1.length()) {
				mixedString.append(str1.charAt(i));
			}
			if (i < str2.length()) {
				mixedString.append(str2.charAt(i));
			}
		}

		return mixedString.toString();
	}

	/**
	 * 将混淆后的字符串分开
	 * @param mixedString
	 * @param length1
	 * @param length2
	 * @return
	 */
	public static String[] separateStrings(String mixedString, int length1, int length2) {
		StringBuilder str1 = new StringBuilder();
		StringBuilder str2 = new StringBuilder();
		int index = 0;

		// 提取第一个字符串
		for (int i = 0; i < length1; i++) {
			if (index < mixedString.length()) {
				str1.append(mixedString.charAt(index));
				index++;
			}
			if (index < mixedString.length() && i < length2) {
				str2.append(mixedString.charAt(index));
				index++;
			}
		}

		// 处理第二个字符串剩余部分
		while (index < mixedString.length()) {
			str2.append(mixedString.charAt(index));
			index++;
		}

		return new String[]{str1.toString(), str2.toString()};
	}

}
