package org.trade.core.service;

import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.Test;
import org.apache.ibatis.builder.xml.XMLMapperBuilder;
import org.apache.ibatis.mapping.Environment;
import org.apache.ibatis.session.*;
import org.apache.ibatis.transaction.jdbc.JdbcTransactionFactory;
import com.baomidou.mybatisplus.core.handlers.MybatisEnumTypeHandler;
import org.springframework.jdbc.core.JdbcTemplate;
import org.trade.core.enums.TradeType;
import org.trade.core.mapper.TradeRecordsMapper;
import java.math.BigDecimal;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

class TradeFeeAggregationTest {
    @Test void nettingHistorySumsOpeningFeesAcrossMultipleOrders() {
        JdbcDataSource ds=new JdbcDataSource(); ds.setURL("jdbc:h2:mem:"+UUID.randomUUID()+";MODE=MySQL;DB_CLOSE_DELAY=-1;DATABASE_TO_LOWER=TRUE");
        JdbcTemplate jdbc=new JdbcTemplate(ds);
        jdbc.execute("CREATE TABLE trade_records(order_id bigint,bag_order_id bigint,trading_volume decimal(24,8),profit decimal(24,8),interest_fees decimal(24,8),handling_fees decimal(24,8),start_price decimal(24,8),trade_price decimal(24,8),in_out varchar(10))");
        jdbc.execute("INSERT INTO trade_records VALUES(1,10,0.01,0,0,-0.3,1.4,1.4,'10'),(2,10,0.02,0,0,-0.6,1.4,1.4,'10'),(3,10,0.03,0,0,0,1.4,1.4,'20')");
        Configuration conf=new Configuration(new Environment("test",new JdbcTransactionFactory(),ds));
        conf.setDefaultEnumTypeHandler(MybatisEnumTypeHandler.class);
        String resource="org/trade/core/mapper/TradeRecordsMapper.xml";
        new XMLMapperBuilder(getClass().getClassLoader().getResourceAsStream(resource),conf,resource,conf.getSqlFragments()).parse();
        try(SqlSession session=new SqlSessionFactoryBuilder().build(conf).openSession()) {
            TradeRecordsMapper mapper=session.getMapper(TradeRecordsMapper.class);
            assertEquals(0,new BigDecimal("-0.9").compareTo(mapper.tradeRecordCount(null,10L,null).getHandlingFees()));
            assertEquals(0,new BigDecimal("0.03").compareTo(mapper.tradeRecordCount(null,10L,TradeType.OUT).getTradingVolume()));
            assertEquals(0,new BigDecimal("-0.3").compareTo(mapper.tradeRecordCount(1L,null,null).getHandlingFees()));
        }
    }
}
