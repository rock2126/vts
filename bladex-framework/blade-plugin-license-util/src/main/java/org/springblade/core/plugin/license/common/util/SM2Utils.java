package org.springblade.core.plugin.license.common.util;

import lombok.extern.slf4j.Slf4j;
import org.bouncycastle.asn1.gm.GMNamedCurves;
import org.bouncycastle.asn1.gm.GMObjectIdentifiers;
import org.bouncycastle.asn1.x9.X9ECParameters;
import org.bouncycastle.crypto.AsymmetricCipherKeyPair;
import org.bouncycastle.crypto.InvalidCipherTextException;
import org.bouncycastle.crypto.engines.SM2Engine;
import org.bouncycastle.crypto.generators.ECKeyPairGenerator;
import org.bouncycastle.crypto.params.*;
import org.bouncycastle.jcajce.provider.asymmetric.ec.BCECPrivateKey;
import org.bouncycastle.jcajce.provider.asymmetric.ec.BCECPublicKey;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.bouncycastle.jce.spec.ECParameterSpec;
import org.bouncycastle.jce.spec.ECPrivateKeySpec;
import org.bouncycastle.jce.spec.ECPublicKeySpec;
import org.bouncycastle.math.ec.ECPoint;
import org.bouncycastle.util.encoders.Hex;
import org.springblade.core.tool.utils.Base64Util;
import org.springblade.core.tool.utils.HexUtil;

import java.math.BigInteger;
import java.security.*;
import java.util.HashMap;
import java.util.Map;

import static org.springblade.core.plugin.license.common.constant.UtilConstant.PRIVATE_KEY;
import static org.springblade.core.plugin.license.common.constant.UtilConstant.PUBLIC_KEY;


@Slf4j
public class SM2Utils {
	static {
		if (Security.getProvider("BC") == null) {
			Security.addProvider(new BouncyCastleProvider());
		}
	}

	private static final int PRIVATE_KEY_RADIX = 32;

	private static final String ENCODING = "UTF-8";
	private static SM2Engine.Mode sm2Mode = SM2Engine.Mode.C1C3C2;
	//获取一条SM2曲线参数
	private static X9ECParameters x9ECParameters = GMNamedCurves.getByName("sm2p256v1");
	//构造domain参数
	private static ECDomainParameters ecDomainParameters =
			new ECDomainParameters(x9ECParameters.getCurve(), x9ECParameters.getG(), x9ECParameters.getN());
	private static ECParameterSpec ecParameterSpec =
			new ECParameterSpec(x9ECParameters.getCurve(), x9ECParameters.getG(), x9ECParameters.getN());

	/**
	 * sm2解密
	 *
	 * @param privateKey 私钥
	 * @param cipherData 解密数据
	 * @return
	 */
	public static String decrypt(String privateKey, String cipherData) {
		BCECPrivateKey bcecPrivateKey = loadPrivateKeyByStr(new BigInteger(privateKey, PRIVATE_KEY_RADIX));
		return HexUtil.decodeToString(HexUtil.encodeToString(_sm2Decrypt(sm2Mode, bcecPrivateKey, HexUtil.decode(cipherData))));
	}

	/**
	 * sm2解密
	 *
	 * @param cipherData 解密数据
	 * @param privateKey 私钥
	 * @return
	 */
	public static byte[] _sm2Decrypt(SM2Engine.Mode mode, PrivateKey privateKey, byte[] cipherData) {
		BCECPrivateKey localECPrivateKey = (BCECPrivateKey) privateKey;
		ECPrivateKeyParameters ecPrivateKeyParameters = new ECPrivateKeyParameters(localECPrivateKey.getD(), ecDomainParameters);
		SM2Engine sm2Engine = new SM2Engine(mode);
		sm2Engine.init(false, ecPrivateKeyParameters);
		try {
			return sm2Engine.processBlock(cipherData, 0, cipherData.length);
		} catch (InvalidCipherTextException e) {
			throw new RuntimeException("sm2解密失败", e);
		}
	}

	/**
	 * sm2加密
	 *
	 * @param publicKey     公钥
	 * @param plainTextData 解密数据
	 * @return
	 */
	public static String encrypt(String publicKey, String plainTextData) throws Exception {
		BCECPublicKey bcecPublicKey = loadPublicKeyByStr(HexUtil.decode(publicKey));
		return HexUtil.encodeToString(_sm2Encrypt(sm2Mode, bcecPublicKey, plainTextData.getBytes(ENCODING)));
	}

	/**
	 * sm2加密
	 *
	 * @param data 加密数据
	 * @param key  公钥
	 * @return
	 */
	public static byte[] _sm2Encrypt(SM2Engine.Mode mode, PublicKey key, byte[] data) {
		BCECPublicKey localECPublicKey = (BCECPublicKey) key;
		ECPublicKeyParameters ecPublicKeyParameters = new ECPublicKeyParameters(localECPublicKey.getQ(), ecDomainParameters);
		SM2Engine sm2Engine = new SM2Engine(mode);
		sm2Engine.init(true, new ParametersWithRandom(ecPublicKeyParameters, new SecureRandom()));
		try {
			return sm2Engine.processBlock(data, 0, data.length);
		} catch (InvalidCipherTextException e) {
			throw new RuntimeException(e);
		}
	}

	/**
	 * 私钥签名
	 */
	public static String sign(PrivateKey privateKey, String data) throws Exception {
		Signature signature = Signature.getInstance(GMObjectIdentifiers.sm2sign_with_sm3.toString(), BouncyCastleProvider.PROVIDER_NAME);
		signature.initSign(privateKey);
		signature.update(data.getBytes());
		return new String(Base64Util.encode(signature.sign()));
	}

	/**
	 * 公钥验签
	 */
	public static boolean verify(PublicKey publicKey, String srcData, String sign) throws Exception {
		Signature signature = Signature.getInstance(GMObjectIdentifiers.sm2sign_with_sm3.toString(), BouncyCastleProvider.PROVIDER_NAME);
		signature.initVerify(publicKey);
		signature.update(srcData.getBytes());
		return signature.verify(Base64Util.decode(sign.getBytes()));
	}

	/**
	 * 获取私钥对象
	 *
	 * @param privateKey
	 * @return
	 */
	public static BCECPrivateKey loadPrivateKeyByStr(String privateKey) {
		return loadPrivateKeyByStr(new BigInteger(privateKey, PRIVATE_KEY_RADIX));
	}

	/**
	 * 获取私钥对象
	 *
	 * @param bigInteger
	 * @return
	 */
	public static BCECPrivateKey loadPrivateKeyByStr(BigInteger bigInteger) {
		ECPrivateKeySpec ecPrivateKeySpec = new ECPrivateKeySpec(bigInteger, ecParameterSpec);
		return new BCECPrivateKey("EC", ecPrivateKeySpec, BouncyCastleProvider.CONFIGURATION);
	}

	/**
	 * 获取公钥对象
	 *
	 * @param publicKey
	 * @return
	 */
	public static BCECPublicKey loadPublicKeyByStr(String publicKey) {
		return loadPublicKeyByStr(HexUtil.decode(publicKey));
	}

	/**
	 * 获取公钥对象
	 *
	 * @param encodedBytes
	 * @return
	 */
	public static BCECPublicKey loadPublicKeyByStr(byte[] encodedBytes) {
		ECPublicKeySpec ecPublicKeySpec =
				new ECPublicKeySpec(x9ECParameters.getCurve().decodePoint(encodedBytes), ecParameterSpec);
		return new BCECPublicKey("EC", ecPublicKeySpec, BouncyCastleProvider.CONFIGURATION);
	}


	//sm2生成公私钥
	public static Map<String, String> genKeyPair0() {
		// 获取一个椭圆曲线类型的密钥对生成器
		ECKeyPairGenerator keyPairGenerator = new ECKeyPairGenerator();

		//2.初始化生成器,带上随机数
		try {
			keyPairGenerator.init(new ECKeyGenerationParameters(ecDomainParameters, SecureRandom.getInstance("SHA1PRNG")));
		} catch (NoSuchAlgorithmException e) {
			e.printStackTrace();
			return null;
		}

		//3.生成密钥对
		AsymmetricCipherKeyPair asymmetricCipherKeyPair = keyPairGenerator.generateKeyPair();
		//提取公钥点
		ECPoint ecPoint = ((ECPublicKeyParameters) asymmetricCipherKeyPair.getPublic()).getQ();
		//公钥前面的02或者03表示是压缩公钥,04表示未压缩公钥,04的时候,可以去掉前面的04 true=压缩
		String publicKey = Hex.toHexString(ecPoint.getEncoded(false));

		BigInteger privateBigInteger = ((ECPrivateKeyParameters) asymmetricCipherKeyPair.getPrivate()).getD();
		String privateKey = privateBigInteger.toString(PRIVATE_KEY_RADIX);

		Map<String, String> keyInfo = new HashMap<>();
		keyInfo.put(PUBLIC_KEY, publicKey);
		keyInfo.put(PRIVATE_KEY, privateKey);
		return keyInfo;
	}

}
