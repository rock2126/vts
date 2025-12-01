package org.trade.crm.util;

import cn.hutool.crypto.Mode;
import cn.hutool.crypto.Padding;
import cn.hutool.crypto.symmetric.AES;

import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
public class AesUtils {
	public static AES getAes() {
		AES aes = new AES(Mode.CFB, Padding.NoPadding,
			new SecretKeySpec("thanks,blade".getBytes(), "AES"),
			new IvParameterSpec("thanks,blade".getBytes()));
		return aes;
	}
}
