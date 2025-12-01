package org.springblade.core.plugin.license.common.util;

import org.springblade.core.tool.utils.Base64Util;
import org.springblade.core.tool.utils.HexUtil;

import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.security.*;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.HashMap;
import java.util.Map;

import static org.springblade.core.plugin.license.common.constant.UtilConstant.PRIVATE_KEY;
import static org.springblade.core.plugin.license.common.constant.UtilConstant.PUBLIC_KEY;

public class RSAUtil {

	/**
	 * 随机生成密钥对
	 */
	public static Map<String, String> genKeyPair0() {
		// 基于RSA算法生成 公私钥对
		KeyPairGenerator keyPairGen = null;
		try {
			keyPairGen = KeyPairGenerator.getInstance("RSA");
		} catch (NoSuchAlgorithmException e) {
			e.printStackTrace();
			return null;
		}
		// 初始化密钥对生成器 大小为1024位
		keyPairGen.initialize(2048, new SecureRandom());
		// 生成密钥对 保存在keyPair中
		KeyPair keyPair = keyPairGen.generateKeyPair();
		// 得到私钥
		RSAPrivateKey privateKey = (RSAPrivateKey) keyPair.getPrivate();
		// 得到公钥
		RSAPublicKey publicKey = (RSAPublicKey) keyPair.getPublic();
		// 得到私钥字符串
		String privateKeyString = Base64Util.encodeToString(privateKey.getEncoded());
		// 得到公钥字符串
		String publicKeyString = Base64Util.encodeToString(publicKey.getEncoded());
		Map<String, String> keyInfo = new HashMap<>();
		keyInfo.put(PUBLIC_KEY, publicKeyString);
		keyInfo.put(PRIVATE_KEY, privateKeyString);
		return keyInfo;
	}

	/**
	 * 从字符串中读取公钥
	 *
	 * @param publicKeyStr
	 * @return RSAPublicKey
	 * @throws Exception
	 */
	public static RSAPublicKey loadPublicKeyByStr(String publicKeyStr) throws Exception {
		byte[] buffer = Base64Util.decodeFromString(publicKeyStr);
		try {
			KeyFactory keyFactory = KeyFactory.getInstance("RSA");
			X509EncodedKeySpec keySpec = new X509EncodedKeySpec(buffer);
			return (RSAPublicKey) keyFactory.generatePublic(keySpec);
		} catch (NoSuchAlgorithmException e) {
			throw new Exception("算法不存在");
		} catch (InvalidKeySpecException e) {
			throw new Exception("公钥非法");
		}
	}

	/**
	 * 从字符串中读取私钥
	 *
	 * @param privateKeyStr
	 * @return RSAPrivateKey
	 * @throws Exception
	 */
	public static RSAPrivateKey loadPrivateKeyByStr(String privateKeyStr) throws Exception {
		byte[] buffer = Base64Util.decodeFromString(privateKeyStr);
		try {
			KeyFactory keyFactory = KeyFactory.getInstance("RSA");
			PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(buffer);
			return (RSAPrivateKey) keyFactory.generatePrivate(keySpec);
		} catch (NoSuchAlgorithmException e) {
			throw new Exception("算法不存在");
		} catch (InvalidKeySpecException e) {
			throw new Exception("私钥非法");
		}
	}

	/**
	 * 私钥签名
	 *
	 * @param privateKey 私钥
	 * @param data       待签名数据
	 * @return 签名
	 */
	public static String sign(PrivateKey privateKey, String data) throws Exception {
		byte[] keyBytes = privateKey.getEncoded();
		PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(keyBytes);
		KeyFactory keyFactory = KeyFactory.getInstance("RSA");
		PrivateKey key = keyFactory.generatePrivate(keySpec);
		Signature signature = Signature.getInstance("MD5withRSA");
		signature.initSign(key);
		signature.update(data.getBytes());
		return new String(Base64Util.encode(signature.sign()));

	}

	/**
	 * 公钥验签
	 *
	 * @param publicKey 公钥
	 * @param srcData   原始字符串
	 * @param sign      签名
	 * @return 是否验签通过
	 */
	public static boolean verify(PublicKey publicKey, String srcData, String sign) throws Exception {
		byte[] keyBytes = publicKey.getEncoded();
		X509EncodedKeySpec keySpec = new X509EncodedKeySpec(keyBytes);
		KeyFactory keyFactory = KeyFactory.getInstance("RSA");
		PublicKey key = keyFactory.generatePublic(keySpec);
		Signature signature = Signature.getInstance("MD5withRSA");
		signature.initVerify(key);
		signature.update(srcData.getBytes());
		return signature.verify(Base64Util.decode(sign.getBytes()));

	}

	/**
	 * 公钥加密过程
	 *
	 * @param publicKey     公钥
	 * @param plainTextData 明文数据
	 * @return 明文
	 * @throws Exception 加密过程中的异常信息
	 */
	public static String encrypt(String publicKey, String plainTextData) throws Exception {
		return encrypt(loadPublicKeyByStr(publicKey), plainTextData.getBytes());
	}

	/**
	 * 公钥加密过程
	 *
	 * @param publicKey     公钥
	 * @param plainTextData 明文数据
	 * @return 明文
	 * @throws Exception 加密过程中的异常信息
	 */
	public static String encrypt(RSAPublicKey publicKey, byte[] plainTextData) throws Exception {
		if (publicKey == null) {
			throw new Exception("加密私钥为空, 请设置");
		}
		Cipher cipher = null;
		try {
			// 使用默认RSA
			cipher = Cipher.getInstance("RSA");
			cipher.init(Cipher.ENCRYPT_MODE, publicKey);
			byte[] output = cipher.doFinal(plainTextData);
			return HexUtil.encodeToString(output);
		} catch (NoSuchAlgorithmException e) {
			throw new Exception("无此加密算法");
		} catch (NoSuchPaddingException e) {
			e.printStackTrace();
			return null;
		} catch (InvalidKeyException e) {
			throw new Exception("加密私钥非法,请检查");
		} catch (IllegalBlockSizeException e) {
			throw new Exception("明文长度非法");
		} catch (BadPaddingException e) {
			throw new Exception("明文数据已损坏");
		}
	}

	/**
	 * 私钥解密过程
	 *
	 * @param privateKey 私钥
	 * @param cipherData 密文数据
	 * @return 明文
	 * @throws Exception 解密过程中的异常信息
	 */
	public static String decrypt(String privateKey, String cipherData) {
		try {
			return decrypt(loadPrivateKeyByStr(privateKey), HexUtil.decode(cipherData));
		} catch (Exception e) {
			e.printStackTrace();
		}
		return null;
	}

	/**
	 * 私钥解密过程
	 *
	 * @param privateKey 私钥
	 * @param cipherData 密文数据
	 * @return 明文
	 * @throws Exception 解密过程中的异常信息
	 */
	public static String decrypt(RSAPrivateKey privateKey, byte[] cipherData) throws Exception {
		if (privateKey == null) {
			throw new Exception("解密私钥为空, 请设置");
		}
		Cipher cipher = null;
		try {
			// 使用默认RSA
			cipher = Cipher.getInstance("RSA");
			cipher.init(Cipher.DECRYPT_MODE, privateKey);
			byte[] output = cipher.doFinal(cipherData);
			return HexUtil.decodeToString(HexUtil.encodeToString(output));
		} catch (NoSuchAlgorithmException e) {
			throw new Exception("无此解密算法");
		} catch (NoSuchPaddingException e) {
			e.printStackTrace();
			return null;
		} catch (InvalidKeyException e) {
			throw new Exception("解密私钥非法,请检查");
		} catch (IllegalBlockSizeException e) {
			throw new Exception("密文长度非法");
		} catch (BadPaddingException e) {
			throw new Exception("密文数据已损坏");
		}
	}

}
