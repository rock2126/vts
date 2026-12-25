package org.trade.agent;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.trade.agent.dto.SubUsersDTO;
import org.trade.agent.entity.UsersEntity;
import org.trade.agent.mapper.AccountGroupSymbolsMapper;
import org.trade.agent.mapper.UsersMapper;
import org.trade.agent.service.impl.TradeSymbolGroupServiceImpl;
import org.trade.agent.service.impl.UsersServiceImpl;
import org.trade.agent.vo.RebateInfoVO;

import java.lang.reflect.Field;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 回归：线上 E2E 发现的两个 NPE（不存在的用户 / 未传账户组）必须返回空结果而非 HTTP 500。
 */
class LiveRegressionNullGuardTest {

	@BeforeAll
	static void initMybatisTables() {
		MybatisConfiguration cfg = new MybatisConfiguration();
		MapperBuilderAssistant assistant = new MapperBuilderAssistant(cfg, "");
		TableInfoHelper.initTableInfo(assistant, UsersEntity.class);
	}

	private static void setField(Object target, String name, Object val) throws Exception {
		Class<?> c = target.getClass();
		while (c != null) {
			try {
				Field f = c.getDeclaredField(name);
				f.setAccessible(true);
				f.set(target, val);
				return;
			} catch (NoSuchFieldException e) {
				c = c.getSuperclass();
			}
		}
		throw new NoSuchFieldException(name);
	}

	@Test
	void rebateStandardsQueryReturnsEmptyForUnknownOrMissingUser() throws Exception {
		UsersMapper mapper = mock(UsersMapper.class);
		when(mapper.selectById(any())).thenReturn(null);
		when(mapper.selectList(any())).thenReturn(Collections.emptyList());
		UsersServiceImpl svc = new UsersServiceImpl();
		setField(svc, "baseMapper", mapper);

		SubUsersDTO unknown = new SubUsersDTO();
		unknown.setUserId(999999999L);
		RebateInfoVO vo = assertDoesNotThrow(() -> svc.rebateStandardsQuery(unknown));
		assertNotNull(vo);
		assertNull(vo.getUserType());
		assertNull(vo.getMultiLevelConfigVOList());

		SubUsersDTO missing = new SubUsersDTO();
		assertNotNull(assertDoesNotThrow(() -> svc.rebateStandardsQuery(missing)));
	}

	@Test
	void symbolTreeWithNullAccountGroupDoesNotThrow() throws Exception {
		AccountGroupSymbolsMapper symbolsMapper = mock(AccountGroupSymbolsMapper.class);
		when(symbolsMapper.selectList(any())).thenReturn(Collections.emptyList());
		TradeSymbolGroupServiceImpl svc = new TradeSymbolGroupServiceImpl();
		setField(svc, "accountGroupSymbolsMapper", symbolsMapper);

		assertTrue(assertDoesNotThrow(() -> svc.getSymbolGroupsWithSymbols(null)).isEmpty());
		assertTrue(assertDoesNotThrow(() -> svc.getSymbolGroupsWithSymbols(-1L)).isEmpty());
		verify(symbolsMapper, times(2)).selectList(any());
	}
}
