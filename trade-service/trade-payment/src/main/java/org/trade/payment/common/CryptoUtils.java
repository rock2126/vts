//package org.trade.payment.common;
//
//
//import org.bouncycastle.jce.provider.BouncyCastleProvider;
//import org.web3j.crypto.ECKeyPair;
//import org.web3j.crypto.Keys;
//import org.web3j.crypto.WalletUtils;
//
//import java.lang.reflect.Method;
//import java.security.Provider;
//import java.security.SecureRandom;
//import java.security.Security;
//
//public class CryptoUtils {
//
//	static {
//		try {
//			Security.addProvider(new BouncyCastleProvider());
//			System.out.println("✅ BouncyCastleProvider 已加载: " + BouncyCastleProvider.class.getProtectionDomain().getCodeSource().getLocation());
//		} catch (Exception e) {
//			System.err.println("❌ BouncyCastleProvider 加载失败: " + e.getMessage());
//		}
//	}
//	public static SecureRandom getSecureRandom() {
//		try {
//			Class<?> clazz = Class.forName("org.trade.payment.common.SecureRandomUtils");
//			Method method = clazz.getMethod("secureRandom");
//			method.setAccessible(true); // 突破访问权限限制（如有必要）
//			return (SecureRandom) method.invoke(null);
//		} catch (Exception e) {
//			throw new RuntimeException("SecureRandomUtils 不可用", e);
//		}
//	}
//
//	public static void main(String[] args) throws  Exception{
//		// 1. 显示当前类加载器
//
//		ClassLoader loader = Thread.currentThread().getContextClassLoader();
//
//		System.out.println("ClassLoader: " + loader.getClass().getName());
//
//// 2. 使用系统类加载器强制加载
//
//		Class<?> clazz = Class.forName("org.trade.payment.common.SecureRandomUtils", true, loader);
//
//		System.out.println("SecureRandomUtils 加载成功: " + clazz.getProtectionDomain().getCodeSource().getLocation());
//
//// 3. 直接调用方法
//
//		Method method = clazz.getMethod("secureRandom");
//
//		method.setAccessible(true);
//
//		SecureRandom random = (SecureRandom) method.invoke(null);
//
//		System.out.println("随机数测试: " + random.nextInt());
//
//// 4. 生成地址验证
//
//		ECKeyPair keyPair = Keys.createEcKeyPair(random);
//
//		String address = "0x" + Keys.getAddress(keyPair);
//
//		System.out.println("地址有效性: " + WalletUtils.isValidAddress(address));
//
//	}
//
//
//}
