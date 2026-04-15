package org.trade.operation.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import org.trade.operation.dto.LpReportQueryDTO;
import org.trade.operation.vo.LpReportVO;

/**
 * A-Book 对冲报表服务
 */
public interface ILpReportService {

	/**
	 * 分页查询对冲报表
	 */
	IPage<LpReportVO> lpReportPage(IPage<LpReportVO> page, LpReportQueryDTO dto);
}
