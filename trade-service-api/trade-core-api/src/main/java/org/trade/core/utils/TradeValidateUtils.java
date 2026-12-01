package org.trade.core.utils;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import io.jsonwebtoken.lang.Assert;
import org.springblade.common.utils.I18nUtil;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;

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
        return sessionOpen(tradeTimeConf, false, Instant.now());
    }

    public static boolean sessionOpen(JSONObject conf, boolean quote, Instant instant) {
        try {
            JSONObject monday = conf.getJSONObject("MONDAY");
            String zone = monday == null ? null : monday.getString("timeZone");
            ZonedDateTime now = instant.atZone(zone == null ? ZoneId.systemDefault() : ZoneId.of(zone));
            JSONObject day = conf.getJSONObject(now.getDayOfWeek().name());
            JSONArray intervals = day.getJSONArray(quote || !day.getBooleanValue("isAlone") ? "price" : "trade");
            int minute = now.getHour() * 60 + now.getMinute();
            for (int i = 0; i < intervals.size(); i++) {
                JSONObject interval = intervals.getJSONObject(i);
                int end = interval.getIntValue("end");
                if (minute >= interval.getIntValue("start") && (zone == null ? minute <= end : minute < end)) return true;
            }
		} catch (Exception e) {
			Assert.isTrue(false, I18nUtil.language("core.trade_time_conf_fail"));
			return false;
		}
		return false;
	}
}
