//package org.trade.payment.common;
//
//import org.web3j.crypto.Credentials;
//import org.web3j.crypto.ECKeyPair;
//import org.web3j.crypto.Keys;
//import org.web3j.crypto.MnemonicUtils;
//import org.web3j.protocol.Web3j;
//import org.web3j.protocol.core.DefaultBlockParameterName;
//import org.web3j.protocol.http.HttpService;
//import org.web3j.utils.Convert;
//
//import java.io.IOException;
//import java.math.BigDecimal;
//import java.math.BigInteger;
//import java.security.SecureRandom;
//
//public class PaymentChainService {
//
//	private static String ethUrl = "https://mainnet.infura.io/v3/26a15cfbb8274d49a0d8f9c905dd3d10";
//
//	/**
//	 * 查地址余额
//	 * @param address
//	 * @return
//	 */
//	public static BigDecimal getEthBalance(String address) {
//		BigInteger bi = BigInteger.ZERO;
//		try {
//			Web3j web3j = getWeb3j();
//			bi = web3j.ethGetBalance(address, DefaultBlockParameterName.LATEST).send().getBalance();
//		} catch (IOException e) {
//		}
//		return Convert.fromWei(bi.toString(), Convert.Unit.ETHER);
//	}
//
//	private static Web3j getWeb3j() {
//		Web3j web3j = Web3j.build(new HttpService(ethUrl));
//		return web3j;
//	}
//
//	// 安全警告：生产环境需要安全存储密钥
//	private static final String TEMP_PASSWORD = "your_strong_password_here"; // 仅用于示例，实际应使用强密码
//
//	/**
//	 * 生成新的ETH钱包地址（包含私钥）
//	 * @return WalletInfo 包含地址和私钥的对象
//	 */
//	public static WalletInfo generateNewWallet() {
//		try {
//			// 使用加密安全的随机数生成器
//			SecureRandom secureRandom = CryptoUtils.getSecureRandom();
//			// 生成BIP-39兼容的助记词钱包
//			ECKeyPair ecKeyPair = Keys.createEcKeyPair(secureRandom);
//			Credentials credentials = Credentials.create(ecKeyPair);
//
//			// 生成地址
//			String address = credentials.getAddress();
//
//			// 生成助记词（可选，需要BIP-39依赖）
//			String mnemonic = null;
//			return new WalletInfo(
//				address,
//				ecKeyPair.getPrivateKey().toString(16), // 16进制格式私钥
//				mnemonic // 如需助记词可在此返回
//			);
//
//		} catch (Exception e) {
//			throw new RuntimeException("生成钱包失败", e);
//		}
//	}
//
//	public static void main(String[] args) {
//		generateNewWallet();
//		System.out.println("余额"+getEthBalance("0xde0B295669a9FD93d5F28D9Ec85E40f4cb697BAe"));
//	}
//
//	/**
//	 * 钱包信息封装类
//	 */
//	public static class WalletInfo {
//		private final String address;
//		private final String privateKey;
//		private final String mnemonic;
//
//		public WalletInfo(String address, String privateKey, String mnemonic) {
//			this.address = address;
//			this.privateKey = privateKey;
//			this.mnemonic = mnemonic;
//		}
//
//		// Getters...
//		public String getAddress() { return address; }
//		public String getPrivateKey() { return privateKey; }
//		public String getMnemonic() { return mnemonic; }
//	}
//
//}
