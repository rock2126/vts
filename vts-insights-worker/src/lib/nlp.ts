import type { SentimentLabel } from "../types.ts";

interface EntityRule {
	code: string;
	zh: string;
	en: string;
	patterns: RegExp[];
}

const ENTITY_RULES: EntityRule[] = [
	// Major FX
	{
		code: "EURUSD",
		zh: "欧元/美元",
		en: "EUR/USD",
		patterns: [/\beur\/?usd\b/i, /欧元兑美元|欧元\/美元/],
	},
	{
		code: "GBPUSD",
		zh: "英镑/美元",
		en: "GBP/USD",
		patterns: [/\bgbp\/?usd\b/i, /英镑兑美元|英镑\/美元/],
	},
	{
		code: "USDJPY",
		zh: "美元/日元",
		en: "USD/JPY",
		patterns: [/\busd\/?jpy\b/i, /美元兑日元|美元\/日元/],
	},
	{
		code: "AUDUSD",
		zh: "澳元/美元",
		en: "AUD/USD",
		patterns: [/\baud\/?usd\b/i, /澳元兑美元|澳元\/美元/],
	},
	{
		code: "USDCAD",
		zh: "美元/加元",
		en: "USD/CAD",
		patterns: [/\busd\/?cad\b/i, /美元兑加元|美元\/加元/],
	},
	{
		code: "USDCHF",
		zh: "美元/瑞郎",
		en: "USD/CHF",
		patterns: [/\busd\/?chf\b/i, /美元兑瑞郎|美元\/瑞郎/],
	},
	{
		code: "NZDUSD",
		zh: "纽元/美元",
		en: "NZD/USD",
		patterns: [/\bnzd\/?usd\b/i, /纽元兑美元|纽元\/美元/],
	},
	{
		code: "DXY",
		zh: "美元指数",
		en: "DXY",
		patterns: [/\bdxy\b/i, /u\.?s\.?\s+dollar\s+index/i, /美元指数/],
	},
	// Metals & Energy
	{
		code: "XAUUSD",
		zh: "黄金",
		en: "Gold (XAU/USD)",
		patterns: [/\bxau\/?usd\b/i, /\bgold\b/i, /黄金|金价|现货黄金/],
	},
	{
		code: "XAGUSD",
		zh: "白银",
		en: "Silver (XAG/USD)",
		patterns: [/\bxag\/?usd\b/i, /\bsilver\b/i, /白银|银价/],
	},
	{
		code: "USOIL",
		zh: "WTI原油",
		en: "WTI Oil",
		patterns: [/\bwti\b/i, /\busoil\b/i, /crude\s+oil/i, /美原油|国际油价|原油/],
	},
	{ code: "UKOIL", zh: "布伦特原油", en: "Brent Oil", patterns: [/\bbrent\b/i, /布伦特/] },
	// Crypto
	{
		code: "BTCUSD",
		zh: "比特币",
		en: "BTC/USD",
		patterns: [/\bbitcoin\b/i, /\bbtc(?:\/?usd)?\b/i, /比特币/],
	},
	{
		code: "ETHUSD",
		zh: "以太坊",
		en: "ETH/USD",
		patterns: [/\bethereum\b/i, /\beth(?:\/?usd)?\b/i, /以太坊|以太币/],
	},
	{ code: "SOLUSD", zh: "Solana", en: "SOL/USD", patterns: [/\bsolana\b/i, /\bsol\/?usd\b/i] },
	// Indices
	{
		code: "US500",
		zh: "标普500",
		en: "S&P 500",
		patterns: [/s&p\s*500/i, /\bspx\b/i, /标普500|标普/],
	},
	{
		code: "USTEC",
		zh: "纳斯达克",
		en: "Nasdaq 100",
		patterns: [/\bnasdaq\b/i, /\bndx\b/i, /纳斯达克|纳指/],
	},
	{
		code: "US30",
		zh: "道琼斯",
		en: "Dow Jones",
		patterns: [/dow\s+jones/i, /\bdjia\b/i, /道琼斯|道指/],
	},
	{ code: "GER40", zh: "德国DAX", en: "DAX 40", patterns: [/\bdax\b/i, /德国dax/i] },
	{ code: "UK100", zh: "富时100", en: "FTSE 100", patterns: [/\bftse\s*100\b/i, /富时100/] },
	// Major Stocks
	{ code: "NVDA", zh: "英伟达", en: "NVDA", patterns: [/\bnvidia\b/i, /\bnvda\b/i, /英伟达/] },
	{
		code: "AAPL",
		zh: "苹果",
		en: "AAPL",
		patterns: [/\bapple\b/i, /\baapl\b/i, /苹果公司|苹果股价/],
	},
	{ code: "TSLA", zh: "特斯拉", en: "TSLA", patterns: [/\btesla\b/i, /\btsla\b/i, /特斯拉/] },
	{ code: "MSFT", zh: "微软", en: "MSFT", patterns: [/\bmicrosoft\b/i, /\bmsft\b/i, /微软/] },
	{ code: "AMZN", zh: "亚马逊", en: "AMZN", patterns: [/\bamazon\b/i, /\bamzn\b/i, /亚马逊/] },
	{ code: "META", zh: "Meta", en: "META", patterns: [/\bmeta\s+platforms\b/i, /facebook/i] },
	// Central Banks & Agencies
	{
		code: "FED",
		zh: "美联储",
		en: "Federal Reserve",
		patterns: [/federal\s+reserve/i, /\bfomc\b/i, /\bfed\b/i, /美联储/],
	},
	{
		code: "ECB",
		zh: "欧洲央行",
		en: "ECB",
		patterns: [/european\s+central\s+bank/i, /\becb\b/i, /欧洲央行|欧央行/],
	},
	{
		code: "BOE",
		zh: "英国央行",
		en: "BoE",
		patterns: [/bank\s+of\s+england/i, /\bboe\b/i, /英国央行/],
	},
	{
		code: "BOJ",
		zh: "日本央行",
		en: "BoJ",
		patterns: [/bank\s+of\s+japan/i, /\bboj\b/i, /日本央行|日央行/],
	},
	{
		code: "SEC",
		zh: "美国SEC",
		en: "SEC",
		patterns: [/\bsec\b/i, /securities\s+and\s+exchange\s+commission/i, /美国证监会/],
	},
	{
		code: "BEA",
		zh: "美国经济分析局",
		en: "BEA",
		patterns: [/bureau\s+of\s+economic\s+analysis/i, /\bgdp\b/i, /\bpce\b/i],
	},
];

const BULLISH_TERMS: RegExp[] = [
	/\b(surge|surges|soar|soars|rally|rallies|jump|jumps|gain|gains|rise|rises|bullish|rebound|rebounds|breakout|beat|beats|upgrade|upgraded|record\s+high|stronger|hawkish|expand|expansion|growth|boost|boosts)\b/i,
	/(大涨|暴涨|飙升|拉升|走强|反弹|新高|突破|看涨|利好|超预期|强劲|扩张|复苏|上调|回暖|走高|企稳)/,
];

const BEARISH_TERMS: RegExp[] = [
	/\b(plunge|plunges|dive|dives|drop|drops|fall|falls|slump|slumps|tumble|tumbles|crash|selloff|sell-off|bearish|decline|declines|weaken|weakens|miss|misses|downgrade|downgraded|recession|default|warning|crisis|layoffs|tariff|sanctions|contraction|cut\s+forecast)\b/i,
	/(大跌|暴跌|重挫|下挫|走软|走弱|跌破|新低|看跌|利空|不及预期|疲软|萎缩|衰退|违约|风险|下调|承压|抛售|回落)/,
];

export interface NlpAnalysis {
	sentiment: SentimentLabel;
	sentimentScore: number;
	tags: string[];
	tagCodes: string[];
}

function normalizeRawSymbolCode(rawSymbol: string): string {
	const afterColon = rawSymbol.includes(":")
		? (rawSymbol.split(":").pop() ?? rawSymbol)
		: rawSymbol;
	return afterColon
		.replace(/USDT$/i, "USD")
		.replace(/[^A-Za-z0-9]/g, "")
		.toUpperCase();
}

export function analyzeFinancialText(
	title: string,
	summary: string,
	rawSymbols: Array<{ symbol?: string }> | undefined,
	lang: string,
	extraTags?: string[],
): NlpAnalysis {
	const zh = lang.trim().toLowerCase().startsWith("zh");
	const combined = `${title} ${summary}`;
	const codeSet = new Set<string>();
	const tagSet = new Set<string>();

	if (Array.isArray(rawSymbols)) {
		for (const item of rawSymbols) {
			if (!item.symbol) continue;
			const code = normalizeRawSymbolCode(item.symbol);
			if (!code) continue;
			codeSet.add(code);
			const matchedRule = ENTITY_RULES.find((r) => r.code === code);
			tagSet.add(matchedRule ? (zh ? matchedRule.zh : matchedRule.en) : code);
		}
	}

	for (const rule of ENTITY_RULES) {
		if (rule.patterns.some((p) => p.test(combined))) {
			codeSet.add(rule.code);
			tagSet.add(zh ? rule.zh : rule.en);
		}
	}

	if (Array.isArray(extraTags)) {
		for (const tag of extraTags) {
			const clean = tag.trim();
			if (clean) tagSet.add(clean);
		}
	}

	// Score sentiment (title weighted 2x, summary 1x)
	let bullishHits = 0;
	let bearishHits = 0;
	for (const regex of BULLISH_TERMS) {
		const titleMatches = title.match(
			new RegExp(regex.source, `${regex.flags.replace("g", "")}g`),
		);
		const sumMatches = summary.match(
			new RegExp(regex.source, `${regex.flags.replace("g", "")}g`),
		);
		bullishHits += (titleMatches?.length ?? 0) * 2 + (sumMatches?.length ?? 0);
	}
	for (const regex of BEARISH_TERMS) {
		const titleMatches = title.match(
			new RegExp(regex.source, `${regex.flags.replace("g", "")}g`),
		);
		const sumMatches = summary.match(
			new RegExp(regex.source, `${regex.flags.replace("g", "")}g`),
		);
		bearishHits += (titleMatches?.length ?? 0) * 2 + (sumMatches?.length ?? 0);
	}

	const totalHits = bullishHits + bearishHits;
	let sentimentScore = 0;
	let sentiment: SentimentLabel = "neutral";
	if (totalHits > 0) {
		sentimentScore = Number(((bullishHits - bearishHits) / totalHits).toFixed(2));
		if (sentimentScore >= 0.25) sentiment = "bullish";
		else if (sentimentScore <= -0.25) sentiment = "bearish";
	}

	return {
		sentiment,
		sentimentScore,
		tags: Array.from(tagSet).slice(0, 8),
		tagCodes: Array.from(codeSet).slice(0, 8),
	};
}
