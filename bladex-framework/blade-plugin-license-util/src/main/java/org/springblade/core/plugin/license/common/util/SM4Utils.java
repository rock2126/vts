package org.springblade.core.plugin.license.common.util;

import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.bouncycastle.pqc.math.linearalgebra.ByteUtils;
import org.springblade.core.tool.utils.Charsets;
import org.springblade.core.tool.utils.HexUtil;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.Charset;
import java.security.Key;
import java.security.SecureRandom;
import java.security.Security;

public class SM4Utils {

	static {
		if (Security.getProvider("BC") == null) {
			Security.addProvider(new BouncyCastleProvider());
		}
	}

	public static final String ALGORITHM_NAME = "SM4";
	// 加密算法/分组加密模式/分组填充方式
	// PKCS5Padding-以8个字节为一组进行分组加密
	// 定义分组加密模式使用：PKCS5Padding PKCS7Padding
	public static final String ALGORITHM_NAME_ECB_PADDING = "SM4/CBC/PKCS7Padding";
	// 128-32位16进制；256-64位16进制
	public static final int DEFAULT_KEY_SIZE = 128;

	//    private static final String ENCODING = "UTF-8";
	private static final Charset ENCODING = Charsets.UTF_8;

	/**
	 * 创建密码器初始化加密模式
	 *
	 * @param algorithmName 算法名称
	 * @param mode          加解密模式
	 * @param key
	 * @param iv
	 * @return
	 */
	private static Cipher generateCipher(String algorithmName, int mode, byte[] iv, byte[] key) throws Exception {
		Cipher cipher = Cipher.getInstance(algorithmName, BouncyCastleProvider.PROVIDER_NAME);
		Key sm4Key = new SecretKeySpec(key, ALGORITHM_NAME);
		if (algorithmName.contains("/ECB/")) {
			cipher.init(mode, sm4Key);
		} else {
			IvParameterSpec ivParameterSpec = new IvParameterSpec(iv);
			cipher.init(mode, sm4Key, ivParameterSpec);
		}
		return cipher;
	}

	/**
	 * 生成密钥，默认32位长度
	 *
	 * @return
	 * @throws Exception
	 */
	public static String generateKey() throws Exception {
		return generateKey(DEFAULT_KEY_SIZE);
	}

	/**
	 * 生产密钥
	 *
	 * @param keySize 128（32位长度） 、256（64位长度）
	 * @return
	 */
	public static String generateKey(int keySize) throws Exception {
		KeyGenerator kg = KeyGenerator.getInstance(ALGORITHM_NAME, BouncyCastleProvider.PROVIDER_NAME);
		kg.init(keySize, new SecureRandom());
		return HexUtil.encodeToString(kg.generateKey().getEncoded());
	}

	/**
	 * 加密
	 *
	 * @param hexKey   密钥
	 * @param ivStr    偏移量
	 * @param paramStr 加密字符
	 * @return
	 */
	public static String encryptToBase64(String hexKey, String ivStr, String paramStr) {
		String cipherText = "";
		try {
			// 16进制字符串-->byte[]
			byte[] keyData = HexUtil.decode(hexKey);
			// String-->byte[]
			byte[] srcData = paramStr.getBytes(ENCODING);

			byte[] iv = HexUtil.decode(ivStr);
			// 加密后的数组
			byte[] cipherArray = encrypt(keyData, iv, srcData);
			// byte[]-->hexString
			cipherText = HexUtil.encodeToString(cipherArray);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return cipherText;
	}

	/**
	 * 加密
	 *
	 * @param key  密钥
	 * @param iv   偏移量
	 * @param data 加密数据
	 * @return
	 * @throws Exception
	 */
	public static byte[] encrypt(byte[] key, byte[] iv, byte[] data) throws Exception {
		Cipher cipher = generateCipher(ALGORITHM_NAME_ECB_PADDING, Cipher.ENCRYPT_MODE, iv, key);
		return cipher.doFinal(data);
	}

	/**
	 * 解密
	 *
	 * @param hexKey     密钥
	 * @param ivStr      偏移量
	 * @param cipherText 待解密字符
	 * @return
	 */
	public static String decryptFormBase64ToString(String hexKey, String ivStr, String cipherText) {
		// hexString-->byte[]
		byte[] keyData = ByteUtils.fromHexString(hexKey);
		// hexString-->byte[]
		byte[] cipherData = ByteUtils.fromHexString(cipherText);
		byte[] iv = ByteUtils.fromHexString(ivStr);
		// 解密
		byte[] srcData = decrypt(keyData, iv, cipherData);
		// byte[]-->String
		return srcData == null ? null : new String(srcData, ENCODING);
	}

	/**
	 * sm4解密
	 *
	 * @param key        密钥
	 * @param iv         偏移量
	 * @param cipherText 待解密字符
	 * @return
	 */
	public static byte[] decrypt(byte[] key, byte[] iv, byte[] cipherText) {
		try {
			Cipher cipher = generateCipher(ALGORITHM_NAME_ECB_PADDING, Cipher.DECRYPT_MODE, iv, key);
			return cipher.doFinal(cipherText);
		} catch (Exception e) {
		}
		return null;
	}

}
