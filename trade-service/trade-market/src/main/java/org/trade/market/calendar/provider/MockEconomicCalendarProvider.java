package org.trade.market.calendar.provider;

import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.trade.market.calendar.dto.EconomicCalendarQuery;
import org.trade.market.calendar.vo.EconomicCalendarDetailVO;
import org.trade.market.calendar.vo.EconomicCalendarEventVO;
import org.trade.market.calendar.vo.EconomicCalendarHistoryPointVO;

import java.text.DecimalFormat;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Built-in realistic fallback / demo economic calendar provider.
 * Used when {@code market.economic-calendar.provider=mock} or when FXStreet credentials
 * are not configured yet and {@code fallbackToMock=true}.
 */
@Component
public class MockEconomicCalendarProvider implements EconomicCalendarProvider {

	public static final String CODE = "mock";

	private static final DateTimeFormatter ISO_UTC = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss'Z'")
		.withZone(ZoneOffset.UTC);

	private record EventTemplate(
		String eventId,
		int hourUtc,
		int minuteUtc,
		String countryCode,
		String currencyCode,
		int impact,
		String eventType,
		String nameZh,
		String periodZh,
		String nameEn,
		String periodEn,
		String unit,
		double baseActual,
		double baseForecast,
		double basePrevious,
		boolean hasValues,
		boolean forcePositiveSign,
		String sourceZh,
		String sourceEn,
		String descZh,
		String descEn
	) {}

	private static final List<EventTemplate> DAILY_TEMPLATES = List.of(
		new EventTemplate(
			"us-atlanta-fed-gdpnow", 16, 0, "US", "USD", 2, "economic",
			"亚特兰大联储GDPNow", "四季度",
			"Atlanta Fed GDPNow", "Q4",
			"%", 1.5, 1.5, 1.6, true, true,
			"亚特兰大联邦储备银行", "Federal Reserve Bank of Atlanta",
			"亚特兰大联储 GDPNow 模型根据已发布的美国宏观经济数据，对当前季度美国实际 GDP 年化季率增长进行实时动态追踪估算。该指标虽非官方预测，但因更新高频且贴近实时经济动能，常被市场用作研判美国增长趋势和美联储政策空间的重要参考。",
			"The Atlanta Fed GDPNow model provides a running real-time estimate of US quarterly real GDP growth based on incoming macroeconomic releases. While not an official forecast, markets monitor it closely for shifts in growth momentum."
		),
		new EventTemplate(
			"us-17w-bill-auction", 16, 30, "US", "USD", 1, "economic",
			"17周票据拍卖", null,
			"17-Week Bill Auction", null,
			"%", 4.335, 4.32, 4.315, true, true,
			"美国财政部", "U.S. Department of the Treasury",
			"美国财政部发行的 17 周短期国库券中标收益率。收益率变动反映市场对短期利率路径、流动性状况及美元无风险收益水平的即时定价。",
			"Auction high yield for 17-week U.S. Treasury bills. Yield movements reflect short-term rate expectations and money market liquidity."
		),
		new EventTemplate(
			"ea-ecb-elderson-speech", 18, 0, "EA", "EUR", 1, "economic",
			"欧洲央行埃尔德森讲话", null,
			"ECB's Elderson Speech", null,
			"", 0, 0, 0, false, false,
			"欧洲中央银行", "European Central Bank",
			"欧洲央行执行委员会成员弗兰克·埃尔德森（Frank Elderson）发表公开讲话。市场重点关注其对欧元区通胀走势、利率立场及金融监管政策的最新措辞，鹰派表态通常利好欧元，鸽派表态则可能承压欧元。",
			"Public remarks by ECB Executive Board member Frank Elderson. Traders watch for signals on Eurozone inflation, monetary policy stance, and banking supervision."
		),
		new EventTemplate(
			"us-fed-rate-decision", 19, 0, "US", "USD", 3, "economic",
			"美国联邦利率决议", null,
			"Fed Interest Rate Decision", null,
			"%", 4.25, 4.25, 4.0, true, true,
			"美联储 FOMC", "Federal Reserve (FOMC)",
			"联邦公开市场委员会（FOMC）公布的联邦基金利率目标区间决议。作为全球金融市场最具影响力的宏观事件之一，利率超预期上调通常推升美元与美债收益率，而降息或鸽派指引往往利好黄金与风险资产。",
			"The Federal Open Market Committee (FOMC) announces its benchmark federal funds rate target. Higher-than-expected rates generally strengthen the USD, whereas cuts or dovish guidance tend to support gold and equities."
		),
		new EventTemplate(
			"us-fomc-statement", 19, 0, "US", "USD", 3, "economic",
			"联邦公开市场委员会声明", null,
			"FOMC Monetary Policy Statement", null,
			"", 0, 0, 0, false, false,
			"美联储 FOMC", "Federal Reserve (FOMC)",
			"美联储随利率决议同步发布的官方货币政策声明，阐述委员会对美国就业、通胀与经济增长的最新评估，以及未来利率路径的前瞻性指引。",
			"Official policy statement released alongside the FOMC rate decision detailing the committee's assessment of inflation, employment, and forward guidance."
		),
		new EventTemplate(
			"cn-cpi-yoy", 1, 30, "CN", "CNY", 3, "economic",
			"居民消费价格指数年率", "11月",
			"CPI YoY", "Nov",
			"%", 0.6, 0.5, 0.3, true, true,
			"中国国家统计局", "National Bureau of Statistics of China",
			"衡量中国居民日常消费商品与服务价格水平的年度变化，是评估内需修复和央行货币政策空间的核心通胀指标。",
			"Measures the annual change in the price of consumer goods and services in China, serving as a key gauge of domestic demand and PBOC policy room."
		),
		new EventTemplate(
			"jp-machinery-orders", 23, 50, "JP", "JPY", 2, "economic",
			"核心机械订单月率", "10月",
			"Core Machinery Orders MoM", "Oct",
			"%", 1.2, 0.8, -0.7, true, true,
			"日本内阁府", "Cabinet Office of Japan",
			"衡量日本民间核心机械设备新订单金额的月度变化，被视为未来 6 至 9 个月日本企业资本支出的重要先行指标。",
			"Tracks monthly changes in private-sector machinery orders in Japan, widely viewed as a leading indicator for business capital expenditure."
		),
		new EventTemplate(
			"au-employment-change", 0, 30, "AU", "AUD", 3, "economic",
			"季调后就业人口变动", "11月",
			"Employment Change", "Nov",
			"K", 28.4, 25.0, 15.9, true, true,
			"澳大利亚统计局", "Australian Bureau of Statistics",
			"衡量澳大利亚月度净新增就业人数，直接反映劳动力市场松紧度并影响澳洲联储（RBA）利率决策。",
			"Measures monthly net job creation in Australia, a key input for Reserve Bank of Australia (RBA) policy decisions."
		),
		new EventTemplate(
			"de-ifo-business-climate", 8, 0, "DE", "EUR", 2, "economic",
			"IFO商业景气指数", "12月",
			"IFO Business Climate", "Dec",
			"", 86.4, 85.8, 85.7, true, false,
			"德国 IFO 经济研究所", "Ifo Institute",
			"基于约 9,000 家德国制造业、建筑业、批发及零售企业调研编制的景气综合指数，是欧洲最大经济体的关键先行风向标。",
			"Composite business sentiment survey of roughly 9,000 German firms across manufacturing, construction, wholesale, and retail."
		),
		new EventTemplate(
			"ch-snb-rate-decision", 8, 30, "CH", "CHF", 3, "economic",
			"瑞士央行利率决定", null,
			"SNB Interest Rate Decision", null,
			"%", 0.0, 0.0, 0.0, true, false,
			"瑞士国家银行", "Swiss National Bank",
			"瑞士国家银行（SNB）季度货币政策评估后公布的政策利率决议。瑞士法郎作为传统避险货币，对央行利率调整及汇率干预态度极为敏感。",
			"Quarterly policy rate announcement by the Swiss National Bank (SNB). The Swiss franc reacts sharply to rate surprises and FX intervention commentary."
		),
		new EventTemplate(
			"ch-snb-press-conference", 9, 0, "CH", "CHF", 2, "economic",
			"瑞士国家银行新闻发布会", null,
			"SNB Press Conference", null,
			"", 0, 0, 0, false, false,
			"瑞士国家银行", "Swiss National Bank",
			"瑞士央行行长就最新利率决议、瑞士通胀预测及瑞郎汇率走势举行新闻发布会并回答记者提问。",
			"Post-decision press conference hosted by the SNB Governing Board covering inflation projections and monetary policy outlook."
		),
		new EventTemplate(
			"za-mining-production-mom", 9, 30, "ZA", "ZAR", 1, "economic",
			"采矿业生产指数月率", "10月",
			"Mining Production MoM", "Oct",
			"%", 2.1, 2.4, 2.8, true, true,
			"南非统计局", "Statistics South Africa",
			"反映南非采矿行业产出的月度环比变化，对大宗商品出口与兰特汇率具有一定指引作用。",
			"Monthly percentage change in South African mining output, monitored for commodity supply trends and ZAR sentiment."
		),
		new EventTemplate(
			"za-gold-production-yoy", 9, 30, "ZA", "ZAR", 1, "economic",
			"黄金产量年率", "10月",
			"Gold Production YoY", "Oct",
			"%", -13.0, -3.0, -7.5, true, true,
			"南非统计局", "Statistics South Africa",
			"衡量南非黄金矿产量的同比增减，反映南非贵金属矿业开采景气度。",
			"Year-over-year change in South African gold output."
		),
		new EventTemplate(
			"za-mining-production-yoy", 9, 30, "ZA", "ZAR", 1, "economic",
			"采矿业生产指数年率", "10月",
			"Mining Production YoY", "Oct",
			"%", -7.3, -15.0, -10.7, true, true,
			"南非统计局", "Statistics South Africa",
			"衡量南非采矿业总产出的同比变化，涵盖黄金、铂族金属、铁矿石及煤炭等核心矿产。",
			"Annual percentage change in total South African mining output across gold, PGMs, iron ore, and coal."
		),
		new EventTemplate(
			"gb-2030-gilt-auction", 10, 0, "GB", "GBP", 1, "economic",
			"2030年英国国债拍卖", null,
			"2030 UK Gilt Auction", null,
			"%", 4.91, 4.94, 4.945, true, true,
			"英国债务管理办公室", "UK Debt Management Office",
			"英国政府发行的 2030 年期国债拍卖平均收益率，反映市场对英国财政前景与英格兰银行利率路径的定价。",
			"Average yield on newly auctioned 2030 UK Gilts, signaling investor demand for UK sovereign debt."
		),
		new EventTemplate(
			"za-manufacturing-yoy", 11, 0, "ZA", "ZAR", 2, "economic",
			"制造业生产指数年率", "10月",
			"Manufacturing Production YoY", "Oct",
			"%", -2.4, -2.7, -3.5, true, true,
			"南非统计局", "Statistics South Africa",
			"衡量南非制造业总产出的年度变化，是观察南非工业部门复苏进程的重要指标。",
			"Year-over-year change in South African manufacturing sector output."
		),
		new EventTemplate(
			"fr-cpi-final-yoy", 7, 45, "FR", "EUR", 2, "economic",
			"法国CPI年率终值", "11月",
			"France CPI YoY Final", "Nov",
			"%", 1.7, 1.7, 1.6, true, true,
			"法国国家统计局 INSEE", "INSEE France",
			"衡量法国消费品和服务价格的年度通胀终值，作为欧元区第二大经济体的重要通胀分项。",
			"Final annual Consumer Price Index reading for France, a major component of Eurozone inflation."
		),
		new EventTemplate(
			"us-initial-jobless-claims", 13, 30, "US", "USD", 3, "economic",
			"初请失业金人数", "12月/05",
			"Initial Jobless Claims", "Dec/05",
			"K", 194, 191, 181, true, false,
			"美国劳工部", "U.S. Department of Labor",
			"统计美国上周首次申请失业救济金的人数，每周公布一次，是反映美国就业市场边际变化最及时的先行指标之一。",
			"Weekly count of individuals filing for unemployment insurance for the first time in the United States."
		),
		new EventTemplate(
			"us-core-cpi-yoy", 13, 30, "US", "USD", 3, "economic",
			"核心通胀率年率", "11月",
			"Core Inflation Rate YoY", "Nov",
			"%", 3.3, 3.3, 3.3, true, true,
			"美国劳工统计局", "U.S. Bureau of Labor Statistics",
			"剔除波动较大的食品和能源价格后的美国消费者物价指数同比增速，是美联储评估潜在通胀趋势的核心依据。",
			"Annual change in consumer prices excluding volatile food and energy components; a primary inflation benchmark for the Federal Reserve."
		),
		new EventTemplate(
			"us-cpi-yoy", 13, 30, "US", "USD", 3, "economic",
			"通胀率年率", "11月",
			"Inflation Rate YoY", "Nov",
			"%", 2.7, 2.7, 2.6, true, true,
			"美国劳工统计局", "U.S. Bureau of Labor Statistics",
			"衡量美国居民一篮子消费商品和服务价格的年度涨幅。高于预期通常强化加息或维持高利率预期，利好美元。",
			"Headline annual Consumer Price Index growth in the United States. Above-consensus readings typically boost USD yields."
		),
		new EventTemplate(
			"ca-building-permits-mom", 13, 30, "CA", "CAD", 1, "economic",
			"营建许可月率", "10月",
			"Building Permits MoM", "Oct",
			"%", 1.8, 1.5, 11.5, true, true,
			"加拿大统计局", "Statistics Canada",
			"衡量加拿大新获批建筑许可总价值的月度环比变化，体现房地产建设活动与内需景气度。",
			"Monthly percentage change in the total value of new construction permits issued in Canada."
		),
		new EventTemplate(
			"mx-industrial-production-yoy", 12, 0, "MX", "MXN", 1, "economic",
			"工业产出年率", "10月",
			"Industrial Production YoY", "Oct",
			"%", 0.9, 1.1, 0.5, true, true,
			"墨西哥国家统计局 INEGI", "INEGI Mexico",
			"衡量墨西哥采矿、公用事业、建筑及制造业总产出的同比增速。",
			"Annual change in output across Mexican mining, utilities, construction, and manufacturing."
		),
		new EventTemplate(
			"nz-business-pmi", 21, 30, "NZ", "NZD", 2, "economic",
			"商业NZ制造业PMI", "11月",
			"BusinessNZ Manufacturing PMI", "Nov",
			"", 49.6, 48.9, 45.8, true, false,
			"BusinessNZ", "BusinessNZ",
			"衡量新西兰制造业扩张或收缩程度的扩散指数，50 为荣枯分界线。",
			"Diffusion index gauging expansion or contraction in New Zealand's manufacturing sector (50 = neutral)."
		),
		new EventTemplate(
			"jp-market-holiday", 0, 0, "JP", "JPY", 1, "holiday",
			"东京证券交易所节假日休市", null,
			"Tokyo Stock Exchange Bank Holiday", null,
			"", 0, 0, 0, false, false,
			"日本交易所集团", "Japan Exchange Group",
			"受法定公众假期影响，日本主要金融及债券市场当日休市，亚洲时段日元及日经相关品种流动性可能偏低。",
			"Japanese financial markets are closed for a national bank holiday; liquidity in JPY crosses may be thinner during the Asian session."
		)
	);

	private static final Map<String, String> COUNTRY_NAMES_ZH = Map.ofEntries(
		Map.entry("US", "美国"),
		Map.entry("EA", "欧元区"),
		Map.entry("CN", "中国"),
		Map.entry("CA", "加拿大"),
		Map.entry("ZA", "南非"),
		Map.entry("MX", "墨西哥"),
		Map.entry("DE", "德国"),
		Map.entry("NZ", "新西兰"),
		Map.entry("JP", "日本"),
		Map.entry("FR", "法国"),
		Map.entry("AU", "澳大利亚"),
		Map.entry("CH", "瑞士"),
		Map.entry("GB", "英国")
	);

	private static final Map<String, String> COUNTRY_NAMES_EN = Map.ofEntries(
		Map.entry("US", "United States"),
		Map.entry("EA", "Euro Area"),
		Map.entry("CN", "China"),
		Map.entry("CA", "Canada"),
		Map.entry("ZA", "South Africa"),
		Map.entry("MX", "Mexico"),
		Map.entry("DE", "Germany"),
		Map.entry("NZ", "New Zealand"),
		Map.entry("JP", "Japan"),
		Map.entry("FR", "France"),
		Map.entry("AU", "Australia"),
		Map.entry("CH", "Switzerland"),
		Map.entry("GB", "United Kingdom")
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
	public List<EconomicCalendarEventVO> fetchEvents(EconomicCalendarQuery query) {
		Instant now = Instant.now();
		Instant from = parseInstant(query.getFromUtc(), now.minus(Duration.ofHours(16)));
		Instant to = parseInstant(query.getToUtc(), now.plus(Duration.ofHours(24)));
		if (to.isBefore(from)) {
			Instant tmp = from;
			from = to;
			to = tmp;
		}
		// Cap span to 62 days to avoid generating excessive demo rows
		if (Duration.between(from, to).toDays() > 62) {
			to = from.plus(Duration.ofDays(62));
		}

		boolean isZh = isChinese(query.getLang());
		LocalDate startDate = from.atZone(ZoneOffset.UTC).toLocalDate().minusDays(1);
		LocalDate endDate = to.atZone(ZoneOffset.UTC).toLocalDate().plusDays(1);
		long nowMs = now.toEpochMilli();

		List<EconomicCalendarEventVO> result = new ArrayList<>();
		for (LocalDate day = startDate; !day.isAfter(endDate); day = day.plusDays(1)) {
			DayOfWeek dow = day.getDayOfWeek();
			if (dow == DayOfWeek.SATURDAY || dow == DayOfWeek.SUNDAY) {
				continue;
			}
			int daySeed = day.getDayOfYear() + day.getYear() * 31;
			for (int idx = 0; idx < DAILY_TEMPLATES.size(); idx++) {
				EventTemplate tpl = DAILY_TEMPLATES.get(idx);
				// Spread non-today days realistically while keeping full set on current day
				boolean isTodayOrNeighbor = Math.abs(Duration.between(day.atStartOfDay(ZoneOffset.UTC).toInstant(), now).toHours()) <= 36;
				if (!isTodayOrNeighbor && "holiday".equals(tpl.eventType()) && (day.getDayOfMonth() % 11 != 0)) {
					continue;
				}
				if (!isTodayOrNeighbor && (daySeed + idx) % 3 == 0 && tpl.impact() == 1) {
					continue;
				}
				if (isTodayOrNeighbor && "holiday".equals(tpl.eventType()) && !day.equals(now.atZone(ZoneOffset.UTC).toLocalDate())) {
					continue;
				}

				Instant eventInstant = day.atTime(tpl.hourUtc(), tpl.minuteUtc()).toInstant(ZoneOffset.UTC);
				if (eventInstant.isBefore(from) || eventInstant.isAfter(to)) {
					continue;
				}

				long ts = eventInstant.toEpochMilli();
				boolean released = ts <= nowMs;
				double drift = computeDeterministicDrift(daySeed + idx * 17, tpl.baseForecast());

				Double forecastNum = tpl.hasValues() ? roundValue(tpl.baseForecast() + drift * 0.4, tpl.unit()) : null;
				Double previousNum = tpl.hasValues() ? roundValue(tpl.basePrevious() + drift * 0.25, tpl.unit()) : null;
				Double actualNum = (tpl.hasValues() && released)
					? roundValue(tpl.baseActual() + drift * 0.6, tpl.unit())
					: null;

				// Keep prototype-exact values on the current day for visual fidelity
				if (isTodayOrNeighbor && tpl.hasValues()) {
					forecastNum = tpl.baseForecast();
					previousNum = tpl.basePrevious();
					actualNum = released ? tpl.baseActual() : null;
					// Prototype shows some items with "-" forecast (e.g. GDPNow, 17W Bill Auction, UK Gilt Auction)
					if ("us-atlanta-fed-gdpnow".equals(tpl.eventId())
						|| "us-17w-bill-auction".equals(tpl.eventId())
						|| "gb-2030-gilt-auction".equals(tpl.eventId())) {
						forecastNum = null;
					}
				}

				String eventDateId = tpl.eventId() + "_" + day;
				result.add(EconomicCalendarEventVO.builder()
					.id(eventDateId)
					.eventId(tpl.eventId())
					.name(isZh ? tpl.nameZh() : tpl.nameEn())
					.period(isZh ? tpl.periodZh() : tpl.periodEn())
					.countryCode(tpl.countryCode())
					.countryName(isZh
						? COUNTRY_NAMES_ZH.getOrDefault(tpl.countryCode(), tpl.countryCode())
						: COUNTRY_NAMES_EN.getOrDefault(tpl.countryCode(), tpl.countryCode()))
					.currencyCode(tpl.currencyCode())
					.dateUtc(ISO_UTC.format(eventInstant))
					.timestamp(ts)
					.impact(tpl.impact())
					.eventType(tpl.eventType())
					.actual(formatNumber(actualNum, tpl.unit(), tpl.forcePositiveSign()))
					.forecast(formatNumber(forecastNum, tpl.unit(), tpl.forcePositiveSign()))
					.previous(formatNumber(previousNum, tpl.unit(), tpl.forcePositiveSign()))
					.actualNum(actualNum)
					.forecastNum(forecastNum)
					.previousNum(previousNum)
					.unit(tpl.unit())
					.description(isZh ? tpl.descZh() : tpl.descEn())
					.source(isZh ? tpl.sourceZh() : tpl.sourceEn())
					.hasHistory(!"holiday".equals(tpl.eventType()))
					.build());
			}
		}

		result.sort(Comparator.comparingLong(EconomicCalendarEventVO::getTimestamp)
			.thenComparing(EconomicCalendarEventVO::getId));
		return result;
	}

	@Override
	public EconomicCalendarDetailVO fetchEventDetail(String eventId, String eventDateId, String lang) {
		boolean isZh = isChinese(lang);
		EventTemplate tpl = DAILY_TEMPLATES.stream()
			.filter(t -> t.eventId().equalsIgnoreCase(eventId))
			.findFirst()
			.orElse(DAILY_TEMPLATES.get(0));

		LocalDate anchorDate = extractDateFromOccurrenceId(eventDateId);
		Instant anchorInstant = anchorDate.atTime(tpl.hourUtc(), tpl.minuteUtc()).toInstant(ZoneOffset.UTC);

		List<EconomicCalendarHistoryPointVO> history = new ArrayList<>();
		if (tpl.hasValues()) {
			// Generate ~4.5 years of multi-year history (2022..anchorDate) so the interactive
			// timeline slider & adaptive year/month zoom behave like live multi-year FXStreet series.
			int totalPoints = 28;
			int seed = Math.abs(tpl.eventId().hashCode());
			boolean rateLike = tpl.eventId().contains("rate") || tpl.eventId().contains("auction") || tpl.eventId().contains("pmi") || tpl.eventId().contains("ifo");
			for (int i = totalPoints - 1; i >= 0; i--) {
				LocalDate pointDate = anchorDate.minusMonths(i * 2L);
				Instant ptInstant = pointDate.atTime(tpl.hourUtc(), tpl.minuteUtc()).toInstant(ZoneOffset.UTC);
				double amp = rateLike
					? Math.max(0.45, Math.abs(tpl.baseActual()) * 0.22)
					: Math.max(2.6, Math.abs(tpl.baseActual()) * 0.72);
				double wave = Math.sin((totalPoints - i) * 0.68 + (seed % 7)) * amp
					+ Math.cos((totalPoints - i) * 0.31 + (seed % 5)) * (amp * 0.45);
				double fcWave = Math.cos((totalPoints - i) * 0.61 + (seed % 9)) * (amp * 0.68);

				Double actualVal = i == 0 ? tpl.baseActual() : roundValue(tpl.baseActual() + wave, tpl.unit());
				Double forecastVal = (i == 0 && "us-atlanta-fed-gdpnow".equals(tpl.eventId()))
					? null
					: roundValue(tpl.baseForecast() + fcWave, tpl.unit());
				Double previousVal = roundValue(tpl.basePrevious() + wave * 0.55, tpl.unit());

				history.add(EconomicCalendarHistoryPointVO.builder()
					.id(tpl.eventId() + "_" + pointDate)
					.dateUtc(ISO_UTC.format(ptInstant))
					.timestamp(ptInstant.toEpochMilli())
					.actual(actualVal)
					.forecast(forecastVal)
					.previous(previousVal)
					.displayActual(formatNumber(actualVal, tpl.unit(), tpl.forcePositiveSign()))
					.displayForecast(formatNumber(forecastVal, tpl.unit(), tpl.forcePositiveSign()))
					.displayPrevious(formatNumber(previousVal, tpl.unit(), tpl.forcePositiveSign()))
					.unit(tpl.unit())
					.period(isZh ? tpl.periodZh() : tpl.periodEn())
					.build());
			}
		}

		EconomicCalendarEventVO eventVO = EconomicCalendarEventVO.builder()
			.id(StringUtils.hasText(eventDateId) ? eventDateId : tpl.eventId() + "_" + anchorDate)
			.eventId(tpl.eventId())
			.name(isZh ? tpl.nameZh() : tpl.nameEn())
			.period(isZh ? tpl.periodZh() : tpl.periodEn())
			.countryCode(tpl.countryCode())
			.countryName(isZh
				? COUNTRY_NAMES_ZH.getOrDefault(tpl.countryCode(), tpl.countryCode())
				: COUNTRY_NAMES_EN.getOrDefault(tpl.countryCode(), tpl.countryCode()))
			.currencyCode(tpl.currencyCode())
			.dateUtc(ISO_UTC.format(anchorInstant))
			.timestamp(anchorInstant.toEpochMilli())
			.impact(tpl.impact())
			.eventType(tpl.eventType())
			.actual(tpl.hasValues() ? formatNumber(tpl.baseActual(), tpl.unit(), tpl.forcePositiveSign()) : null)
			.forecast(tpl.hasValues() ? formatNumber(tpl.baseForecast(), tpl.unit(), tpl.forcePositiveSign()) : null)
			.previous(tpl.hasValues() ? formatNumber(tpl.basePrevious(), tpl.unit(), tpl.forcePositiveSign()) : null)
			.actualNum(tpl.hasValues() ? tpl.baseActual() : null)
			.forecastNum(tpl.hasValues() ? tpl.baseForecast() : null)
			.previousNum(tpl.hasValues() ? tpl.basePrevious() : null)
			.unit(tpl.unit())
			.description(isZh ? tpl.descZh() : tpl.descEn())
			.source(isZh ? tpl.sourceZh() : tpl.sourceEn())
			.hasHistory(tpl.hasValues())
			.build();

		return EconomicCalendarDetailVO.builder()
			.provider(CODE)
			.fallback(true)
			.event(eventVO)
			.description(isZh ? tpl.descZh() : tpl.descEn())
			.source(isZh ? tpl.sourceZh() : tpl.sourceEn())
			.unit(tpl.unit())
			.history(history)
			.build();
	}

	private static LocalDate extractDateFromOccurrenceId(String eventDateId) {
		if (StringUtils.hasText(eventDateId) && eventDateId.contains("_")) {
			String suffix = eventDateId.substring(eventDateId.lastIndexOf('_') + 1);
			try {
				return LocalDate.parse(suffix);
			} catch (Exception ignored) {
			}
		}
		return LocalDate.now(ZoneOffset.UTC);
	}

	private static Instant parseInstant(String raw, Instant fallback) {
		if (!StringUtils.hasText(raw)) {
			return fallback;
		}
		try {
			return Instant.parse(raw.trim());
		} catch (Exception ignored) {
		}
		try {
			return OffsetDateTime.parse(raw.trim()).toInstant();
		} catch (Exception ignored) {
		}
		return fallback;
	}

	private static boolean isChinese(String lang) {
		return !StringUtils.hasText(lang) || lang.toLowerCase(Locale.ROOT).startsWith("zh");
	}

	private static double computeDeterministicDrift(int seed, double base) {
		double scale = Math.max(0.2, Math.abs(base) * 0.08);
		return Math.sin(seed * 1.37) * scale;
	}

	private static double roundValue(double value, String unit) {
		double factor = "K".equals(unit) ? 10.0 : 1000.0;
		return Math.round(value * factor) / factor;
	}

	private static String formatNumber(Double value, String unit, boolean forcePositiveSign) {
		if (value == null) {
			return null;
		}
		DecimalFormat df = "K".equals(unit) ? new DecimalFormat("0.#") : new DecimalFormat("0.###");
		String formatted = df.format(value);
		String prefix = (forcePositiveSign && value > 0) ? "+" : "";
		return prefix + formatted + (unit != null ? unit : "");
	}
}
