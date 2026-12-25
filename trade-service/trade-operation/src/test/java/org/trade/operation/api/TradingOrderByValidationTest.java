package org.trade.operation.api;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.WriteListener;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.Test;
import org.springblade.common.utils.OrderByUtil;
import org.springblade.core.mp.support.Query;
import org.springblade.core.tool.api.R;
import org.trade.operation.mapper.TradingMapper;
import org.trade.operation.service.ITradingService;
import org.trade.operation.service.impl.TradingServiceImpl;
import org.trade.operation.vo.StatUserTradingVO;

import java.io.ByteArrayOutputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Proxy;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TradingOrderByValidationTest {

	@Test
	void tradeDataCountUserMapsCamelCaseSortFieldToSqlAlias() {
		AtomicReference<Map> captured = new AtomicReference<>();
		ITradingService stubService = stubTradingService(captured);
		TradeDataCountApiController controller = new TradeDataCountApiController(stubService, null);

		R<IPage<StatUserTradingVO>> response = controller.user(
			null, null, null, null, null, null,
			null, null, null, "lastTradeTime", "asc", new Query()
		);

		assertTrue(response.isSuccess());
		assertEquals("last_trade_time", captured.get().get("orderByField"));
		assertEquals(OrderByUtil.OrderBy.ASC, captured.get().get("orderBy"));
	}

	@Test
	void tradeDataCountUserDefaultsBlankDirectionToDesc() {
		AtomicReference<Map> captured = new AtomicReference<>();
		ITradingService stubService = stubTradingService(captured);
		TradeDataCountApiController controller = new TradeDataCountApiController(stubService, null);

		controller.user(
			null, null, null, null, null, null,
			null, null, null, "fastAMoney", null, new Query()
		);

		assertEquals("fast_a_money", captured.get().get("orderByField"));
		assertEquals(OrderByUtil.OrderBy.DESC, captured.get().get("orderBy"));
	}

	@Test
	void tradeDataCountUserRejectsUnwhitelistedAndInjectedSortParams() {
		AtomicReference<Map> captured = new AtomicReference<>();
		ITradingService stubService = stubTradingService(captured);
		TradeDataCountApiController controller = new TradeDataCountApiController(stubService, null);

		for (String badField : List.of("ratio", "rank", "lastName", "deposit; DROP TABLE blade_user", "deposit DESC")) {
			assertThrows(IllegalArgumentException.class, () -> controller.user(
				null, null, null, null, null, null,
				null, null, null, badField, "DESC", new Query()
			), "Expected rejection for field: " + badField);
		}

		assertThrows(IllegalArgumentException.class, () -> controller.user(
			null, null, null, null, null, null,
			null, null, null, "deposit", "ASC; DROP TABLE blade_user", new Query()
		));
		assertNull(captured.get(), "Service must never be invoked on invalid sort parameters");
	}

	@Test
	void excelExportUserEnforcesSameWhitelistAndMapsSqlAlias() throws Exception {
		AtomicReference<Map> captured = new AtomicReference<>();
		ITradingService stubService = stubTradingService(captured);
		ExcelExportController controller = new ExcelExportController(stubService, null, null, null, null, null);
		HttpServletResponse response = stubResponse();

		assertThrows(IllegalArgumentException.class, () -> controller.user(
			null, null, null, null, null, null, null,
			"deposit; DROP TABLE blade_user", "DESC", response
		));
		assertNull(captured.get());

		controller.user(
			null, null, null, null, null, null, null,
			"clientId", "ASC", response
		);
		assertEquals("client_id", captured.get().get("orderByField"));
		assertEquals(OrderByUtil.OrderBy.ASC, captured.get().get("orderBy"));
	}

	@Test
	void retentionQuerySanitizesListDaysAgainstInjection() throws Exception {
		AtomicReference<Map> captured = new AtomicReference<>();
		TradingMapper stubMapper = (TradingMapper) Proxy.newProxyInstance(
			TradingMapper.class.getClassLoader(),
			new Class<?>[]{TradingMapper.class},
			(proxy, method, args) -> {
				if ("findUserRetentionByPage".equals(method.getName())) {
					captured.set((Map) args[1]);
					return Collections.emptyList();
				}
				return null;
			}
		);
		TradingServiceImpl service = new TradingServiceImpl();
		Field mapperField = TradingServiceImpl.class.getDeclaredField("tradingMapper");
		mapperField.setAccessible(true);
		mapperField.set(service, stubMapper);

		assertThrows(IllegalArgumentException.class, () -> service.findUserRetentionByPage(
			new Page<>(), new HashMap<>(Map.of("listDays", List.of("1; DROP TABLE blade_user")))
		));
		assertThrows(IllegalArgumentException.class, () -> service.findUserRetentionByPage(
			new Page<>(), new HashMap<>(Map.of("listDays", List.of("0")))
		));
		assertNull(captured.get());

		service.findUserRetentionByPage(new Page<>(), Map.of("listDays", List.of("1", "7", "15")));
		assertEquals(List.of(1, 7, 15), captured.get().get("listDays"));
	}

	private static ITradingService stubTradingService(AtomicReference<Map> captured) {
		return (ITradingService) Proxy.newProxyInstance(
			ITradingService.class.getClassLoader(),
			new Class<?>[]{ITradingService.class},
			(proxy, method, args) -> {
				if ("findUserTradingByPage".equals(method.getName())) {
					captured.set((Map) args[1]);
					IPage<StatUserTradingVO> page = (IPage<StatUserTradingVO>) args[0];
					page.setRecords(Collections.emptyList());
					return page;
				}
				if ("findAllUserTrading".equals(method.getName())) {
					captured.set((Map) args[0]);
					return Collections.emptyList();
				}
				return null;
			}
		);
	}

	private static HttpServletResponse stubResponse() {
		ByteArrayOutputStream buffer = new ByteArrayOutputStream();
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
		return (HttpServletResponse) Proxy.newProxyInstance(
			HttpServletResponse.class.getClassLoader(),
			new Class<?>[]{HttpServletResponse.class},
			(proxy, method, args) -> {
				if ("getOutputStream".equals(method.getName())) {
					return out;
				}
				return null;
			}
		);
	}
}
