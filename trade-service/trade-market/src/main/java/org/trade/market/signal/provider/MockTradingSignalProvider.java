package org.trade.market.signal.provider;

import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.trade.market.signal.dto.TradingSignalQuery;
import org.trade.market.signal.vo.TradingSignalVO;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Built-in realistic Trading Central style technical views fallback provider
 * covering all 5 prototype categories: forex, crypto, stocks, indices, commodities.
 */
@Component
public class MockTradingSignalProvider implements TradingSignalProvider {

	public static final String CODE = "mock";

	private static final DateTimeFormatter ISO_UTC = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss'Z'")
		.withZone(ZoneOffset.UTC);

	private record SignalTemplate(
		String id,
		String symbol,
		String tradeSymbol,
		String category,
		String timeframe,
		int minutesAgo,
		String publishedLabel,
		String direction,
		String expectedMove,
		String targetPrice,
		String pivotPrice,
		String currentPrice,
		List<String> resistances,
		List<String> supports,
		int decimals,
		List<String> xLabels,
		String preferredZh,
		String alternativeZh,
		String preferredEn,
		String alternativeEn
	) {}

	private static final List<SignalTemplate> TEMPLATES = List.of(
		// ==================== FOREX ====================
		new SignalTemplate(
			"tc-fx-gbpusd", "GBP/USD", "GBPUSD", "forex", "30 MIN", 15,
			"Thursday, December 10, 2026 11:30:18 PM UTC",
			"bearish", "11 - 28 PIPS", "1.2879", "1.2976", "1.2907",
			List.of("1.3006", "1.3023"), List.of("1.2896", "1.2879"), 4, List.of("Dec 14"),
			"在 1.2976 转折位下方保持看空，目标位依次看向 1.2896 及 1.2879。",
			"如向上突破 1.2976，则看涨空间打开，上方阻力看向 1.3006 与 1.3023。",
			"Short positions below 1.2976 with targets at 1.2896 & 1.2879 in extension.",
			"Above 1.2976 look for further upside with 1.3006 & 1.3023 as targets."
		),
		new SignalTemplate(
			"tc-fx-audjpy", "AUD/JPY", "AUDJPY", "forex", "30 MIN", 15,
			"Thursday, December 10, 2026 11:30:18 PM UTC",
			"bearish", "36 - 58 PIPS", "104.50", "105.54", "105.08",
			List.of("105.92", "106.15"), List.of("104.73", "104.50"), 2, List.of("Dec 14"),
			"在 105.54 转折位下方偏空，下方目标看向 104.73 与 104.50。",
			"若有效站上 105.54，则转为看涨，上方关注 105.92 及 106.15。",
			"Short positions below 105.54 with targets at 104.73 & 104.50 in extension.",
			"Above 105.54 look for further upside with 105.92 & 106.15 as targets."
		),
		new SignalTemplate(
			"tc-fx-audusd", "AUD/USD", "AUDUSD", "forex", "30 MIN", 15,
			"Thursday, December 10, 2026 11:30:18 PM UTC",
			"bullish", "25 - 36 PIPS", "0.6539", "0.6485", "0.6503",
			List.of("0.6528", "0.6539"), List.of("0.6466", "0.6455"), 4, List.of("Dec 14"),
			"在 0.6485 转折位上方偏多，上方目标看向 0.6528 与 0.6539。",
			"若跌破 0.6485，则看空压力增强，下方支撑看向 0.6466 与 0.6455。",
			"Long positions above 0.6485 with targets at 0.6528 & 0.6539 in extension.",
			"Below 0.6485 look for further downside with 0.6466 & 0.6455 as targets."
		),
		new SignalTemplate(
			"tc-fx-eurusd", "EUR/USD", "EURUSD", "forex", "30 MIN", 24,
			"Thursday, December 10, 2026 11:21:10 PM UTC",
			"bullish", "18 - 34 PIPS", "1.0915", "1.0842", "1.0868",
			List.of("1.0895", "1.0915"), List.of("1.0820", "1.0802"), 4, List.of("Dec 14"),
			"在 1.0842 上方维持多头倾向，目标位看 1.0895 与 1.0915。",
			"如跌破 1.0842，则可能回测 1.0820 及 1.0802 支撑位。",
			"Long positions above 1.0842 with targets at 1.0895 & 1.0915 in extension.",
			"Below 1.0842 look for further downside with 1.0820 & 1.0802 as targets."
		),
		new SignalTemplate(
			"tc-fx-usdjpy", "USD/JPY", "USDJPY", "forex", "30 MIN", 32,
			"Thursday, December 10, 2026 11:13:05 PM UTC",
			"bullish", "42 - 76 PIPS", "153.20", "151.95", "152.42",
			List.of("152.85", "153.20"), List.of("151.55", "151.20"), 2, List.of("Dec 14"),
			"在 151.95 关键转折位上方看涨，目标 152.85 及 153.20。",
			"跌破 151.95 后将引发深度回调，看向 151.55 与 151.20。",
			"Long positions above 151.95 with targets at 152.85 & 153.20 in extension.",
			"Below 151.95 look for further downside with 151.55 & 151.20 as targets."
		),
		new SignalTemplate(
			"tc-fx-usdcad", "USD/CAD", "USDCAD", "forex", "30 MIN", 40,
			"Thursday, December 10, 2026 11:05:44 PM UTC",
			"bearish", "15 - 32 PIPS", "1.3912", "1.3992", "1.3958",
			List.of("1.4018", "1.4036"), List.of("1.3932", "1.3912"), 4, List.of("Dec 14"),
			"在 1.3992 转折位下方看空，短线目标 1.3932 与 1.3912。",
			"上破 1.3992 后看多，上方阻力位于 1.4018 与 1.4036。",
			"Short positions below 1.3992 with targets at 1.3932 & 1.3912 in extension.",
			"Above 1.3992 look for further upside with 1.4018 & 1.4036 as targets."
		),

		// ==================== INDICES ====================
		new SignalTemplate(
			"tc-idx-dax", "Dax", "GER40", "indices", "DAILY", 180,
			"Monday, December 7, 2026 9:38:39 AM CET",
			"bearish", "3.84%", "24,800", "26,600", "25,791",
			List.of("27,000", "27,900"), List.of("25,330", "24,800"), 0, List.of("Oct", "Nov", "Dec"),
			"在 26,600 阻力转折位下方承压，日线目标依次看 25,330 与 24,800。",
			"突破 26,600 后多头重启，上方目标看 27,000 与 27,900。",
			"Short positions below 26,600 with targets at 25,330 & 24,800 in extension.",
			"Above 26,600 look for further upside with 27,000 & 27,900 as targets."
		),
		new SignalTemplate(
			"tc-idx-stoxx50", "Euro Stoxx 50", "EU50", "indices", "DAILY", 188,
			"Monday, December 7, 2026 9:30:20 AM CET",
			"bearish", "4.73%", "5,890", "6,430", "6,183",
			List.of("6,580", "6,700"), List.of("6,020", "5,890"), 0, List.of("Oct", "Nov", "Dec"),
			"在 6,430 下方保持偏空结构，下方支撑目标看 6,020 与 5,890。",
			"上破 6,430 则缓解下行压力，上方关注 6,580 及 6,700。",
			"Short positions below 6,430 with targets at 6,020 & 5,890 in extension.",
			"Above 6,430 look for further upside with 6,580 & 6,700 as targets."
		),
		new SignalTemplate(
			"tc-idx-ftse100", "FTSE 100", "UK100", "indices", "DAILY", 190,
			"Monday, December 7, 2026 9:28:57 AM CET",
			"bullish", "2.80%", "11,280", "10,710", "10,973",
			List.of("11,138", "11,280"), List.of("10,480", "10,330"), 0, List.of("Oct", "Nov", "Dec"),
			"在 10,710 支撑转折位上方延续上涨动能，目标看 11,138 与 11,280。",
			"跌破 10,710 将转为震荡回落，下方支撑在 10,480 与 10,330。",
			"Long positions above 10,710 with targets at 11,138 & 11,280 in extension.",
			"Below 10,710 look for further downside with 10,480 & 10,330 as targets."
		),
		new SignalTemplate(
			"tc-idx-us500", "S&P 500", "US500", "indices", "DAILY", 210,
			"Monday, December 7, 2026 9:08:12 AM CET",
			"bullish", "2.15%", "6,240", "5,995", "6,108",
			List.of("6,185", "6,240"), List.of("5,930", "5,860"), 0, List.of("Oct", "Nov", "Dec"),
			"在 5,995 上方维持上行通道，目标指向 6,185 与 6,240。",
			"若回落至 5,995 下方，下方支撑关注 5,930 与 5,860。",
			"Long positions above 5,995 with targets at 6,185 & 6,240 in extension.",
			"Below 5,995 look for further downside with 5,930 & 5,860 as targets."
		),

		// ==================== CRYPTO ====================
		new SignalTemplate(
			"tc-cr-btcusd", "BTC/USD", "BTCUSD", "crypto", "30 MIN", 12,
			"Thursday, December 10, 2026 11:35:00 PM UTC",
			"bullish", "2.45%", "103,800", "99,450", "101,320",
			List.of("102,650", "103,800"), List.of("98,200", "97,100"), 0, List.of("Dec 14"),
			"在 99,450 关键支撑上方多头占优，目标看 102,650 与 103,800。",
			"若失守 99,450，则短线回撤看向 98,200 与 97,100。",
			"Long positions above 99,450 with targets at 102,650 & 103,800 in extension.",
			"Below 99,450 look for further downside with 98,200 & 97,100 as targets."
		),
		new SignalTemplate(
			"tc-cr-ethusd", "ETH/USD", "ETHUSD", "crypto", "30 MIN", 18,
			"Thursday, December 10, 2026 11:29:15 PM UTC",
			"bullish", "3.10%", "3,980", "3,790", "3,860",
			List.of("3,925", "3,980"), List.of("3,720", "3,660"), 0, List.of("Dec 14"),
			"在 3,790 上方延续反弹节奏，目标看 3,925 及 3,980。",
			"跌破 3,790 将下探 3,720 与 3,660 支撑区。",
			"Long positions above 3,790 with targets at 3,925 & 3,980 in extension.",
			"Below 3,790 look for further downside with 3,720 & 3,660 as targets."
		),
		new SignalTemplate(
			"tc-cr-solusd", "SOL/USD", "SOLUSD", "crypto", "30 MIN", 25,
			"Thursday, December 10, 2026 11:22:40 PM UTC",
			"bearish", "3.65%", "214.50", "228.40", "222.60",
			List.of("232.80", "236.50"), List.of("218.20", "214.50"), 2, List.of("Dec 14"),
			"在 228.40 下方承压整理，下方看 218.20 与 214.50。",
			"站稳 228.40 上方后上看 232.80 与 236.50。",
			"Short positions below 228.40 with targets at 218.20 & 214.50 in extension.",
			"Above 228.40 look for further upside with 232.80 & 236.50 as targets."
		),

		// ==================== STOCKS ====================
		new SignalTemplate(
			"tc-st-nvda", "NVIDIA (NVDA)", "NVDA", "stocks", "DAILY", 90,
			"Thursday, December 10, 2026 10:15:00 PM UTC",
			"bullish", "4.20%", "152.80", "141.50", "146.60",
			List.of("149.90", "152.80"), List.of("138.20", "135.40"), 2, List.of("Oct", "Nov", "Dec"),
			"在 141.50 转折位上方多头趋势完好，上看 149.90 与 152.80。",
			"若跌破 141.50，则可能测试 138.20 与 135.40 支撑。",
			"Long positions above 141.50 with targets at 149.90 & 152.80 in extension.",
			"Below 141.50 look for further downside with 138.20 & 135.40 as targets."
		),
		new SignalTemplate(
			"tc-st-aapl", "Apple (AAPL)", "AAPL", "stocks", "DAILY", 105,
			"Thursday, December 10, 2026 10:00:00 PM UTC",
			"bullish", "2.65%", "256.00", "244.80", "249.40",
			List.of("253.20", "256.00"), List.of("241.50", "238.90"), 2, List.of("Oct", "Nov", "Dec"),
			"在 244.80 上方看涨，目标 253.20 及 256.00。",
			"跌破 244.80 后转入调整，看向 241.50 与 238.90。",
			"Long positions above 244.80 with targets at 253.20 & 256.00 in extension.",
			"Below 244.80 look for further downside with 241.50 & 238.90 as targets."
		),
		new SignalTemplate(
			"tc-st-tsla", "Tesla (TSLA)", "TSLA", "stocks", "DAILY", 112,
			"Thursday, December 10, 2026 9:53:00 PM UTC",
			"bearish", "4.85%", "342.00", "374.50", "359.40",
			List.of("385.00", "394.20"), List.of("350.80", "342.00"), 2, List.of("Oct", "Nov", "Dec"),
			"在 374.50 阻力下方偏空，回撤目标 350.80 与 342.00。",
			"突破 374.50 将打开反弹空间，看 385.00 与 394.20。",
			"Short positions below 374.50 with targets at 350.80 & 342.00 in extension.",
			"Above 374.50 look for further upside with 385.00 & 394.20 as targets."
		),

		// ==================== COMMODITIES ====================
		new SignalTemplate(
			"tc-cm-xauusd", "Gold (XAU/USD)", "XAUUSD", "commodities", "30 MIN", 10,
			"Thursday, December 10, 2026 11:38:20 PM UTC",
			"bullish", "18 - 32 USD", "2,728.00", "2,678.00", "2,696.40",
			List.of("2,714.00", "2,728.00"), List.of("2,664.00", "2,651.00"), 2, List.of("Dec 14"),
			"现货黄金在 2,678.00 支撑转折位上方维持多头格局，目标看 2,714.00 与 2,728.00。",
			"跌破 2,678.00 后转弱，下方支撑依次看 2,664.00 与 2,651.00。",
			"Long positions above 2,678.00 with targets at 2,714.00 & 2,728.00 in extension.",
			"Below 2,678.00 look for further downside with 2,664.00 & 2,651.00 as targets."
		),
		new SignalTemplate(
			"tc-cm-xagusd", "Silver (XAG/USD)", "XAGUSD", "commodities", "30 MIN", 14,
			"Thursday, December 10, 2026 11:34:10 PM UTC",
			"bearish", "0.45 - 0.85 USD", "44.25", "45.65", "45.10",
			List.of("46.05", "46.40"), List.of("44.65", "44.25"), 2, List.of("Dec 14"),
			"现货白银在 45.65 下方承压，短线目标看 44.65 与 44.25。",
			"上破 45.65 后转为看多，上方阻力在 46.05 与 46.40。",
			"Short positions below 45.65 with targets at 44.65 & 44.25 in extension.",
			"Above 45.65 look for further upside with 46.05 & 46.40 as targets."
		),
		new SignalTemplate(
			"tc-cm-usoil", "WTI Crude Oil", "USOIL", "commodities", "30 MIN", 20,
			"Thursday, December 10, 2026 11:28:00 PM UTC",
			"bullish", "1.10 - 1.95 USD", "71.80", "69.10", "69.85",
			List.of("70.95", "71.80"), List.of("68.35", "67.60"), 2, List.of("Dec 14"),
			"WTI 原油在 69.10 上方企稳回升，目标看 70.95 与 71.80。",
			"若失守 69.10，则回测 68.35 及 67.60 支撑位。",
			"Long positions above 69.10 with targets at 70.95 & 71.80 in extension.",
			"Below 69.10 look for further downside with 68.35 & 67.60 as targets."
		)
	);

	@Override
	public String getCode() {
		return CODE;
	}

	@Override
	public boolean isConfigured() {
		return true;
	}

	@Override
	public List<TradingSignalVO> fetchSignals(TradingSignalQuery query) {
		boolean isZh = !StringUtils.hasText(query.getLang()) || query.getLang().toLowerCase(Locale.ROOT).startsWith("zh");
		long now = System.currentTimeMillis();
		List<TradingSignalVO> items = new ArrayList<>(TEMPLATES.size());
		for (SignalTemplate tpl : TEMPLATES) {
			long ts = now - tpl.minutesAgo() * 60_000L;
			items.add(TradingSignalVO.builder()
				.id(tpl.id())
				.symbol(tpl.symbol())
				.tradeSymbol(tpl.tradeSymbol())
				.category(tpl.category())
				.timeframe(tpl.timeframe())
				.publishedAtUtc(ISO_UTC.format(Instant.ofEpochMilli(ts)))
				.publishedTimestamp(ts)
				.publishedLabel(tpl.publishedLabel())
				.direction(tpl.direction())
				.expectedMove(tpl.expectedMove())
				.targetPrice(tpl.targetPrice())
				.pivotPrice(tpl.pivotPrice())
				.currentPrice(tpl.currentPrice())
				.resistances(tpl.resistances())
				.supports(tpl.supports())
				.decimals(tpl.decimals())
				.xLabels(tpl.xLabels())
				.chartImageUrl(null)
				.preferredScenario(isZh ? tpl.preferredZh() : tpl.preferredEn())
				.alternativeScenario(isZh ? tpl.alternativeZh() : tpl.alternativeEn())
				.attribution("Research © 2026 Trading Central")
				.build());
		}
		return items;
	}
}
