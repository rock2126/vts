
package org.trade.activity.api;

import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import lombok.AllArgsConstructor;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.tool.api.R;
import org.springframework.web.bind.annotation.*;
import org.trade.activity.dto.FirstDepositOrderDTO;
import org.trade.activity.dto.FirstDepositOrderDetailDTO;
import org.trade.activity.dto.FirstDepositOrderStopDTO;
import org.trade.activity.service.IFirstDepositOrderDetailService;
import org.trade.activity.service.IFirstDepositOrderService;
import org.trade.activity.vo.FirstDepositOrderDetailVO;
import org.trade.activity.vo.FirstDepositOrderVO;

import jakarta.validation.Valid;


@RestController
@AllArgsConstructor
@RequestMapping("activityApi/order")
@Tag(name = "首充活动订单", name = "首充活动订单")
public class FirstDepositOrderApiController extends BladeController {

	private final IFirstDepositOrderService firstDepositOrderService;

	private final IFirstDepositOrderDetailService firstDepositOrderDetailService;

	@GetMapping("/activityOrderPage")
	@Operation(summary = "首充活动分页列表", description = "")
	public R<IPage<FirstDepositOrderVO>> activityOrderPage(FirstDepositOrderDTO firstDepositOrderDTO, Query query) {
		IPage<FirstDepositOrderVO> pages = firstDepositOrderService.selectOrderPage(Condition.getPage(query), firstDepositOrderDTO);
		return R.data(pages);
	}

	@GetMapping("/activityOrderDetailPage")
	@Operation(summary = "活动订单详情", description = "")
	public R<IPage<FirstDepositOrderDetailVO>> activityOrderDetailPage(FirstDepositOrderDetailDTO firstDepositOrderDetailDTO, Query query) {
		IPage<FirstDepositOrderDetailVO> pages = firstDepositOrderDetailService.selectOrderDetailPage(Condition.getPage(query), firstDepositOrderDetailDTO);
		return R.data(pages);
	}


	@PostMapping("/stopActivity")
	@Operation(summary = "停止活动", description = "")
	public R stopActivity(@Valid @RequestBody FirstDepositOrderStopDTO firstDepositOrderStopDTO) {
		return R.status(firstDepositOrderService.stopActivity(firstDepositOrderStopDTO));
	}

}
