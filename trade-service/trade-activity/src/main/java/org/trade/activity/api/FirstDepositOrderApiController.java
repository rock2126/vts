
package org.trade.activity.api;

import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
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

import javax.validation.Valid;


@RestController
@AllArgsConstructor
@RequestMapping("activityApi/order")
@Api(value = "首充活动订单", tags = "首充活动订单")
public class FirstDepositOrderApiController extends BladeController {

	private final IFirstDepositOrderService firstDepositOrderService;

	private final IFirstDepositOrderDetailService firstDepositOrderDetailService;

	@GetMapping("/activityOrderPage")
	@ApiOperation(value = "首充活动分页列表", notes = "")
	public R<IPage<FirstDepositOrderVO>> activityOrderPage(FirstDepositOrderDTO firstDepositOrderDTO, Query query) {
		IPage<FirstDepositOrderVO> pages = firstDepositOrderService.selectOrderPage(Condition.getPage(query), firstDepositOrderDTO);
		return R.data(pages);
	}

	@GetMapping("/activityOrderDetailPage")
	@ApiOperation(value = "活动订单详情", notes = "")
	public R<IPage<FirstDepositOrderDetailVO>> activityOrderDetailPage(FirstDepositOrderDetailDTO firstDepositOrderDetailDTO, Query query) {
		IPage<FirstDepositOrderDetailVO> pages = firstDepositOrderDetailService.selectOrderDetailPage(Condition.getPage(query), firstDepositOrderDetailDTO);
		return R.data(pages);
	}


	@PostMapping("/stopActivity")
	@ApiOperation(value = "停止活动", notes = "")
	public R stopActivity(@Valid @RequestBody FirstDepositOrderStopDTO firstDepositOrderStopDTO) {
		return R.status(firstDepositOrderService.stopActivity(firstDepositOrderStopDTO));
	}

}
