package org.springblade.gateway.util;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;

public class AESEncryption {

	public static void main(String[] args) throws Exception {
		String plainText = "your_invitation_parameter";
		SecretKey secretKey = generateKey();
		String encryptedLink = encrypt(plainText, secretKey);

		System.out.println("Encrypted Invitation Link: " + encryptedLink);
	}

	public static String encrypt(String plainText, SecretKey key) throws Exception {
		// 生成随机IV
		byte[] iv = new byte[16];
		Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
		cipher.init(Cipher.ENCRYPT_MODE, key, new IvParameterSpec(iv));

		// 加密
		byte[] encryptedBytes = cipher.doFinal(plainText.getBytes());

		// 组合IV和密文，进行Base64编码
		byte[] combined = new byte[iv.length + encryptedBytes.length];
		System.arraycopy(iv, 0, combined, 0, iv.length);
		System.arraycopy(encryptedBytes, 0, combined, iv.length, encryptedBytes.length);

		return Base64.getUrlEncoder().encodeToString(combined);
	}

	public static SecretKey generateKey() throws Exception {
		KeyGenerator keyGen = KeyGenerator.getInstance("AES");
		keyGen.init(128); // 可以选择 AES-128, AES-192, AES-256
		return keyGen.generateKey();
	}
}
