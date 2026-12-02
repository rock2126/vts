package org.trade.market.mt5.mt5;

import com.alibaba.fastjson.JSON;
import org.springblade.common.dto.DepthDataDTO;
import org.springblade.common.dto.SymbolDepthDTO;
import org.trade.market.conf.StaticCacheInfo;
import org.trade.market.mt5.conf.Mt5ConnectStart;
import org.trade.market.mt5.cron.Mt5ReconnectCron;

import java.io.IOException;
import java.lang.reflect.Array;
import java.math.BigDecimal;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

public class Mt5Test {
    public static void main(String[] args) throws Exception{
//        Logger.OnMsg.addListener(new Examples.OnMsg());

//        MT5API api = new MT5API(62333850, "tecimil4", "78.140.180.198", 443);
//        api.Connect();
//        for(SymbolInfo symbolInfo : api.Symbols.Infos){
//            System.out.println(symbolInfo.Name+"------------>"+ JSON.toJSONString(symbolInfo));
//        }

//		MT5API api = new MT5API(62333850, "tecimil4", "78.140.180.198", 443);
//		api.Connect();
//		ArrayList<Map.Entry<AccessInfo, AddressRec[]>> entries = api.ClusterMembers();
//		for (Map.Entry<AccessInfo, AddressRec[]> entrie : entries) {
//			System.out.println(entrie.getKey().ServerName);
//			AddressRec[] value = entrie.getValue();
//			for (int i = 0; i < value.length; i++) {
//				System.out.println("\t" + value[i].Address);
//			}
//		}

        // 获取行情数据：EURUSD
//        MT5API api = new MT5API(62333850, "tecimil4", "78.140.180.198", 443);
//        api.Connect();
//        api.OnQuoteHistory.addListener((mt5API, args1) -> {
//            System.out.println(args1.Bars.size());
//            List<Bar> h4bars = MT5API.ConvertToTimeframe(args1.Bars,240);
//            System.out.println(h4bars.size());
//        });

//        MT5API api = new MT5API(62333850, "tecimil4", "78.140.180.198", 443);
//        api.Connect();
//        SymbolInfo info = api.Symbols.GetInfo("EURUSD");
//        SymGroup group = api.Symbols.GetGroup("EURUSD");
//        System.out.println("Connected");
//        api.OnQuoteHistory.addListener((mt5API, args1) -> {
//            System.out.println(args1.Bars.size());
//            List<Bar> h4bars = MT5API.ConvertToTimeframe(args1.Bars,240);
//            System.out.println(h4bars.size());
//        });

		// 订阅监听行情数据
//		// 连接
//		MT5API api = new MT5API(5652512, "Aa123123!", "185.97.160.128", 443);
//		api.Connect();
//		// 订阅
//		List<String> symbolList = Arrays.asList("BCHUSDT", "USDJPY", "USDCAD", "USDHKD", "GBPJPY", "GBPCHF", "NAS100", "LTCUSDT", "NZDUSD", "GBPAUD", "CHA50"
//			, "AUDUSD", "EURGBP", "CADJPY", "HK50", "JPN225", "DOGEUSDT", "EURJPY", "ADAUSDT", "USOIL", "GER30", "XAUUSD", "USDCNH", "UKOIL", "FILUSDT"
//			, "USDCHF", "EURAUD", "AUDNZD", "BTCUSDT", "SOLUSDT", "ETHUSDT", "EURCHF", "XAGUSD", "DOTUSDT", "AUDJPY", "US30", "SANDUSDT", "EURUSD", "AXSUSDT", "NZDJPY", "US500");
//		for (String symbol : symbolList) {
//			try {
//				api.Subscribe(symbol);
//			} catch (Exception e) {
//				System.out.println("异常：" + e.getMessage());
//			}
//		}
//		// 监听
//		api.OnQuote.addListener(new OnQuote() {
//			@Override
//			public void invoke(MT5API sender, Quote quote) {
//				System.out.println("Symbol: " + quote.Symbol + ", Ask: " + quote.Ask + ", Time: " + quote.Bid + ", Time: " + quote.Time);
//			}
//		});
    }
}
