package org.springblade.gateway.util;

import com.alibaba.fastjson.JSON;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springblade.core.tool.utils.DigestUtil;
import org.springframework.util.StringUtils;

import java.util.Map;
import java.util.TreeMap;

/**
 * @program: Social_insurance
 * @description: 签名工具类
 * @author: zhanpeng.chen
 * @date: 2020-11-26 11:57
 */
public class SignUtils {
	private final static Logger logger = LoggerFactory.getLogger(SignUtils.class);

	/**
	 * 签名生成验证/空值不参与排序，只有业务参数排序，头部参数手工排序
	 *
	 * @param params
	 * @param privateKey
	 * @return
	 */
	public static boolean checkSign(Map<String, String> params, String privateKey) {
		StringBuilder sbf = new StringBuilder();
		String postBody = params.get("postBody");
		StringBuilder headParam = new StringBuilder();
		headParam.append(postBody);
		headParam.append("&timestamp=" + params.get("timestamp") + "");
		headParam.append("&nonce=" + params.get("nonce") + "");
		headParam.append("&appkey=" + privateKey + "");
		String stringSign = headParam.toString();
		logger.info("服务器原始签名串={}", stringSign);
		String signValue = DigestUtil.md5Hex(stringSign);
		logger.info("服务器签出来的sign={}", signValue);
		String sign = params.get("sign");
		logger.info("前端发过来的sign={}", sign);
		long timestamp = Long.valueOf(params.get("timestamp"));
		long currentTimestamp = System.currentTimeMillis();
		long m = (currentTimestamp - timestamp) / (1000 * 60 * 60);
		long time = Math.abs(m);
		logger.info("客户端签名串={},服务器签名串={},当前时间戳={}", sign, signValue, timestamp);
		if (!signValue.equals(sign) || time > 13) {
			return false;
		}
		return true;
	}


}
