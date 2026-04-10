package org.trade.operation.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import org.trade.operation.dto.HedgeReportQueryDTO;
import org.trade.operation.vo.HedgeReportVO;

/**
 * A-Book 对冲报表服务
 */
public interface IHedgeReportService {

	/**
	 * 分页查询对冲报表
	 */
	IPage<HedgeReportVO> hedgeReportPage(IPage<HedgeReportVO> page, HedgeReportQueryDTO dto);
}
