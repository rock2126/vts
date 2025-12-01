package org.trade.agent.util;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;
import java.security.MessageDigest;
import java.util.Base64;

public class ShortLinkGenerator {

//	public static void main(String[] args) throws Exception {
//		String params = "indereCde=22234322&groupaddId=223432111243323422434423432422";
//		SecretKey secretKey = generateKey(); // 生成密钥
//		String encryptedLink = encrypt(params, secretKey);
//		// 使用 Base64 编码
//		String base64Encoded = Base64.getUrlEncoder().encodeToString(encryptedLink.getBytes());
//		// 生成短链接
//		String shortLink = md5AndShorten(base64Encoded);
//		System.out.println("Short Invitation Link: " + shortLink);
//		// 还原过程
//		String decryptedLink = decrypt(new String(Base64.getUrlDecoder().decode(base64Encoded)), secretKey);
//		System.out.println("Decrypted Invitation Parameters: " + decryptedLink);
//	}

	public static String encryptParam(String params) {
		try {
			SecretKey secretKey = generateKey(); // 生成密钥
			String encryptedLink = encrypt(params, secretKey);
			// 使用 Base64 编码
			String base64Encoded = Base64.getUrlEncoder().encodeToString(encryptedLink.getBytes());
			// 生成短链接
			String encryptParam = md5AndShorten(base64Encoded);
			return encryptParam;
		} catch (Exception e) {
		}
		return null;
	}

	public static String encrypt(String plainText, SecretKey key) throws Exception {
		byte[] iv = new byte[16]; // 生成 IV
		Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
		cipher.init(Cipher.ENCRYPT_MODE, key, new IvParameterSpec(iv));

		byte[] encryptedBytes = cipher.doFinal(plainText.getBytes());
		return Base64.getEncoder().encodeToString(encryptedBytes);
	}

	public static String decrypt(String encryptedText, SecretKey key) throws Exception {
		Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
		byte[] iv = new byte[16]; // IV 应与加密时相同
		cipher.init(Cipher.DECRYPT_MODE, key, new IvParameterSpec(iv));

		byte[] decryptedBytes = cipher.doFinal(Base64.getDecoder().decode(encryptedText));
		return new String(decryptedBytes);
	}

	public static SecretKey generateKey() throws Exception {
		KeyGenerator keyGen = KeyGenerator.getInstance("AES");
		keyGen.init(128); // 选择密钥长度
		return keyGen.generateKey();
	}

	public static String md5AndShorten(String input) throws Exception {
		MessageDigest digest = MessageDigest.getInstance("MD5");
		byte[] hash = digest.digest(input.getBytes());

		// 取前 10 个字符并转换为十六进制
		StringBuilder shortLink = new StringBuilder();
		for (int i = 0; i < 5; i++) { // 5 个字节转为 10 个十六进制字符
			shortLink.append(String.format("%02x", hash[i]));
		}

		return shortLink.toString();
	}
}
