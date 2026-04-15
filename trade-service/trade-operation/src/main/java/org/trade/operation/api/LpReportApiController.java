package org.trade.operation.api;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.tool.api.R;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.trade.operation.dto.LpReportQueryDTO;
import org.trade.operation.service.ILpReportService;
import org.trade.operation.vo.LpReportVO;

/**
 * A-Book 对冲报表
 */
@RestController
@AllArgsConstructor
@RequestMapping("operationApi/hedge")
@Tag(name = "A-Book 对冲报表")
public class LpReportApiController {

	private final ILpReportService lpReportService;

	@GetMapping("/report")
	@Operation(summary = "LP 报表分页查询")
	@ApiOperationSupport(order = 1)
	public R<IPage<LpReportVO>> lpReportPage(Query query, LpReportQueryDTO dto) {
		IPage<LpReportVO> page = lpReportService.lpReportPage(Condition.getPage(query), dto);
		return R.data(page);
	}
}
