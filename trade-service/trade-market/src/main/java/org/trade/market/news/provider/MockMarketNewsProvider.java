package org.trade.market.news.provider;

import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.trade.market.news.dto.MarketNewsQuery;
import org.trade.market.news.vo.MarketNewsItemVO;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Built-in realistic market news fallback provider matching the prototype FXStreet feed.
 */
@Component
public class MockMarketNewsProvider implements MarketNewsProvider {

	public static final String CODE = "mock";

	private static final DateTimeFormatter ISO_UTC = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss'Z'")
		.withZone(ZoneOffset.UTC);

	private record NewsTemplate(
		String id,
		int minutesAgo,
		String authorZh,
		String authorEn,
		String titleZh,
		String titleEn,
		String summaryZh,
		String summaryEn,
		String contentZh,
		String contentEn,
		List<String> tagsZh,
		List<String> tagsEn,
		List<String> tagCodes,
		String coverVariant,
		boolean breaking
	) {}

	private static final List<NewsTemplate> TEMPLATES = List.of(
		new NewsTemplate(
			"fxs-news-001", 8,
			"FXStreet洞察团队", "FXStreet Insights Team",
			"土耳其里拉：反应式紧缩政策难以提供持久支撑 - 德国商业银行",
			"Turkish Lira: Reactive tightening unlikely to provide lasting support - Commerzbank",
			"德国商业银行（Commerzbank）分析师塔莎·戈斯（Tatha Ghose）预计，土耳其共和国中央银行（CBRT）将把政策利率维持在36.0%，并将有效融资利率维持在39.0%。该分析师认为，在土耳其里拉（TRY）承压后采取反应式紧缩政策，不太可能带来可持续的货币稳定，而恢复回购拍卖可能相当于实际上的货币宽松。",
			"Commerzbank analyst Tatha Ghose expects the Central Bank of the Republic of Turkey (CBRT) to keep its policy rate at 36.0% while holding effective funding near 39.0%. Reactive tightening after Lira weakness is unlikely to deliver lasting FX stability.",
			"德国商业银行（Commerzbank）外汇策略师塔莎·戈斯（Tatha Ghose）在最新研报中指出，尽管土耳其共和国中央银行（CBRT）近期通过流动性收紧将有效融资利率抬升至39.0%附近，但基准一周回购利率预计仍维持在36.0%不变。\n\n报告强调，每当土耳其里拉（TRY）出现快速贬值后才采取被动式收紧措施，难以在市场中建立持久的通胀锚定预期。一旦央行在短期波动缓和后恢复常规回购拍卖，其效果可能等同于变相宽松，令美元/土耳其里拉继续面临上行压力。\n\n交易员目前正密切关注央行声明中对流动性管理框架及核心服务通胀黏性的表述。",
			"Commerzbank FX strategist Tatha Ghose notes that while the CBRT lifted effective funding rates toward 39.0% via liquidity operations, the benchmark one-week repo rate is expected to remain at 36.0%.\n\nReactive tightening deployed only after TRY depreciation struggles to build lasting disinflation credibility, and resuming regular repo auctions could be interpreted by markets as de facto easing.",
			List.of("美元/土耳其里拉", "土耳其", "银行", "利率", "CBRT"),
			List.of("USD/TRY", "Turkey", "Banks", "Interest Rates", "CBRT"),
			List.of("USDTRY", "DXY"),
			"coins", false
		),
		new NewsTemplate(
			"fxs-news-002", 14,
			"Sagar Dua", "Sagar Dua",
			"瑞士央行施莱格尔：准备采取政策行动以确保物价稳定",
			"SNB's Schlegel: Prepared to take policy action to ensure price stability",
			"瑞士央行（SNB）主席马丁·施莱格尔在12月货币政策评估后的新闻发布会上发表讲话，解释将利率维持在0%不变的原因。",
			"Swiss National Bank (SNB) Chairman Martin Schlegel addressed the press following the December monetary policy assessment, explaining the rationale for keeping the policy rate unchanged at 0%.",
			"瑞士国家银行（SNB）主席马丁·施莱格尔（Martin Schlegel）在新闻发布会上表示，当前瑞士通胀压力整体温和，维持0%的基准利率有助于在物价稳定与经济增长之间保持平衡。\n\n施莱格尔重申，瑞郎汇率走势仍是货币政策评估中的关键变量，若有必要，瑞士央行仍随时准备在外汇市场保持活跃，以确保中期通胀维持在0%至2%的目标区间内。\n\n讲话期间，欧元/瑞郎与美元/瑞郎整体维持窄幅震荡。",
			"SNB Chairman Martin Schlegel stated at the post-decision press conference that Swiss inflation pressures remain subdued and keeping the benchmark rate at 0% balances price stability with growth.\n\nHe reiterated that the SNB remains ready to intervene in FX markets if necessary to keep medium-term inflation inside the 0%–2% target range.",
			List.of("瑞士央行"),
			List.of("SNB"),
			List.of("USDCHF", "EURUSD"),
			"speaker", false
		),
		new NewsTemplate(
			"fxs-news-003", 22,
			"Sagar Dua", "Sagar Dua",
			"瑞士央行Tschudin：增长势头依然稳健",
			"SNB's Tschudin: Growth momentum remains resilient",
			"瑞士央行理事会成员 Petra Tschudin 表示，尽管外部贸易环境存在不确定性，瑞士服务业与国内消费仍为经济提供稳健支撑。",
			"SNB Governing Board member Petra Tschudin noted that despite external trade headwinds, Swiss services activity and domestic demand continue to underpin resilient economic growth.",
			"瑞士国家银行理事会成员 Petra Tschudin 在政策发布会问答环节指出，虽然欧洲主要贸易伙伴的制造业仍偏疲软，但瑞士劳动力市场保持紧俏，居民消费与高附加值出口部门展现出较强韧性。\n\n她补充称，央行将继续逐季评估全球关税动向和金融环境变化对瑞士出口企业的传导效应。",
			"SNB Governing Board member Petra Tschudin remarked during the Q&A session that Switzerland's tight labor market, household consumption, and high-value export sectors continue to cushion external manufacturing softness.",
			List.of("瑞士央行", "宏观经济"),
			List.of("SNB", "Macroeconomics"),
			List.of("USDCHF"),
			"speaker", false
		),
		new NewsTemplate(
			"fxs-news-004", 49,
			"Sagar Dua", "Sagar Dua",
			"瑞士国家银行将利率维持在0%不变",
			"Swiss National Bank leaves policy rate unchanged at 0%",
			"瑞士央行（SNB）在周四的12月货币政策会议上将关键政策利率维持在0%不变，符合金融市场预期。",
			"The Swiss National Bank (SNB) kept its key policy rate unchanged at 0% at Thursday's December monetary policy meeting, matching consensus market expectations.",
			"瑞士国家银行（SNB）宣布将基准政策利率维持在0%不变，与此前接受调查的绝大多数经济学家预期一致。\n\n央行同时小幅下调了明年上半年通胀路径预期，指出瑞郎坚挺和能源价格回落抑制了进口通胀。决议公布后，瑞郎短线波动有限，市场焦点转向随后的新闻发布会。",
			"The SNB maintained its benchmark rate at 0%, in line with the broad market consensus.\n\nUpdated projections trimmed near-term inflation expectations slightly due to Swiss franc strength and softer energy prices.",
			List.of("瑞士央行"),
			List.of("SNB"),
			List.of("USDCHF"),
			"bank", true
		),
		new NewsTemplate(
			"fxs-news-005", 52,
			"Akhtar Faruqui", "Akhtar Faruqui",
			"白银价格预测：在美联储鹰派展望下，白银/美元跌至45.00美元附近",
			"Silver Price Forecast: XAG/USD eases toward $45.00 amid hawkish Fed outlook",
			"白银价格（XAG/USD）回吐前一日的部分涨幅，周四欧洲时段交投于每盎司45.10美元附近。投资者评估美联储最新政策决定及其对来年的展望，银价下跌。投资者目前正等待最新的美国CPI报告，以进一步了解通胀趋势。",
			"Silver (XAG/USD) trims prior-session gains, trading near $45.10 per ounce during Thursday's European session as investors digest the Fed's policy outlook and await the upcoming US CPI release.",
			"现货白银（XAG/USD）在欧洲交易时段承压回落至45.10美元/盎司一线，日内回吐了前一个交易日的部分涨幅。\n\n尽管美联储如期落地利率决议，但点阵图释放出明年放缓宽松步伐的信号，推动美债收益率企稳并限制了无息贵金属的上行空间。技术面上，45.00美元整数关口构成短线首要支撑，若失守可能下探44.35美元区域；上方阻力位于45.80美元附近。\n\n晚间即将公布的美国CPI和初请失业金数据将成为决定贵金属下一阶段方向的关键催化剂。",
			"Spot Silver (XAG/USD) pulled back toward $45.10/oz in European trade as firmer Treasury yields following the Fed's cautious dot-plot guidance weighed on non-yielding precious metals.\n\nImmediate support sits at the $45.00 psychological handle, followed by $44.35, while resistance is seen near $45.80 ahead of US CPI data.",
			List.of("白银/美元", "商品", "宏观经济", "金属"),
			List.of("XAG/USD", "Commodities", "Macroeconomics", "Metals"),
			List.of("XAGUSD", "DXY"),
			"commodity", false
		),
		new NewsTemplate(
			"fxs-news-006", 75,
			"Eren Sengezer", "Eren Sengezer",
			"欧元/美元在欧洲央行讲话与美国CPI前持稳于1.0850上方",
			"EUR/USD holds steady above 1.0850 ahead of ECB remarks and US CPI",
			"欧元/美元（EUR/USD）在欧洲早盘维持温和震荡，守住1.0850关键技术支撑位。市场在消化美联储政策声明的同时，聚焦欧洲央行官员讲话及晚间美国通胀数据。",
			"EUR/USD trades calmly above 1.0850 in early European hours as traders digest the FOMC statement and look ahead to ECB speakers and US inflation data.",
			"欧元/美元（EUR/USD）周四亚欧盘面交投相对克制，目前运行在1.0860附近。\n\n尽管美元指数受美联储偏鹰基调支撑一度反弹，但欧元区国债收益率同步企稳缓解了欧元下行压力。4小时图显示，1.0850与20周期均线重合形成重要支撑，若美国核心CPI低于预期，汇价有望向上测试1.0920阻力区间。",
			"EUR/USD remains supported near 1.0860 as stabilizing Eurozone yields offset post-FOMC USD resilience. The 1.0850 area aligns with the 4H 20-SMA; a softer US Core CPI print could open a move toward 1.0920.",
			List.of("欧元/美元", "欧洲央行", "美元指数", "外汇"),
			List.of("EUR/USD", "ECB", "DXY", "Forex"),
			List.of("EURUSD", "DXY"),
			"bank", false
		),
		new NewsTemplate(
			"fxs-news-007", 95,
			"Haresh Menghani", "Haresh Menghani",
			"英镑/美元受英国国债收益率企稳支撑，重回1.2720一线",
			"GBP/USD recovers toward 1.2720 as UK gilt yields steady",
			"英镑/美元（GBP/USD）在伦敦时段吸引逢低买盘介入，回升至1.2720附近。2030年英国国债拍卖需求平稳，缓和了市场对英国财政融资成本的担忧。",
			"GBP/USD attracts dip-buying during the London session, climbing back toward 1.2720 after steady demand at the 2030 UK Gilt auction eased fiscal concerns.",
			"英镑/美元（GBP/USD）早盘下探1.2680后迅速企稳反弹，重返1.2720关口附近。\n\n英国债务管理办公室最新进行的国债拍卖认购倍数表现稳健，叠加市场预期英国央行在薪资增速回落前仍将保持审慎节奏，为英镑提供了相对利差优势。短线阻力看1.2765，下方关注1.2670支撑。",
			"GBP/USD rebounded from 1.2680 to trade near 1.2720 following solid bid-to-cover demand in the UK Gilt auction and expectations of a gradual BoE easing cycle.",
			List.of("英镑/美元", "英国央行", "债券", "外汇"),
			List.of("GBP/USD", "BoE", "Bonds", "Forex"),
			List.of("GBPUSD"),
			"coins", false
		),
		new NewsTemplate(
			"fxs-news-008", 120,
			"Dhwani Mehta", "Dhwani Mehta",
			"美元/日元逼近152.50关口，市场权衡美日利差与日本央行加息预期",
			"USD/JPY approaches 152.50 as markets weigh US-Japan yield spreads",
			"美元/日元（USD/JPY）在亚洲与欧洲时段温和走高至152.40附近。美债收益率走坚提振美元，而日本核心机械订单回升仍令交易员警惕日本央行政策正常化风险。",
			"USD/JPY edges higher near 152.40 as firmer US yields support the greenback, while upbeat Japanese machinery orders keep BoE/BoJ policy normalization risks in focus.",
			"美元/日元（USD/JPY）日内温和攀升并逼近152.50阻力位。\n\n美联储对未来降息节奏的谨慎表述令10年期美债收益率维持高位，直接扩大了美日利差对套息交易的吸引力。不过，日本内阁府公布的核心机械订单月率好于预期，强化了日本央行在明年一季度继续微调利率的讨论，限制了日元进一步单边走弱的空间。",
			"USD/JPY advanced toward 152.50 as elevated 10-year US Treasury yields bolstered carry demand, though stronger Japanese Core Machinery Orders tempered bearish JPY bets.",
			List.of("美元/日元", "日本央行", "美元指数", "利率"),
			List.of("USD/JPY", "BoJ", "DXY", "Interest Rates"),
			List.of("USDJPY", "DXY"),
			"bank", true
		),
		new NewsTemplate(
			"fxs-news-009", 150,
			"Anil Panchal", "Anil Panchal",
			"澳元/美元受强劲澳大利亚就业数据提振，站稳0.6540上方",
			"AUD/USD holds above 0.6540 after upbeat Australian employment report",
			"澳大利亚季调后就业人口新增2.84万人高于预期，推动澳元/美元（AUD/USD）稳守0.6540上方，市场下调澳洲联储提前降息的押注。",
			"Stronger-than-expected Australian job creation (+28.4K) keeps AUD/USD supported above 0.6540 as traders scale back early RBA rate-cut bets.",
			"澳大利亚统计局公布的11月季调后就业人口变动录得新增2.84万人，显著高于市场一致预期2.5万人，失业率保持在历史偏低水平。\n\n强劲的劳动力市场数据缓解了市场对澳洲经济放缓的担忧，并支撑澳洲联储维持偏紧立场。澳元/美元（AUD/USD）日内上涨约0.35%，短线目标指向0.6585。",
			"Australian Employment Change surprised to the upside at +28.4K versus 25.0K expected, prompting traders to pare back RBA rate-cut pricing and lifting AUD/USD above 0.6540.",
			List.of("澳元/美元", "澳洲联储", "就业", "外汇"),
			List.of("AUD/USD", "RBA", "Employment", "Forex"),
			List.of("AUDUSD"),
			"commodity", false
		),
		new NewsTemplate(
			"fxs-news-010", 185,
			"Christian Borjon Valencia", "Christian Borjon Valencia",
			"美元/加元窄幅整理于1.3960附近，油价回暖与加拿大营建许可成焦点",
			"USD/CAD consolidates near 1.3960 amid firmer crude oil and Canadian data",
			"美元/加元（USD/CAD）在1.3960一线维持区间盘整。WTI原油温和反弹支撑商品货币加元，交易员等待北美时段加拿大营建许可与美国通胀数据。",
			"USD/CAD consolidates near 1.3960 as a mild recovery in WTI crude cushions the Loonie ahead of Canadian Building Permits and US CPI.",
			"美元/加元（USD/CAD）周四在1.3940至1.3985窄幅区间内运行。\n\n国际油价自低位温和企稳为加元提供一定缓冲，但美联储与加拿大央行之间的利差预期依然对美元/加元构成逢低买盘支撑。北美盘将同步公布加拿大营建许可月率与美国CPI，预计将打破当前盘整格局。",
			"USD/CAD remains range-bound between 1.3940 and 1.3985 as firmer WTI prices cushion CAD while Fed-BoC policy divergence limits downside ahead of North American data.",
			List.of("美元/加元", "加拿大央行", "原油", "外汇"),
			List.of("USD/CAD", "BoC", "Crude Oil", "Forex"),
			List.of("USDCAD"),
			"commodity", false
		),
		new NewsTemplate(
			"fxs-news-011", 215,
			"FXStreet洞察团队", "FXStreet Insights Team",
			"美元指数（DXY）测试106.40阻力区，市场聚焦美国核心通胀数据",
			"US Dollar Index (DXY) tests 106.40 resistance with US Core CPI in focus",
			"衡量美元兑六种主要货币表现的美元指数（DXY）在美联储决议后保持坚挺，盘中逼近106.40区域。若美国核心CPI录得粘性表现，DXY有望打开进一步上行空间。",
			"The US Dollar Index (DXY) stays firm near 106.40 following the FOMC decision; a sticky US Core CPI print could trigger a breakout above near-term resistance.",
			"美元指数（DXY）连续第二个交易日维持偏强格局，欧洲时段交投于106.35附近。\n\n美联储声明强调通胀回落至2%目标仍需更多持续证据，市场对明年降息幅度的定价随之收窄。技术面上，106.40至106.60区间为近期重要密集成交阻力带，下方支撑关注105.80。",
			"DXY holds firm near 106.35 after the FOMC emphasized that further sustained progress on inflation is required before additional easing. Key resistance stands at 106.40–106.60.",
			List.of("美元指数", "美联储", "通胀", "宏观经济"),
			List.of("DXY", "Federal Reserve", "Inflation", "Macroeconomics"),
			List.of("DXY", "EURUSD", "GBPUSD"),
			"coins", true
		),
		new NewsTemplate(
			"fxs-news-012", 260,
			"Pablo Piovano", "Pablo Piovano",
			"欧元/美元技术展望：1.0800关口构成中期多空分水岭",
			"EUR/USD Technical Outlook: 1.0800 remains the pivotal medium-term level",
			"法国CPI终值与德国IFO商业景气指数小幅改善，缓解欧元区衰退担忧。分析指出，欧元/美元只要企稳于1.0800上方，短线结构仍偏向区间修复。",
			"Modest improvements in French Final CPI and German IFO sentiment ease Eurozone recession worries, keeping EUR/USD constructive while holding above 1.0800.",
			"随着德国IFO商业景气指数小幅企稳且法国通胀终值符合预期，欧元区基本面悲观情绪略有缓和。\n\n从日线结构看，欧元/美元在1.0800关口附近多次出现下影线承接，若能突破1.0910下降趋势线压制，则有望进一步修复至1.0980一线。",
			"Steady German IFO and French Final CPI readings have moderated Eurozone growth pessimism. Daily chart support at 1.0800 continues to attract buyers, with a break above 1.0910 targeting 1.0980.",
			List.of("欧元/美元", "德国", "法国", "技术分析"),
			List.of("EUR/USD", "Germany", "France", "Technical Analysis"),
			List.of("EURUSD"),
			"bank", false
		),
		new NewsTemplate(
			"fxs-news-013", 310,
			"Lallalit Srijandorn", "Lallalit Srijandorn",
			"澳元/美元前景：中国CPI温和回升提振亚太风险情绪",
			"AUD/USD Outlook: Mild pickup in China CPI boosts APAC risk sentiment",
			"中国11月居民消费价格指数（CPI）年率回升至+0.6%，高于前值与预期，改善亚太市场风险偏好，带动澳元/美元及大宗商品货币表现稳健。",
			"China's November CPI YoY ticked up to +0.6%, beating expectations and lifting APAC risk appetite alongside commodity-linked currencies such as AUD/USD.",
			"中国国家统计局最新公布的11月CPI年率录得+0.6%，较上月的+0.3%继续温和改善，显示国内促消费政策效果逐步显现。\n\n作为中国贸易顺周期代理货币，澳元/美元（AUD/USD）盘中获得明显买盘青睐，同时铁矿石与工业金属期货同步小幅走强。",
			"China's November CPI rose +0.6% YoY, improving from +0.3% prior and supporting risk sentiment across APAC assets, iron ore futures, and AUD/USD.",
			List.of("澳元/美元", "中国", "通胀", "商品"),
			List.of("AUD/USD", "China", "Inflation", "Commodities"),
			List.of("AUDUSD"),
			"coins", false
		),
		new NewsTemplate(
			"fxs-news-014", 360,
			"FXStreet洞察团队", "FXStreet Insights Team",
			"美元/加元与北美利差：加元交易员紧盯美联储通胀路径",
			"USD/CAD & North American spreads: Loonie traders eye Fed inflation path",
			"机构报告认为，在加拿大国内需求偏温和的背景下，美元/加元短期走势仍高度取决于美国核心通胀以及美债两年期收益率变化。",
			"Institutional desks note that with domestic Canadian demand modest, near-term USD/CAD direction remains tightly anchored to US Core CPI and 2-year Treasury yields.",
			"北美外汇交易台普遍预计，在加拿大央行已完成多轮降息的背景下，加元短线缺乏独立走强催化剂，美元/加元（USD/CAD）走势仍将高度跟随美债收益率与美元指数波动。\n\n若美国通胀超预期降温，汇价或回撤测试1.3880支撑；反之则可能重新挑战1.4020高位。",
			"With the BoC well into its easing cycle, USD/CAD remains tightly correlated with US 2-year yields and DXY. A softer US CPI could send the pair toward 1.3880, while an upside surprise brings 1.4020 back into play.",
			List.of("美元/加元", "美元指数", "利率"),
			List.of("USD/CAD", "DXY", "Interest Rates"),
			List.of("USDCAD", "DXY"),
			"bank", false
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
	public List<MarketNewsItemVO> fetchNews(MarketNewsQuery query) {
		boolean isZh = isChinese(query.getLang());
		long now = System.currentTimeMillis();
		List<MarketNewsItemVO> items = new ArrayList<>(TEMPLATES.size());
		for (NewsTemplate tpl : TEMPLATES) {
			items.add(toVo(tpl, isZh, now));
		}
		return items;
	}

	@Override
	public MarketNewsItemVO fetchNewsDetail(String id, String lang) {
		boolean isZh = isChinese(lang);
		long now = System.currentTimeMillis();
		NewsTemplate tpl = TEMPLATES.stream()
			.filter(t -> t.id().equalsIgnoreCase(id))
			.findFirst()
			.orElse(TEMPLATES.get(0));
		return toVo(tpl, isZh, now);
	}

	private static MarketNewsItemVO toVo(NewsTemplate tpl, boolean isZh, long nowMs) {
		long ts = nowMs - tpl.minutesAgo() * 60_000L;
		return MarketNewsItemVO.builder()
			.id(tpl.id())
			.title(isZh ? tpl.titleZh() : tpl.titleEn())
			.summary(isZh ? tpl.summaryZh() : tpl.summaryEn())
			.content(isZh ? tpl.contentZh() : tpl.contentEn())
			.author(isZh ? tpl.authorZh() : tpl.authorEn())
			.publishedAtUtc(ISO_UTC.format(Instant.ofEpochMilli(ts)))
			.publishedTimestamp(ts)
			.imageUrl(null)
			.coverVariant(tpl.coverVariant())
			.tags(isZh ? tpl.tagsZh() : tpl.tagsEn())
			.tagCodes(tpl.tagCodes())
			.breaking(tpl.breaking())
			.sourceUrl(null)
			.build();
	}

	private static boolean isChinese(String lang) {
		return !StringUtils.hasText(lang) || lang.toLowerCase(Locale.ROOT).startsWith("zh");
	}
}
