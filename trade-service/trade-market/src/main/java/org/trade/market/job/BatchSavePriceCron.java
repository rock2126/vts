package org.trade.market.job;

import lombok.extern.slf4j.Slf4j;
import org.springblade.core.tool.utils.FileUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.trade.market.service.IKlineService;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 批量保存报价
 */
@Slf4j
@Component
public class BatchSavePriceCron {

	@Autowired
	private IKlineService klineService;

	// 保存报价
	public static ConcurrentHashMap<String, LinkedList<String>> savePriceMap = new ConcurrentHashMap<>();
	/** 每5秒分类保存 */
	public static void addPriceMap(String symbol, long timestamp, String priceStr) {
		if (priceStr != null) {
			long keyTime = timestamp - (timestamp % 5000);
			savePriceMap.compute(symbol + "-" + keyTime, (key, innerSet) -> {
				if (innerSet == null) { innerSet = new LinkedList<String>(); }
				innerSet.add(priceStr);
				return innerSet; // 返回更新后的内层Map
			});
		}
	}

	/**
	 * 批量保存报价
	 */
	@Scheduled(cron = "0,5,10,15,20,25,30,35,40,45,50,55 * * * * ?")	// 指定每5秒批量保存报价数据
	public void countMinKline(){
		// 批量保存数据
		long nowTimestamp = System.currentTimeMillis() + 1000; // 避免出现2025-05-14 18:29:49.999错误，加1秒
		long saveTime = nowTimestamp - (nowTimestamp % 5000) - 5000;
		Enumeration<String> keys = savePriceMap.keys();
		List<String> savePriceKey = new ArrayList<>();
		while (keys.hasMoreElements()) {
			String key = keys.nextElement();
			try {
				String[] keySplit = key.split("-");
				if (keySplit.length == 2) {
					String symbol = keySplit[0];
					long keyTime = Long.parseLong(keySplit[1]);

					// 保存完成并清理之前数据
					if (keyTime <= saveTime) {
						LinkedList<String> prices = savePriceMap.get(key);
						if (prices.size() > 0) {
							// 将数据写入文件
							long fileTime = keyTime - (keyTime % (60*60*1000));
							String filePath = "/price/" + symbol + "/price-" + symbol + "-" + fileTime + ".json";
							String priceStr = String.join(",", prices);
							boolean isCreate = createFileIfNotExists(filePath);
							if (!isCreate) priceStr = "," + String.join(",", prices);
							FileUtil.writeToFile(new File(filePath), priceStr, StandardCharsets.UTF_8, true);
							savePriceKey.add(symbol);
						}
						savePriceMap.remove(key);
					}
				}
			} catch (Exception e) {
				log.error("批量保存{}报价异常：", key, e);
			}
		}
		log.info("【{}】 {} 批量保存报价成功！", saveTime, String.join(", ", savePriceKey));
	}

	/**
	 * 检查创建目录和文件
	 * @param filePath
	 * @throws IOException
	 */
	public boolean createFileIfNotExists(String filePath) throws IOException {
		boolean isCreate = false;
		Path path = Paths.get(filePath);
		// 创建父目录（如果不存在）
		if (path.getParent() != null && !Files.exists(path.getParent())) {
			Files.createDirectories(path.getParent());
			isCreate = true;
		}
		// 创建文件（如果不存在）
		if (!Files.exists(path)) {
			Files.createFile(path);
			isCreate = true;
		}
		return isCreate;
	}

}
