//package org.trade.payment.common;
//
//
//import org.web3j.crypto.*;
//import org.web3j.utils.Numeric;
//
//import java.security.NoSuchAlgorithmException;
//import java.util.List;
//
//public class MnemonicRecovery {
//
//	public static void main(String[] args) throws Exception {
//		// 1. 输入助记词（15个单词）
//		String mnemonic = "knee brick prosper session ostrich atom film affair distance brick soldier awesome guitar oven diesel";
//
//		// 2. 验证助记词是否符合 BIP39 规范（15位需要手动验证）
//		if (!MnemonicUtils.validateMnemonic(mnemonic)) {
//			throw new IllegalArgumentException("无效的助记词");
//		}
//
//		// 3. 生成种子（Seed）: BIP39 标准
//		String passphrase = ""; // 密码（如有）
//		byte[] seed = MnemonicUtils.generateSeed(mnemonic, passphrase);
//
//		// 4. 生成主密钥：BIP32 标准
//		Bip32ECKeyPair masterKeyPair = Bip32ECKeyPair.generateKeyPair(seed);
//
//		// 5. 定义派生路径：m/44/60/0/0/1 → 转换为 BIP32 索引数组
//		int[] path = new int[]{
//			44,    // BIP44 purpose (未强化)
//			60,    // 以太坊 Coin Type (未强化)
//			0,     // 账户索引 (未强化)
//			0,     // 外部地址（change=0）
//			1      // 地址索引
//		};
//
//		// 6. 按路径派生密钥对
//		Bip32ECKeyPair derivedKeyPair = Bip32ECKeyPair.deriveKeyPair(masterKeyPair, path);
//
//		// 7. 生成以太坊地址和私钥
//		Credentials credentials = Credentials.create(derivedKeyPair);
//		String address = credentials.getAddress();
//		String privateKey = Numeric.toHexStringNoPrefix(derivedKeyPair.getPrivateKeyBytes33());
//
//		// 8. 输出结果
//		System.out.println("助记词: " + mnemonic);
//		System.out.println("派生路径: " + formatPath(path));
//		System.out.println("私钥:" + privateKey);
//		Credentials credentials2 = Credentials.create(privateKey);
//		String address2 = credentials.getAddress(); // 自动推导地址
//		System.out.println("私钥推导出来的钱包地址"+address2);
//		System.out.println("地址: " + address);
//	}
//
//	// 格式化路径为字符串（如 m/44/60/0/0/1）
//	private static String formatPath(int[] path) {
//		StringBuilder sb = new StringBuilder("m");
//		for (int p : path) {
//			sb.append("/").append(p);
//		}
//		return sb.toString();
//	}
//}
