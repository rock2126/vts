import { fetchBoundedJson } from "../lib/http.ts";
import type { AdapterResult, TradingSignalItem } from "../types.ts";

interface InstrumentSpec {
	ticker: string;
	symbol: string;
	tradeSymbol: string;
	category: TradingSignalItem["category"];
	decimals: number;
	pipScale?: number;
}

interface TvScanResponse {
	totalCount?: number;
	data?: Array<{
		s: string;
		d: Array<string | number | null>;
	}>;
}

const INSTRUMENTS: InstrumentSpec[] = [
	// Forex
	{
		ticker: "FX:EURUSD",
		symbol: "EUR/USD",
		tradeSymbol: "EURUSD",
		category: "forex",
		decimals: 4,
		pipScale: 10000,
	},
	{
		ticker: "FX:GBPUSD",
		symbol: "GBP/USD",
		tradeSymbol: "GBPUSD",
		category: "forex",
		decimals: 4,
		pipScale: 10000,
	},
	{
		ticker: "FX:USDJPY",
		symbol: "USD/JPY",
		tradeSymbol: "USDJPY",
		category: "forex",
		decimals: 2,
		pipScale: 100,
	},
	{
		ticker: "FX:AUDUSD",
		symbol: "AUD/USD",
		tradeSymbol: "AUDUSD",
		category: "forex",
		decimals: 4,
		pipScale: 10000,
	},
	{
		ticker: "FX:USDCAD",
		symbol: "USD/CAD",
		tradeSymbol: "USDCAD",
		category: "forex",
		decimals: 4,
		pipScale: 10000,
	},
	{
		ticker: "FX:USDCHF",
		symbol: "USD/CHF",
		tradeSymbol: "USDCHF",
		category: "forex",
		decimals: 4,
		pipScale: 10000,
	},
	{
		ticker: "FX:NZDUSD",
		symbol: "NZD/USD",
		tradeSymbol: "NZDUSD",
		category: "forex",
		decimals: 4,
		pipScale: 10000,
	},
	{
		ticker: "FX:EURGBP",
		symbol: "EUR/GBP",
		tradeSymbol: "EURGBP",
		category: "forex",
		decimals: 4,
		pipScale: 10000,
	},
	// Crypto
	{
		ticker: "BINANCE:BTCUSDT",
		symbol: "BTC/USD",
		tradeSymbol: "BTCUSD",
		category: "crypto",
		decimals: 2,
	},
	{
		ticker: "BINANCE:ETHUSDT",
		symbol: "ETH/USD",
		tradeSymbol: "ETHUSD",
		category: "crypto",
		decimals: 2,
	},
	{
		ticker: "BINANCE:SOLUSDT",
		symbol: "SOL/USD",
		tradeSymbol: "SOLUSD",
		category: "crypto",
		decimals: 2,
	},
	{
		ticker: "BINANCE:XRPUSDT",
		symbol: "XRP/USD",
		tradeSymbol: "XRPUSD",
		category: "crypto",
		decimals: 4,
	},
	{
		ticker: "BINANCE:BNBUSDT",
		symbol: "BNB/USD",
		tradeSymbol: "BNBUSD",
		category: "crypto",
		decimals: 2,
	},
	// Stocks
	{ ticker: "NASDAQ:AAPL", symbol: "AAPL", tradeSymbol: "AAPL", category: "stocks", decimals: 2 },
	{ ticker: "NASDAQ:NVDA", symbol: "NVDA", tradeSymbol: "NVDA", category: "stocks", decimals: 2 },
	{ ticker: "NASDAQ:TSLA", symbol: "TSLA", tradeSymbol: "TSLA", category: "stocks", decimals: 2 },
	{ ticker: "NASDAQ:MSFT", symbol: "MSFT", tradeSymbol: "MSFT", category: "stocks", decimals: 2 },
	{ ticker: "NASDAQ:AMZN", symbol: "AMZN", tradeSymbol: "AMZN", category: "stocks", decimals: 2 },
	{ ticker: "NASDAQ:META", symbol: "META", tradeSymbol: "META", category: "stocks", decimals: 2 },
	// Indices
	{
		ticker: "TVC:SPX",
		symbol: "S&P 500",
		tradeSymbol: "US500",
		category: "indices",
		decimals: 2,
	},
	{
		ticker: "TVC:DJI",
		symbol: "Dow Jones",
		tradeSymbol: "US30",
		category: "indices",
		decimals: 2,
	},
	{
		ticker: "NASDAQ:NDX",
		symbol: "Nasdaq 100",
		tradeSymbol: "USTEC",
		category: "indices",
		decimals: 2,
	},
	{
		ticker: "TVC:DEU40",
		symbol: "DAX 40",
		tradeSymbol: "GER40",
		category: "indices",
		decimals: 2,
	},
	{
		ticker: "TVC:UKX",
		symbol: "FTSE 100",
		tradeSymbol: "UK100",
		category: "indices",
		decimals: 2,
	},
	// Commodities
	{
		ticker: "OANDA:XAUUSD",
		symbol: "XAU/USD",
		tradeSymbol: "XAUUSD",
		category: "commodities",
		decimals: 2,
	},
	{
		ticker: "OANDA:XAGUSD",
		symbol: "XAG/USD",
		tradeSymbol: "XAGUSD",
		category: "commodities",
		decimals: 3,
	},
	{
		ticker: "TVC:USOIL",
		symbol: "WTI Oil",
		tradeSymbol: "USOIL",
		category: "commodities",
		decimals: 2,
	},
	{
		ticker: "TVC:UKOIL",
		symbol: "Brent Oil",
		tradeSymbol: "UKOIL",
		category: "commodities",
		decimals: 2,
	},
	{
		ticker: "OANDA:NATGASUSD",
		symbol: "Natural Gas",
		tradeSymbol: "NATGAS",
		category: "commodities",
		decimals: 3,
	},
];

const SCAN_COLUMNS = [
	"name",
	"close",
	"Recommend.All|30",
	"Recommend.All",
	"Pivot.M.Classic.Middle|30",
	"Pivot.M.Classic.S1|30",
	"Pivot.M.Classic.S2|30",
	"Pivot.M.Classic.R1|30",
	"Pivot.M.Classic.R2|30",
	"Pivot.M.Classic.Middle",
	"Pivot.M.Classic.S1",
	"Pivot.M.Classic.S2",
	"Pivot.M.Classic.R1",
	"Pivot.M.Classic.R2",
	"ATR|30",
	"ATR",
	"RSI|30",
	"Recommend.All|60",
	"Recommend.All|240",
];

function asNum(val: string | number | null | undefined): number | null {
	return typeof val === "number" && Number.isFinite(val) ? val : null;
}

function formatPrice(value: number, decimals: number): string {
	return value.toLocaleString("en-US", {
		minimumFractionDigits: decimals,
		maximumFractionDigits: decimals,
		useGrouping: value >= 1000,
	});
}

function formatPublishedLabel(date: Date): string {
	return date.toLocaleString("en-US", {
		weekday: "long",
		year: "numeric",
		month: "long",
		day: "numeric",
		hour: "2-digit",
		minute: "2-digit",
		second: "2-digit",
		timeZone: "UTC",
		timeZoneName: "short",
	});
}

function buildXLabels(date: Date, timeframe: string): string[] {
	const months = [
		"Jan",
		"Feb",
		"Mar",
		"Apr",
		"May",
		"Jun",
		"Jul",
		"Aug",
		"Sep",
		"Oct",
		"Nov",
		"Dec",
	];
	if (timeframe === "DAILY") {
		const m = date.getUTCMonth();
		return [months[(m + 10) % 12], months[(m + 11) % 12], months[m]];
	}
	return [`${months[date.getUTCMonth()]} ${date.getUTCDate()}`];
}

export async function aggregateTradingSignals(
	category: string,
	lang: string,
	timeoutMs: number,
): Promise<AdapterResult<TradingSignalItem[]>> {
	const normalizedCategory = category.trim().toLowerCase();
	const selectedSpecs =
		!normalizedCategory || normalizedCategory === "all"
			? INSTRUMENTS
			: INSTRUMENTS.filter((spec) => spec.category === normalizedCategory);

	if (selectedSpecs.length === 0) {
		return {
			adapter: "tradingview-scanner",
			fallbackUsed: false,
			data: [],
			sources: [{ adapter: "tradingview-scanner", tier: "market", count: 0, ok: true }],
		};
	}

	const specByTicker = new Map(selectedSpecs.map((spec) => [spec.ticker, spec]));
	const scanPayload = await fetchBoundedJson<TvScanResponse>(
		"https://scanner.tradingview.com/global/scan",
		{
			method: "POST",
			headers: {
				"Content-Type": "application/json",
				Origin: "https://www.tradingview.com",
				Referer: "https://www.tradingview.com/",
			},
			body: JSON.stringify({
				symbols: { tickers: selectedSpecs.map((s) => s.ticker) },
				columns: SCAN_COLUMNS,
			}),
			timeoutMs,
		},
	);

	const now = new Date();
	const nowIso = now.toISOString();
	const nowMs = now.getTime();
	const publishedLabel = formatPublishedLabel(now);
	const zh = lang.toLowerCase().startsWith("zh");
	const items: TradingSignalItem[] = [];

	for (const row of scanPayload.data ?? []) {
		const spec = specByTicker.get(row.s);
		if (!spec) continue;
		const d = row.d;
		const close = asNum(d[1]);
		if (close === null || close <= 0) continue;

		const rec30 = asNum(d[2]);
		const recDaily = asNum(d[3]);
		const piv30 = asNum(d[4]);
		const s1_30 = asNum(d[5]);
		const s2_30 = asNum(d[6]);
		const r1_30 = asNum(d[7]);
		const r2_30 = asNum(d[8]);
		const pivD = asNum(d[9]);
		const s1_D = asNum(d[10]);
		const s2_D = asNum(d[11]);
		const r1_D = asNum(d[12]);
		const r2_D = asNum(d[13]);
		const atr30 = asNum(d[14]);
		const atrD = asNum(d[15]);
		const rec60 = asNum(d[17]);
		const rec240 = asNum(d[18]);

		const useIntraday = piv30 !== null && s1_30 !== null && r1_30 !== null;
		const timeframe = useIntraday ? "30 MIN" : "DAILY";
		const step = Math.max(
			(useIntraday ? atr30 : atrD) ?? close * (spec.category === "forex" ? 0.0025 : 0.012),
			close * 0.0005,
		);

		const pivot = (useIntraday ? piv30 : pivD) ?? close;
		const rawR1 = (useIntraday ? r1_30 : r1_D) ?? pivot + step;
		const rawR2 = (useIntraday ? r2_30 : r2_D) ?? rawR1 + step * 0.85;
		const rawS1 = (useIntraday ? s1_30 : s1_D) ?? pivot - step;
		const rawS2 = (useIntraday ? s2_30 : s2_D) ?? rawS1 - step * 0.85;

		const r1 = rawR1 > pivot ? rawR1 : pivot + step;
		const r2 = rawR2 > r1 ? rawR2 : r1 + step * 0.85;
		const s1 = rawS1 < pivot ? rawS1 : pivot - step;
		const s2 = rawS2 < s1 ? rawS2 : s1 - step * 0.85;

		const tfScores = [rec30, rec60, rec240, recDaily].filter((v): v is number => v !== null);
		const weightedScore =
			tfScores.length > 0
				? tfScores.reduce((acc, v) => acc + v, 0) / tfScores.length
				: close >= pivot
					? 0.2
					: -0.2;
		const bullish = weightedScore >= 0;
		const alignedCount = tfScores.filter((v) => (bullish ? v >= 0 : v < 0)).length;
		const consensusTag =
			tfScores.length > 1
				? zh
					? `（${alignedCount}/${tfScores.length} 周期技术指标共振）`
					: ` (${alignedCount}/${tfScores.length} timeframes aligned)`
				: "";

		const direction: TradingSignalItem["direction"] = bullish ? "bullish" : "bearish";
		const target1 = bullish ? r1 : s1;
		const target2 = bullish ? r2 : s2;
		const altTarget1 = bullish ? s1 : r1;
		const altTarget2 = bullish ? s2 : r2;

		let expectedMove: string;
		if (spec.pipScale) {
			const lowPips = Math.max(1, Math.round(Math.abs(target1 - close) * spec.pipScale));
			const highPips = Math.max(
				lowPips + 5,
				Math.round(Math.abs(target2 - close) * spec.pipScale),
			);
			expectedMove = `${lowPips} - ${highPips} PIPS`;
		} else {
			const pct = Math.max(0.15, (Math.abs(target1 - close) / close) * 100);
			expectedMove = `${pct.toFixed(2)}%`;
		}

		const pivotStr = formatPrice(pivot, spec.decimals);
		const target1Str = formatPrice(target1, spec.decimals);
		const target2Str = formatPrice(target2, spec.decimals);
		const alt1Str = formatPrice(altTarget1, spec.decimals);
		const alt2Str = formatPrice(altTarget2, spec.decimals);

		const preferredScenario = zh
			? bullish
				? `在 ${pivotStr} 之上看涨，目标位依次关注 ${target1Str} 与 ${target2Str}${consensusTag}。`
				: `在 ${pivotStr} 之下看跌，目标位依次关注 ${target1Str} 与 ${target2Str}${consensusTag}。`
			: bullish
				? `Long positions above ${pivotStr} with targets at ${target1Str} & ${target2Str} in extension${consensusTag}.`
				: `Short positions below ${pivotStr} with targets at ${target1Str} & ${target2Str} in extension${consensusTag}.`;

		const alternativeScenario = zh
			? bullish
				? `若有效跌破 ${pivotStr}，则转为看跌，下看 ${alt1Str} 与 ${alt2Str}。`
				: `若有效突破 ${pivotStr}，则转为看涨，上看 ${alt1Str} 与 ${alt2Str}。`
			: bullish
				? `Below ${pivotStr} look for further downside with ${alt1Str} & ${alt2Str} as targets.`
				: `Above ${pivotStr} look for further upside with ${alt1Str} & ${alt2Str} as targets.`;

		items.push({
			id: `tv-sig-${spec.tradeSymbol.toLowerCase()}`,
			symbol: spec.symbol,
			tradeSymbol: spec.tradeSymbol,
			category: spec.category,
			timeframe,
			publishedAtUtc: nowIso,
			publishedTimestamp: nowMs,
			publishedLabel,
			direction,
			expectedMove,
			targetPrice: target1Str,
			pivotPrice: pivotStr,
			currentPrice: formatPrice(close, spec.decimals),
			resistances: [formatPrice(r1, spec.decimals), formatPrice(r2, spec.decimals)],
			supports: [formatPrice(s1, spec.decimals), formatPrice(s2, spec.decimals)],
			decimals: spec.decimals,
			xLabels: buildXLabels(now, timeframe),
			chartImageUrl: null,
			preferredScenario,
			alternativeScenario,
			attribution: zh
				? "技术分析聚合 · VTS Insights Worker"
				: "Technical Views · VTS Insights Worker",
		});
	}

	return {
		adapter: "tradingview-scanner",
		fallbackUsed: false,
		data: items,
		sources: [
			{ adapter: "tradingview-scanner", tier: "market", count: items.length, ok: true },
		],
	};
}
