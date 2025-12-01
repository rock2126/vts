//package org.trade.payment.common;
//
//import org.web3j.crypto.Bip32ECKeyPair;
//import org.web3j.crypto.MnemonicUtils;
//import org.web3j.crypto.Bip44WalletUtils;
//import org.web3j.crypto.Credentials;
//
//import java.security.NoSuchAlgorithmException;
//import java.security.SecureRandom;
//
//public class HDWalletDemo {
//	public static void main(String[] args) throws Exception {
//		// 生成助记词
//		SecureRandom secureRandom = new SecureRandom();
//		byte[] entropy = new byte[16]; // 128位熵 → 12个单词
//		secureRandom.nextBytes(entropy);
//		String mnemonic = MnemonicUtils.generateMnemonic(entropy);
//
//// 生成种子（Seed）
//		String passphrase = "password"; // 可选密码
//		byte[] seed = MnemonicUtils.generateSeed(mnemonic, passphrase);
//		// BIP-44 路径模板：m/44'/60'/{account}'/0/{index}
//		int account = 0; // 账户索引
//		int index = 0;    // 地址索引
//
//		// 主密钥派生
//		Bip32ECKeyPair masterKeyPair = Bip32ECKeyPair.generateKeyPair(seed);
//
//		// 按路径逐层派生
//		int[] path = {
//			44 | Bip32ECKeyPair.HARDENED_BIT,  // purpose (BIP-44)
//			60 | Bip32ECKeyPair.HARDENED_BIT,  // coin_type (ETH=60)
//			account | Bip32ECKeyPair.HARDENED_BIT,
//			0,  // 0=外部地址，1=找零地址
//			index
//		};
//
//		Bip32ECKeyPair derivedKeyPair = Bip32ECKeyPair.deriveKeyPair(masterKeyPair, path);
//
//	}
//}
