package org.springblade.gateway.util;

import org.springblade.core.tool.utils.AesUtil;

import java.util.Base64;
public class AESUtils {

	public final  static  String secretKey = "KblZBTQ5t7TLYsif5SVs7fcJbpUj7igu";

	public static boolean isAESCiphertext(String input) {
		// 检查是否只包含 Base64 字符
		if (!input.matches("^[A-Za-z0-9+/=]+$")) {
			return false;
		}
		// 尝试 Base64 解码
		byte[] decodedBytes;
		try {
			decodedBytes = Base64.getDecoder().decode(input);
		} catch (IllegalArgumentException e) {
			return false; // 解码失败，说明不是有效的 Base64
		}
		// 检查解码后的字节长度是否符合 AES 的要求
		// AES 块大小是16字节，解码后的字节长度应该是16的倍数
		return decodedBytes.length % 16 == 0;
	}

	public static void main(String[] args) {
		String yy="t6csGXdcPwUR/INX2bmENGZHxF8edhQulLufFKrJrgk=";
		String xx= AesUtil.decryptFormBase64ToString(yy,secretKey);

		System.out.println(AesUtil.encryptToBase64("ondfdsl23=2333&pdsofdeel=2393479234",secretKey));
		System.out.println(xx);

	}


}
