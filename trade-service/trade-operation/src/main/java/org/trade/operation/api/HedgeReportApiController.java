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
import org.trade.operation.dto.HedgeReportQueryDTO;
import org.trade.operation.service.IHedgeReportService;
import org.trade.operation.vo.HedgeReportVO;

/**
 * A-Book 对冲报表
 */
@RestController
@AllArgsConstructor
@RequestMapping("operationApi/hedge")
@Tag(name = "A-Book 对冲报表")
public class HedgeReportApiController {

	private final IHedgeReportService hedgeReportService;

	@GetMapping("/report")
	@Operation(summary = "对冲报表分页查询")
	@ApiOperationSupport(order = 1)
	public R<IPage<HedgeReportVO>> hedgeReportPage(Query query, HedgeReportQueryDTO dto) {
		IPage<HedgeReportVO> page = hedgeReportService.hedgeReportPage(Condition.getPage(query), dto);
		return R.data(page);
	}
}
