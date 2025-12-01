package org.trade.core.utils;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import io.jsonwebtoken.lang.Assert;
import org.springblade.common.utils.I18nUtil;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * 交易验证工具类
 */
public class TradeValidateUtils {

	/**
	 * 判断是否处于交易时间段
	 * @param tradeTimeConf
	 * @return
	 */
	public static Boolean tradingTimeValidate(JSONObject tradeTimeConf) {
		try {
			LocalDate today = LocalDate.now(); // 获取今天的日期
			DayOfWeek dayOfWeek = today.getDayOfWeek(); // 获取星期信息

			JSONObject dayTrading = tradeTimeConf.getJSONObject(dayOfWeek.name());
			JSONArray dayTradeingTime = null;
			Boolean isAlone = dayTrading.getBoolean("isAlone");
			if (isAlone)
				dayTradeingTime = dayTrading.getJSONArray("trade");
			else
				dayTradeingTime = dayTrading.getJSONArray("price");

			for(int i = 0; i < dayTradeingTime.size(); i ++) {
				JSONObject timeJson = dayTradeingTime.getJSONObject(i);
				// 当前时间在当天的分钟数
				LocalTime now  = LocalTime.now();
				int minutesToday = now.getHour() * 60 + now.getMinute();

				if (timeJson.getInteger("start") <= minutesToday && minutesToday <= timeJson.getInteger("end")) {
					return true;
				}
			}
		} catch (Exception e) {
			Assert.isTrue(false, I18nUtil.language("core.trade_time_conf_fail"));
			return false;
		}
		return false;
	}
}
