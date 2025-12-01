package org.trade.payment.util;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.RandomUtil;
import org.trade.payment.enums.NumberType;

import java.util.Date;
import java.util.Random;


public class NumbersUtils {

	static IdWorker idWorker = new IdWorker(1, 1, 1);

	/**
	 * 生成订单号
	 *
	 * @param numberType 单号类型
	 * @return
	 */
	public static String createrNo(NumberType numberType) {
		Date date = DateUtil.date(System.currentTimeMillis());
		Integer random = (int) ((Math.random() * 9 + 1) * 10000);
		String currentTimeStr = DateUtil.format(date, "yyyyMMddHHmmss");

		StringBuilder sb = new StringBuilder();
		sb.append(numberType.getCode()).append(currentTimeStr).append(random);
		return sb.toString();
	}

	/**
	 * 生成订单号
	 *
	 * @param numberType 单号类型
	 * @return
	 */
	public static String createUUIDNo(NumberType numberType) {
		Integer random = (int) ((Math.random() * 9 + 1) * 10000);
		StringBuilder sb = new StringBuilder();
		String uuid = String.valueOf(idWorker.nextId());
		sb.append(numberType.getCode()).append(uuid).append(random);
		return sb.toString();
	}

	public static String createSerialNo() {
		return String.valueOf(idWorker.nextId());
	}

	private static String genCodes(int length) {
		String val = "";
		Random random = new Random();
		for (int i = 0; i < length; i++) {
			String charOrNum = random.nextInt(2) % 2 == 0 ? "char" : "num"; // 输出字母还是数字
			if ("char".equalsIgnoreCase(charOrNum)) {  // 字符串
				int choice = random.nextInt(2) % 2 == 0 ? 65 : 97; //取得大写字母还是小写字母
				val += (char) (choice + random.nextInt(26));
			} else if ("num".equalsIgnoreCase(charOrNum)) {
				val += String.valueOf(random.nextInt(10));
			}
		}
		val = val.toLowerCase();
		return val;
	}


	public static String createInvite() {
		return genCodes(6);
	}

	/**
	 * 生成UID
	 *
	 * @return
	 */
	public static String createUid() {
		String s = RandomUtil.randomNumbers(6);
		return s;
	}


}
