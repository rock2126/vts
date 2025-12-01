
package org.trade.core.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.trade.core.entity.TradeRecordsEntity;
import org.trade.core.enums.TradeType;
import org.trade.core.vo.CollectTradeAmountVO;
import org.trade.core.vo.TradeRecordCountVO;
import org.trade.core.vo.page.TradeRecordsPageVO;
import org.trade.core.vo.search.TradeRecordsSearchVO;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

/**
 * 成交记录 Mapper 接口
 *
 * @author trade
 * @since 2024-04-24
 */
public interface TradeRecordsMapper extends BaseMapper<TradeRecordsEntity> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param tradeRecordsSearch
	 * @param operationId
	 * @param usableTime
	 * @return
	 */
	List<TradeRecordsPageVO> selectTradeRecordsPage(IPage page, TradeRecordsSearchVO tradeRecordsSearch, Long operationId, Date usableTime);

	/**
	 * 统计持仓订单的成交记录
	 * bagOrderId 与 inOut 需要同时携带
	 * @param orderId
	 * @param bagOrderId
	 * @param inOut
	 * @return
	 */
	TradeRecordCountVO tradeRecordCount(Long orderId, Long bagOrderId, TradeType inOut);

	/**
	 * 采集交易额
	 * @param startTime
	 * @param endTime
	 * @return
	 */
	CollectTradeAmountVO collectTradeAmount(LocalDateTime startTime, LocalDateTime endTime);

}
