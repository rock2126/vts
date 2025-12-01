//package org.trade.payment.common;
//
//import org.web3j.crypto.*;
//import org.web3j.utils.Numeric;
//
//import java.security.SecureRandom;
//
//public class EthereumWalletGenerator {
//
//	public static void main(String[] args) throws Exception {
//		// 1. 生成助记词（BIP-39）
//		String mnemonic = generateMnemonic();
//		System.out.println("助记词: " + mnemonic);
//
//		// 2. 生成种子（BIP-39）
//		String passphrase = ""; // 可选密码（增强安全性）
//		byte[] seed = MnemonicUtils.generateSeed(mnemonic, passphrase);
//
//		// 3. 生成主密钥（BIP-32）
//		Bip32ECKeyPair masterKeyPair = Bip32ECKeyPair.generateKeyPair(seed);
//
//		// 4. 按 BIP-44 路径派生地址
//		for (int i = 0; i < 100; i++) {
//			// BIP-44 路径：m/44'/60'/0'/0/{index}
//			int[] path = getBip44Path(i);
//			Bip32ECKeyPair derivedKeyPair = Bip32ECKeyPair.deriveKeyPair(masterKeyPair, path);
//			Credentials credentials = Credentials.create(derivedKeyPair);
//
//			// 输出结果
//			System.out.println("路径: " + formatBip44Path(path));
//			System.out.println("地址:" + credentials.getAddress());
//			System.out.println("私钥:" + Numeric.toHexString(derivedKeyPair.getPrivateKeyBytes33()));
//			System.out.println("------------------");
//		}
//	}
//
//	// 生成 12 个单词的助记词（128位熵）
//	private static String generateMnemonic() {
//		SecureRandom secureRandom = new SecureRandom();
//		byte[] entropy = new byte[16]; // 128位 = 16字节
//		secureRandom.nextBytes(entropy);
//		return MnemonicUtils.generateMnemonic(entropy);
//	}
//
//	// 构建 BIP-44 路径数组
//	private static int[] getBip44Path(int addressIndex) {
//		return new int[] {
//			44 | Bip32ECKeyPair.HARDENED_BIT,  // BIP-44 标准
//			60 | Bip32ECKeyPair.HARDENED_BIT,  // 以太坊 Coin Type
//			0 | Bip32ECKeyPair.HARDENED_BIT,   // 账户索引
//			0,                                 // 外部收款地址
//			addressIndex                       // 地址索引
//		};
//	}
//
//	// 格式化 BIP-44 路径为字符串
//	private static String formatBip44Path(int[] path) {
//		StringBuilder sb = new StringBuilder("m");
//		for (int p : path) {
//			if ((p & Bip32ECKeyPair.HARDENED_BIT) != 0) {
//				sb.append("/").append(p & ~Bip32ECKeyPair.HARDENED_BIT).append("'");
//			} else {
//				sb.append("/").append(p);
//			}
//		}
//		return sb.toString();
//	}
//}
