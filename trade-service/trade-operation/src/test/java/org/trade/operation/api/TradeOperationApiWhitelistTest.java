package org.trade.operation.api;

import com.baomidou.mybatisplus.core.metadata.IPage;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.WriteListener;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.Test;
import org.springblade.common.utils.OrderByUtil;
import org.springblade.core.mp.support.Query;
import org.springblade.core.tool.api.R;
import org.trade.operation.enums.StatSymbolOrderBy;
import org.trade.operation.enums.UserTradingOrderByField;
import org.trade.operation.service.ITradeOrdersService;
import org.trade.operation.service.ITradingService;
import org.trade.operation.vo.ActiveUsersTableVO;
import org.trade.operation.vo.StatAccountVO;
import org.trade.operation.vo.StatChannelVO;
import org.trade.operation.vo.StatUserTradingVO;
import org.trade.payment.dto.DwReportReqDTO;

import java.io.ByteArrayOutputStream;
import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class TradeOperationApiWhitelistTest {

	@Test
	void everyWhitelistedSortFieldIsAcceptedByBothControllersInAliasAndAlternateForms() throws Exception {
		AtomicReference<Map> captured = new AtomicReference<>();
		ITradingService tradingService = stubTradingService(captured);
		TradeDataCountApiController dataController = new TradeDataCountApiController(tradingService, null);
		ExcelExportController excelController = new ExcelExportController(tradingService, null, null, null, null, null);

		for (UserTradingOrderByField field : UserTradingOrderByField.values()) {
			// Column alias via TradeDataCountApiController
			captured.set(null);
			R<IPage<StatUserTradingVO>> res = dataController.user(
				null, null, null, null, null, null,
				null, null, null, " " + field.getColumnAlias() + " ", "ASC", new Query()
			);
			assertTrue(res.isSuccess());
			assertEquals(field.getColumnAlias(), captured.get().get("orderByField"));
			assertEquals(OrderByUtil.OrderBy.ASC, captured.get().get("orderBy"));

			// Alternate camelCase/snake_case name via ExcelExportController
			captured.set(null);
			ResponseCapture responseCapture = stubResponse();
			excelController.user(
				null, null, null, null,
				null, null, null, field.getAlternateName(), "DESC", responseCapture.response
			);
			assertEquals(field.getColumnAlias(), captured.get().get("orderByField"));
			assertEquals(OrderByUtil.OrderBy.DESC, captured.get().get("orderBy"));
			assertTrue(responseCapture.bytes.size() > 0, "Expected non-empty Excel payload");
		}
	}

	@Test
	void blankOrNullOrderByFieldOmitsSortParametersFromQueryMap() throws Exception {
		AtomicReference<Map> captured = new AtomicReference<>();
		ITradingService tradingService = stubTradingService(captured);
		TradeDataCountApiController dataController = new TradeDataCountApiController(tradingService, null);
		ExcelExportController excelController = new ExcelExportController(tradingService, null, null, null, null, null);

		dataController.user(
			null, null, null, null, null, null,
			null, null, null, "   ", "ASC", new Query()
		);
		assertFalse(captured.get().containsKey("orderByField"));
		assertFalse(captured.get().containsKey("orderBy"));

		captured.set(null);
		ResponseCapture responseCapture = stubResponse();
		excelController.user(
			null, null, null, null,
			null, null, null, null, null, responseCapture.response
		);
		assertFalse(captured.get().containsKey("orderByField"));
		assertFalse(captured.get().containsKey("orderBy"));
	}

	@Test
	void rejectsSqlInjectionAndNonWhitelistedSortFieldsBeforeServiceCall() {
		AtomicReference<Map> captured = new AtomicReference<>();
		ITradingService tradingService = stubTradingService(captured);
		TradeDataCountApiController dataController = new TradeDataCountApiController(tradingService, null);
		ExcelExportController excelController = new ExcelExportController(tradingService, null, null, null, null, null);

		List<String> maliciousInputs = List.of(
			"deposit UNION SELECT * FROM blade_user",
			"1 OR 1=1",
			"(SELECT SLEEP(5))",
			"deposit/*comment*/",
			"deposit\nDESC",
			"DEPOSIT",
			"unknown_column"
		);

		for (String payload : maliciousInputs) {
			assertThrows(IllegalArgumentException.class, () -> dataController.user(
				null, null, null, null, null, null,
				null, null, null, payload, "DESC", new Query()
			), "Data controller must reject: " + payload);

			ResponseCapture responseCapture = stubResponse();
			assertThrows(IllegalArgumentException.class, () -> excelController.user(
				null, null, null, null,
				null, null, null, payload, "DESC", responseCapture.response
			), "Excel controller must reject: " + payload);
			assertEquals(0, responseCapture.bytes.size());
		}

		assertNull(captured.get(), "Service must not be invoked when sort validation fails");
	}

	@Test
	void userEndpointParsesDateFilterBoundsAndIdentifierFilters() throws Exception {
		AtomicReference<Map> captured = new AtomicReference<>();
		ITradingService tradingService = stubTradingService(captured);
		TradeDataCountApiController controller = new TradeDataCountApiController(tradingService, null);

		R<IPage<StatUserTradingVO>> res = controller.user(
			"2026-01-01", "2026-01-31",
			"2026-02-01", "2026-02-28",
			"2026-03-01", "2026-03-15",
			12L, 9001L, "80012345",
			"netIncome", "desc", new Query()
		);

		assertTrue(res.isSuccess());
		Map<?, ?> params = captured.get();
		SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		assertEquals("2026-01-01 00:00:00", fmt.format((Date) params.get("regStartTime")));
		assertEquals("2026-01-31 23:59:59", fmt.format((Date) params.get("regEndTime")));
		assertEquals("2026-02-01 00:00:00", fmt.format((Date) params.get("fastAStartTime")));
		assertEquals("2026-02-28 23:59:59", fmt.format((Date) params.get("fastAEndTime")));
		assertEquals("2026-03-01 00:00:00", fmt.format((Date) params.get("lastTradeStartTime")));
		assertEquals("2026-03-15 23:59:59", fmt.format((Date) params.get("lastTradeEndTime")));
		assertEquals(12L, params.get("channelId"));
		assertEquals(9001L, params.get("clientId"));
		assertEquals("80012345", params.get("userUid"));
		assertEquals("netIncome", params.get("orderByField"));
		assertEquals(OrderByUtil.OrderBy.DESC, params.get("orderBy"));
	}

	@Test
	void statAccountValidatesStartAndEndDatesAndFormatsBounds() throws Exception {
		AtomicReference<Map> captured = new AtomicReference<>();
		ITradingService tradingService = stubTradingService(captured);
		TradeDataCountApiController dataController = new TradeDataCountApiController(tradingService, null);
		ExcelExportController excelController = new ExcelExportController(tradingService, null, null, null, null, null);

		// Invalid startTime rejected before calling service
		assertThrows(IllegalArgumentException.class, () -> dataController.statAccount(
			"not-a-date", null, null, null, null, null, null, null,
			null, null, null, new Query()
		));
		ResponseCapture badExport = stubResponse();
		assertThrows(IllegalArgumentException.class, () -> excelController.statAccount(
			"2026-01-01", "invalid-end", null, null, null, null,
			null, null, null, new Query(), badExport.response
		));
		assertNull(captured.get());

		// Valid dates populate start/end bounds and filters
		R<IPage<StatAccountVO>> res = dataController.statAccount(
			"2026-05-01", "2026-05-31",
			"2026-05-10", "2026-05-20",
			"2026-05-02", "2026-05-05",
			"2026-05-15", "2026-05-25",
			"CH-1", "UID-1", "9001", new Query()
		);
		assertTrue(res.isSuccess());
		SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		Map<?, ?> params = captured.get();
		assertEquals("2026-05-01 00:00:00", fmt.format((Date) params.get("startDate")));
		assertEquals("2026-05-31 23:59:59", fmt.format((Date) params.get("endDate")));
		assertEquals("2026-05-10 00:00:00", fmt.format((Date) params.get("lastLoginStartTime")));
		assertEquals("2026-05-20 23:59:59", fmt.format((Date) params.get("lastLoginEndTime")));
		assertEquals("CH-1", params.get("channelId"));
		assertEquals("UID-1", params.get("userUid"));
		assertEquals("9001", params.get("clientId"));
	}

	@Test
	void channelEndpointPassesOnlyNonEmptyParameters() {
		AtomicReference<Map> captured = new AtomicReference<>();
		ITradingService tradingService = stubTradingService(captured);
		TradeDataCountApiController controller = new TradeDataCountApiController(tradingService, null);

		R<IPage<StatChannelVO>> res = controller.channel("2026-06-01", "", "CH-9", new Query());

		assertTrue(res.isSuccess());
		assertEquals("2026-06-01", captured.get().get("startDate"));
		assertFalse(captured.get().containsKey("endDate"));
		assertEquals("CH-9", captured.get().get("channelId"));
	}

	@Test
	void excelExportSymbolUsesWhitelistedEnumSqlAndWritesSpreadsheetHeaders() throws Exception {
		AtomicReference<Map> captured = new AtomicReference<>();
		ITradingService tradingService = stubTradingService(captured);
		ExcelExportController controller = new ExcelExportController(tradingService, null, null, null, null, null);

		ResponseCapture defaultRes = stubResponse();
		controller.symbol("2026-07-01", "2026-07-07", null, defaultRes.response);
		assertEquals(StatSymbolOrderBy.DEFAULTDESC.getSql(), captured.get().get("sort"));
		assertEquals("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", defaultRes.contentType.get());
		assertNotNull(defaultRes.headers.get("Content-disposition"));
		assertTrue(defaultRes.bytes.size() > 0);

		ResponseCapture explicitRes = stubResponse();
		controller.symbol("2026-07-01", "2026-07-07", StatSymbolOrderBy.OPENVOLUMEASC, explicitRes.response);
		assertEquals(StatSymbolOrderBy.OPENVOLUMEASC.getSql(), captured.get().get("sort"));
	}

	@Test
	void activeUsersTableMergesSameDateAcrossChannelsWhenChannelIdIsNull() {
		ActiveUsersTableVO row1 = buildActiveRow("2026-08-01", 10, "0.25", "100.00", "30.00", 2, 1);
		ActiveUsersTableVO row2 = buildActiveRow("2026-08-01", 5, "0.15", "50.00", "20.00", 1, 1);
		ITradeOrdersService tradeOrdersService = (ITradeOrdersService) Proxy.newProxyInstance(
			ITradeOrdersService.class.getClassLoader(),
			new Class<?>[]{ITradeOrdersService.class},
			(proxy, method, args) -> "getActiveUsersTable".equals(method.getName()) ? List.of(row1, row2) : null
		);

		TradeDataCountApiController controller = new TradeDataCountApiController(null, tradeOrdersService);

		DwReportReqDTO allChannels = new DwReportReqDTO();
		R<List<ActiveUsersTableVO>> merged = controller.getActiveUsersTable(allChannels);
		assertTrue(merged.isSuccess());
		assertEquals(1, merged.getData().size());
		ActiveUsersTableVO summary = merged.getData().get(0);
		assertEquals("2026-08-01", summary.getStatisticsDate());
		assertEquals(15L, summary.getActiveUserCount());
		assertEquals(0, new BigDecimal("40.00").compareTo(summary.getActiveUserPercentage()));
		assertEquals(0, new BigDecimal("100.00").compareTo(summary.getActiveUserNetDepositAmount()));
		assertEquals(10L, summary.getNormalUserCount());
	}

	private static ActiveUsersTableVO buildActiveRow(String date, long active, String pct, String deposit, String withdrawal, long firstA, long returning) {
		ActiveUsersTableVO vo = new ActiveUsersTableVO();
		vo.setStatisticsDate(date);
		vo.setActiveUserCount(active);
		vo.setActiveUserPercentage(new BigDecimal(pct));
		vo.setActiveUserDepositAmount(new BigDecimal(deposit));
		vo.setActiveUserWithdrawalAmount(new BigDecimal(withdrawal));
		vo.setFirstAUserCount(firstA);
		vo.setReturningUserCount(returning);
		return vo;
	}

	@SuppressWarnings("unchecked")
	private static ITradingService stubTradingService(AtomicReference<Map> captured) {
		return (ITradingService) Proxy.newProxyInstance(
			ITradingService.class.getClassLoader(),
			new Class<?>[]{ITradingService.class},
			(proxy, method, args) -> {
				switch (method.getName()) {
					case "findUserTradingByPage":
					case "findStatAccount":
					case "findChannelByPage":
						captured.set((Map) args[1]);
						IPage page = (IPage) args[0];
						page.setRecords(Collections.emptyList());
						return page;
					case "findAllUserTrading":
					case "findTrading":
						captured.set((Map) args[0]);
						return Collections.emptyList();
					default:
						return null;
				}
			}
		);
	}

	private static final class ResponseCapture {
		final HttpServletResponse response;
		final ByteArrayOutputStream bytes;
		final AtomicReference<String> contentType;
		final Map<String, String> headers;

		ResponseCapture(HttpServletResponse response, ByteArrayOutputStream bytes,
						AtomicReference<String> contentType, Map<String, String> headers) {
			this.response = response;
			this.bytes = bytes;
			this.contentType = contentType;
			this.headers = headers;
		}
	}

	private static ResponseCapture stubResponse() {
		ByteArrayOutputStream buffer = new ByteArrayOutputStream();
		AtomicReference<String> contentType = new AtomicReference<>();
		Map<String, String> headers = new HashMap<>();

		ServletOutputStream out = new ServletOutputStream() {
			@Override
			public boolean isReady() {
				return true;
			}

			@Override
			public void setWriteListener(WriteListener writeListener) {
			}

			@Override
			public void write(int b) {
				buffer.write(b);
			}
		};

		HttpServletResponse response = (HttpServletResponse) Proxy.newProxyInstance(
			HttpServletResponse.class.getClassLoader(),
			new Class<?>[]{HttpServletResponse.class},
			(proxy, method, args) -> {
				switch (method.getName()) {
					case "getOutputStream":
						return out;
					case "setContentType":
						contentType.set((String) args[0]);
						return null;
					case "setHeader":
						headers.put((String) args[0], (String) args[1]);
						return null;
					default:
						return null;
				}
			}
		);

		return new ResponseCapture(response, buffer, contentType, headers);
	}
}
