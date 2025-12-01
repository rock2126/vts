package com.trade.core;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.nacos.client.naming.utils.CollectionUtils;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.springblade.core.tool.utils.AesUtil;
import org.springblade.core.tool.utils.Charsets;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class TestMain {

	public static void main(String[] args) {
		long timestamp = 1748707200000L; // 示例时间戳

		// 方法1.1：周一作为一周的第一天（中国标准）
		long mondayTimestamp = getFirstDayOfWeekTimestamp(timestamp, DayOfWeek.MONDAY);
		System.out.println("周一作为第一天: " + mondayTimestamp);


//		System.out.println(AesUtil.genAesKey());

//		Long parentId = 0L;
//		System.out.println(parentId.equals(0L));
//		System.out.println(parentId == 0L);

//		String aa = "12_34";
//		String bb = "12-34";
//		String cc = "12,34";
//		String dd = "12;34";
//		String ee = "1234";
//		System.out.println(aa.matches(".*[-_,;].*"));
//		System.out.println(bb.matches(".*[-_,;].*"));
//		System.out.println(cc.matches(".*[-_,;].*"));
//		System.out.println(dd.matches(".*[-_,;].*"));
//		System.out.println(ee.matches(".*[-_,;].*"));

//		List<String> list = new ArrayList<>();
//		list.add("1");
//		list.add("2");
//		list.add("3");
//		list.add("4");
//		list.add("5");
//
//		System.out.println(list);
//		Iterator<String> iterator = list.iterator();
//		while (iterator.hasNext()) {
//			String x = iterator.next();
//			if (x.equals("2") || x.equals("4")) {
//				iterator.remove();
//			}
//		}
//		System.out.println(list);

//		LocalTime now  = LocalTime.now();
//		int minutesToday = now.getHour() * 60 + now.getMinute();
//		System.out.println("当前时间在当天的分钟数为: " + minutesToday);

//		System.out.println(new BigDecimal("0.1").pow(5));

//		String topic = "/000000/symbol/binance/BTCUSDT";
//		String[] split = topic.split("/");
//		System.out.println(split.length);
//		for (String str : split) {
//			System.out.println(str);
//		}

//		String testStr = (String) null;
//		System.out.println(testStr == null);
//		System.out.println(testStr);

//		Long priceTime = 1721185946349L;
//		long nowTime = System.currentTimeMillis();
//		System.out.println(System.currentTimeMillis());
//		System.out.println(priceTime);
//		System.out.println(nowTime - priceTime);

//		String str = "senior,source,symbol,accounts-group,clients-group,client-manage,orders,managers,message,system";
//		String[] split = str.split(",");
//		System.out.println(Arrays.asList(split).contains("source"));
//		String str1 = "sources";
//		String[] split1 = str1.split(",");
//		System.out.println(Arrays.asList(split1).contains("source"));

//		String redisHashKey = "BTC:1806225084150001665:1829377450757369857";
//		String redisKey = redisHashKey.substring(0, redisHashKey.lastIndexOf(":"));
//		String hashKey = redisHashKey.substring(redisHashKey.lastIndexOf(":") + 1);
//		System.out.println(redisKey);
//		System.out.println(hashKey);

//		Set<Integer> setA = new HashSet<>();
//		setA.add(1);
//		setA.add(2);
//		setA.add(3);
//
//		Set<Integer> setB = new HashSet<>();
//		setB.add(2);
//		setB.add(3);
//		setB.add(4);
//
//		Set<Integer> difference1 = new HashSet<>(setA);
//		difference1.removeAll(setB);
//		Set<Integer> difference2 = new HashSet<>(setB);
//		difference2.removeAll(setA);
//
//		System.out.println("Set A: " + setA);
//		System.out.println("Set B: " + setB);
//		System.out.println("Difference (A - B): " + difference1);
//		System.out.println("Difference (B - A): " + difference2);

//		LocalDateTime now = LocalDateTime.now();
//		System.out.println((now.getHour() * 60) + now.getMinute() + 3);

//		JSONArray jsonArray = JSONArray.parseArray("[{\"code\":\"" + 123 + "\"}]");
//		System.out.println(jsonArray.toJSONString());

//		try {
//			OkHttpClient client = new OkHttpClient().newBuilder().build();
//			String clientId = "20240925009";
//			String secret = "F346102013EA81AEBED398351969C967ADA33779842535DA17753A94F2B81AD8";
//			String code = "a7d73837ead5f3c86e37db4d3a18ec1ed1f10d7e9d625975f2728cf4680946c9";
//			Request request = new Request.Builder().url("https://marketing-api.vivo.com.cn/openapi/v1/oauth2/token?client_id="+clientId+"&client_secret="+secret+"&grant_type=code&code="+code+"&state=123")
//				.method("GET", null)
//				.build();
//			Response response = client.newCall(request).execute();
//			System.out.println(response.body().string());
//		} catch (IOException e) {
//			e.printStackTrace();
//		}

//		ConcurrentHashMap<String, Map<Object, Object>> accountProfitMap = new ConcurrentHashMap<>();
//		Map<Object, Object> accountOrderProfitMap = new HashMap<>();
//		accountOrderProfitMap.put("2", "3");
//		accountProfitMap.put("1", accountOrderProfitMap);
//
//		System.out.println(accountProfitMap);
//		accountProfitMap.get("1").put("2", "6");
//		System.out.println(accountProfitMap);

//		ConcurrentHashMap<String, ConcurrentHashMap<Object, Object>> bagOrderMap = new ConcurrentHashMap<>();
//		bagOrderMap.compute("123", (key, innerMap) -> {
//			System.out.println("innerMap: " + innerMap);
//			if (innerMap == null) innerMap = new ConcurrentHashMap<>();
//			innerMap.put("456", "789");
//			return innerMap; // 返回更新后的内层Map
//		});
//		System.out.println("bagOrderMap" + bagOrderMap);
//		bagOrderMap.compute("123", (key, innerMap) -> {
//			System.out.println("innerMap: " + innerMap);
//			if (innerMap == null) innerMap = new ConcurrentHashMap<>();
//			innerMap.put("1", "789");
//			return innerMap; // 返回更新后的内层Map
//		});
//		System.out.println("bagOrderMap" + bagOrderMap);

//		ConcurrentHashMap<String, String> testMap = new ConcurrentHashMap<>();
//		System.out.println(testMap.isEmpty() + " | " + testMap.size());
//		testMap.put("1", "1");
//		System.out.println(testMap.isEmpty() + " | " + testMap.size());

//		System.out.println(new BigDecimal("0.00000000"));

//		try {
//			String header = "Basic V3BUcmFkZXItY2xpZW50OndwX3RyYWRlcl9jbGllbnRfc2VjcmV0";
//			byte[] base64Token = header.substring(6).getBytes(Charsets.UTF_8_NAME);
//			byte[] decoded = Base64.getDecoder().decode(base64Token);
//			String token = new String(decoded, Charsets.UTF_8_NAME);
//
//
//			System.out.println(token.split(":")[0]);
//		} catch (UnsupportedEncodingException e) {
//			throw new RuntimeException(e);
//		}

//		String bids = "[{\"amount\":0.1,\"price\":0.0},{\"amount\":0.1,\"price\":41000.0},{\"amount\":70.0,\"price\":40500.0},{\"amount\":20.0,\"price\":39000.0},{\"amount\":25.0,\"price\":40000.0}]";
//		JSONArray bidsJson = JSONArray.parseArray(bids);
//		JSONObject[] jsonBidsNew = new JSONObject[5];
//		for (int i = 0; i < bidsJson.size(); i++) {
//			jsonBidsNew[i] = bidsJson.getJSONObject(i);
//		}
//		Arrays.sort(jsonBidsNew, Comparator
//			.comparing(obj -> {
//				BigDecimal price = new BigDecimal(obj.getString("price"));
//				if (price.compareTo(BigDecimal.ZERO) == 0) return null;
//				else return price;
//			}, Comparator.reverseOrder()));

//		List<JSONObject> collect = Arrays.stream(jsonBidsNew)
//			.filter(obj -> ((JSONObject) obj).getBigDecimal("price").compareTo(BigDecimal.ZERO) != 0) // 过滤掉年龄为0的项
//			.sorted(Comparator.comparing(obj -> new BigDecimal(obj.getString("price")), Comparator.reverseOrder())) // 按年龄升序排序
//			.collect(Collectors.toList());// 收集结果为列表，然后转换为JSONArray
//
//		System.out.println(JSON.toJSONString(collect));

//		long timestamp = LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES).toEpochSecond(ZoneOffset.of("+08:00"));
//		System.out.println(timestamp);

//		Map<String, String> map = new HashMap<>();
//		map.put("apple", "a fruit");
//		map.put("banana", "another fruit");
//		map.put("cherry", "a fruit too");
//
//		String searchKey = "app"; // 模糊匹配的键
//		System.out.println(map.containsKey(searchKey));

//		String topicBodys = "{ \"symbol\": \"BTC\", \"accountGroupId\": \"1\", \"asks\": \"[{\\\"amount\\\":3.40948000,\\\"price\\\":94399.49500000},{\\\"amount\\\":0.00052000,\\\"price\\\":94400.27500000},{\\\"amount\\\":2.06585000,\\\"price\\\":94400.89500000},{\\\"amount\\\":0.00499000,\\\"price\\\":94400.90500000},{\\\"amount\\\":0.19438000,\\\"price\\\":94401.00500000},{\\\"amount\\\":0.04240000,\\\"price\\\":94401.21500000},{\\\"amount\\\":0.04240000,\\\"price\\\":94401.91500000},{\\\"amount\\\":0.07800000,\\\"price\\\":94402.11500000},{\\\"amount\\\":0.84533000,\\\"price\\\":94402.12500000},{\\\"amount\\\":0.15867000,\\\"price\\\":94402.13500000},{\\\"amount\\\":0.07399000,\\\"price\\\":94402.40500000},{\\\"amount\\\":0.11009000,\\\"price\\\":94402.41500000},{\\\"amount\\\":0.00774000,\\\"price\\\":94402.71500000},{\\\"amount\\\":0.00006000,\\\"price\\\":94402.86500000},{\\\"amount\\\":0.04126000,\\\"price\\\":94404.39500000},{\\\"amount\\\":0.02648000,\\\"price\\\":94404.45500000},{\\\"amount\\\":0.04240000,\\\"price\\\":94404.71500000},{\\\"amount\\\":0.05296000,\\\"price\\\":94406.05500000},{\\\"amount\\\":0.05296000,\\\"price\\\":94406.63500000},{\\\"amount\\\":0.00011000,\\\"price\\\":94407.43500000}]\", \"bids\": \"[{\\\"amount\\\":0.21542000,\\\"price\\\":94396.77000000},{\\\"amount\\\":0.00180000,\\\"price\\\":94396.63000000},{\\\"amount\\\":0.00006000,\\\"price\\\":94396.30000000},{\\\"amount\\\":0.08861000,\\\"price\\\":94396.29000000},{\\\"amount\\\":0.00011000,\\\"price\\\":94396.26000000},{\\\"amount\\\":0.00720000,\\\"price\\\":94396.00000000},{\\\"amount\\\":0.00008000,\\\"price\\\":94395.00000000},{\\\"amount\\\":0.00012000,\\\"price\\\":94394.16000000},{\\\"amount\\\":0.00008000,\\\"price\\\":94393.93000000},{\\\"amount\\\":0.00029000,\\\"price\\\":94393.58000000},{\\\"amount\\\":0.00300000,\\\"price\\\":94393.27000000},{\\\"amount\\\":0.00008000,\\\"price\\\":94393.12000000},{\\\"amount\\\":0.04240000,\\\"price\\\":94392.80000000},{\\\"amount\\\":0.00012000,\\\"price\\\":94392.28000000},{\\\"amount\\\":0.00729000,\\\"price\\\":94392.00000000},{\\\"amount\\\":0.00017000,\\\"price\\\":94390.78000000},{\\\"amount\\\":0.00012000,\\\"price\\\":94390.24000000},{\\\"amount\\\":0.00006000,\\\"price\\\":94389.76000000},{\\\"amount\\\":0.00012000,\\\"price\\\":94389.24000000},{\\\"amount\\\":0.00015000,\\\"price\\\":94389.09000000}]\", \"dataSource\": \"binance-BTCUSDT\", \"ts\": 1735634057242 }";
//		String topicBody = zipTopicBody(JSON.parseObject(topicBodys));
//		System.out.println(topicBody);
	}


	/**
	 * 压缩深度传输数据
	 * 数据格式：asks(price*amount|price*amount|...),bids(price*amount|price*amount|...),dataSource,symbol,accountGroupId,ts
	 * @param topicJson
	 * @return
	 */
//	public static String zipTopicBody(JSONObject topicJson) {
//		StringBuilder topicBodyStr = new StringBuilder();
//		// asks
//		System.out.println(JSON.isValidArray("asks"));
//		if(topicJson.containsKey("asks")) {
//			JSONArray asks = topicJson.getJSONArray("asks");
//			StringBuilder asksStr = new StringBuilder();
//			for (int i = 0; i < asks.size(); i++) {
//				JSONObject prices = asks.getJSONObject(i);
//				asksStr.append(prices.getBigDecimal("price").stripTrailingZeros()).append("*").append(prices.getBigDecimal("amount").stripTrailingZeros());
//				if (i < asks.size()-1) asksStr.append("|");
//			}
//			topicBodyStr.append(asksStr.toString());
//		} else topicBodyStr.append("0");
//		topicBodyStr.append(",");
//		// bids
//		if(topicJson.containsKey("bids")) {
//			JSONArray bids = topicJson.getJSONArray("bids");
//			StringBuilder bidsStr = new StringBuilder();
//			for (int i = 0; i < bids.size(); i++) {
//				JSONObject prices = bids.getJSONObject(i);
//				bidsStr.append(prices.getBigDecimal("price").stripTrailingZeros()).append("*").append(prices.getBigDecimal("amount").stripTrailingZeros());
//				if (i < bids.size()-1) bidsStr.append("|");
//			}
//			topicBodyStr.append(bidsStr.toString());
//		} else topicBodyStr.append("0");
//		topicBodyStr.append(",");
//		// 数据源
//		if (topicJson.containsKey("dataSource")) topicBodyStr.append(topicJson.getString("dataSource")); else topicBodyStr.append("0");
//		topicBodyStr.append(",");
//		// 交易品种
//		if (topicJson.containsKey("symbol")) topicBodyStr.append(topicJson.getString("symbol")); else topicBodyStr.append("0");
//		topicBodyStr.append(",");
//		// 交易账户组ID
//		if (topicJson.containsKey("accountGroupId")) topicBodyStr.append(topicJson.getString("accountGroupId")); else topicBodyStr.append("0");
//		topicBodyStr.append(",");
//		// TS
//		if (topicJson.containsKey("ts")) topicBodyStr.append(topicJson.getString("ts")); else topicBodyStr.append("0");
//
//		return topicBodyStr.toString();
//	}

	/**
	 * 获取时间戳所在周的第一天的时间戳
	 * @param timestamp 输入时间戳（毫秒）
	 * @param firstDay 一周的第一天（DayOfWeek.MONDAY或DayOfWeek.SUNDAY等）
	 * @return 当天00:00:00的时间戳
	 */
	public static long getFirstDayOfWeekTimestamp(long timestamp, DayOfWeek firstDay) {
		return Instant.ofEpochMilli(timestamp)
			.atZone(ZoneId.systemDefault())
			.toLocalDate()
			.with(TemporalAdjusters.previousOrSame(firstDay))
			.atStartOfDay(ZoneId.systemDefault())
			.toInstant()
			.toEpochMilli();
	}

}

