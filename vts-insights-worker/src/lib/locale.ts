// Normalize only the locales supported by the client. Never pass arbitrary query strings to Intl.
export function normalizeLangKey(language: string) {
	const tag = language.trim().replaceAll("_", "-").toLowerCase();
	const base = tag.split("-")[0];
	if (base === "zh") return /^zh-(tw|hk|mo|hant)(-|$)/.test(tag) ? "zh-TW" : "zh-CN";
	switch (base) {
		case "ja":
			return "ja-JP";
		case "id":
			return "id-ID";
		case "ms":
			return "ms-MY";
		case "th":
			return "th-TH";
		case "vi":
			return "vi-VN";
		default:
			return "en-US";
	}
}

type Scenario = (pivot: string, first: string, second: string) => string;
type SignalCopy = {
	above: Scenario;
	below: Scenario;
	alternativeDown: Scenario;
	alternativeUp: Scenario;
	alignment: (ratio: string) => string;
	attribution: string;
};

export const signalCopy: Record<ReturnType<typeof normalizeLangKey>, SignalCopy> = {
	"en-US": {
		above: (p, a, b) => `Long positions above ${p} with targets at ${a} & ${b} in extension.`,
		below: (p, a, b) => `Short positions below ${p} with targets at ${a} & ${b} in extension.`,
		alternativeDown: (p, a, b) =>
			`Below ${p} look for further downside with ${a} & ${b} as targets.`,
		alternativeUp: (p, a, b) =>
			`Above ${p} look for further upside with ${a} & ${b} as targets.`,
		alignment: (r) => ` (${r} timeframes aligned)`,
		attribution: "Technical Views",
	},
	"zh-CN": {
		above: (p, a, b) => `在 ${p} 之上看涨，目标位依次关注 ${a} 与 ${b}。`,
		below: (p, a, b) => `在 ${p} 之下看跌，目标位依次关注 ${a} 与 ${b}。`,
		alternativeDown: (p, a, b) => `若有效跌破 ${p}，则转为看跌，下看 ${a} 与 ${b}。`,
		alternativeUp: (p, a, b) => `若有效突破 ${p}，则转为看涨，上看 ${a} 与 ${b}。`,
		alignment: (r) => `（${r} 周期技术指标共振）`,
		attribution: "技术分析聚合",
	},
	"zh-TW": {
		above: (p, a, b) => `在 ${p} 之上看漲，目標依序為 ${a} 和 ${b}。`,
		below: (p, a, b) => `在 ${p} 之下看跌，目標依序為 ${a} 和 ${b}。`,
		alternativeDown: (p, a, b) => `若有效跌破 ${p}，則轉為看跌，下看 ${a} 和 ${b}。`,
		alternativeUp: (p, a, b) => `若有效突破 ${p}，則轉為看漲，上看 ${a} 和 ${b}。`,
		alignment: (r) => `（${r} 個週期的技術指標一致）`,
		attribution: "技術分析彙整",
	},
	"ja-JP": {
		above: (p, a, b) => `${p}より上では強気。目標は順に${a}、${b}。`,
		below: (p, a, b) => `${p}より下では弱気。目標は順に${a}、${b}。`,
		alternativeDown: (p, a, b) => `${p}を下抜けた場合は下落を見込み、目標は${a}、${b}。`,
		alternativeUp: (p, a, b) => `${p}を上抜けた場合は上昇を見込み、目標は${a}、${b}。`,
		alignment: (r) => `（時間軸の一致率 ${r}）`,
		attribution: "テクニカル分析",
	},
	"id-ID": {
		above: (p, a, b) => `Tren naik di atas ${p} dengan target ${a} dan ${b}.`,
		below: (p, a, b) => `Tren turun di bawah ${p} dengan target ${a} dan ${b}.`,
		alternativeDown: (p, a, b) =>
			`Jika harga menembus ke bawah ${p}, target penurunan adalah ${a} dan ${b}.`,
		alternativeUp: (p, a, b) =>
			`Jika harga menembus ke atas ${p}, target kenaikan adalah ${a} dan ${b}.`,
		alignment: (r) => ` (${r} kerangka waktu selaras)`,
		attribution: "Analisis teknikal",
	},
	"ms-MY": {
		above: (p, a, b) => `Trend menaik di atas ${p} dengan sasaran ${a} dan ${b}.`,
		below: (p, a, b) => `Trend menurun di bawah ${p} dengan sasaran ${a} dan ${b}.`,
		alternativeDown: (p, a, b) =>
			`Jika harga jatuh di bawah ${p}, sasaran penurunan ialah ${a} dan ${b}.`,
		alternativeUp: (p, a, b) =>
			`Jika harga melepasi ${p}, sasaran kenaikan ialah ${a} dan ${b}.`,
		alignment: (r) => ` (${r} rangka masa sepadan)`,
		attribution: "Analisis teknikal",
	},
	"th-TH": {
		above: (p, a, b) => `แนวโน้มขาขึ้นเหนือ ${p} เป้าหมายที่ ${a} และ ${b}`,
		below: (p, a, b) => `แนวโน้มขาลงต่ำกว่า ${p} เป้าหมายที่ ${a} และ ${b}`,
		alternativeDown: (p, a, b) => `หากราคาลงต่ำกว่า ${p} เป้าหมายขาลงอยู่ที่ ${a} และ ${b}`,
		alternativeUp: (p, a, b) => `หากราคาทะลุ ${p} เป้าหมายขาขึ้นอยู่ที่ ${a} และ ${b}`,
		alignment: (r) => ` (สอดคล้องกัน ${r} กรอบเวลา)`,
		attribution: "การวิเคราะห์ทางเทคนิค",
	},
	"vi-VN": {
		above: (p, a, b) => `Xu hướng tăng trên ${p}, mục tiêu lần lượt là ${a} và ${b}.`,
		below: (p, a, b) => `Xu hướng giảm dưới ${p}, mục tiêu lần lượt là ${a} và ${b}.`,
		alternativeDown: (p, a, b) =>
			`Nếu giá giảm xuống dưới ${p}, mục tiêu giảm là ${a} và ${b}.`,
		alternativeUp: (p, a, b) => `Nếu giá vượt ${p}, mục tiêu tăng là ${a} và ${b}.`,
		alignment: (r) => ` (${r} khung thời gian đồng thuận)`,
		attribution: "Phân tích kỹ thuật",
	},
};
