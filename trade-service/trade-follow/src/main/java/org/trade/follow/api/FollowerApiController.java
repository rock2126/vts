package org.trade.follow.api;

import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.AllArgsConstructor;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.tool.api.R;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.trade.follow.constants.FlagEnum;
import org.trade.follow.entity.FollowerEntity;
import org.trade.follow.service.IApplicationService;
import org.trade.follow.service.IFollowerOrdersService;
import org.trade.follow.service.IFollowerService;
import org.trade.follow.util.AssertUtils;
import org.trade.follow.vo.detail.*;
import org.trade.follow.vo.save.FollowerSaveResponse;
import org.trade.follow.vo.save.FollowerSaveVO;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;

@RestController
@AllArgsConstructor
@RequestMapping("followApi/follower")
@Api(value = "跟单", tags = "跟单人API接口")
public class FollowerApiController {

	@Autowired
	private IFollowerService followerService;
	@Autowired
	private IApplicationService applicationService;
	@Autowired
	private IFollowerOrdersService followerOrdersService;

	@PostMapping("/save")
	@ApiOperation(value = "跟单人-申请跟单")
	public R<FollowerSaveResponse> save(@Valid @RequestBody FollowerSaveVO vo) {
		return R.data(FollowerSaveResponse.builder().followerId(followerService.create(vo)).build());
	}

	@ApiOperation(value = "跟单人-结束跟单")
	@GetMapping("/close")
	public R close(@ApiParam(value = "跟单人Id", required = true) @NotNull @RequestParam Long followerId) {
		return R.status(followerService.close(followerId));
	}

	@ApiOperation(value = "跟单人-跟单管理")
	@PostMapping("/managements")
	public R<IPage<FollowerManagementVO>> listFollowerManagement(Query query, Long clientId) {
		IPage page = Condition.getPage(query);
		return R.data(page.setRecords(applicationService.listFollowerManagement(page, clientId)));
	}

	@ApiOperation(value = "跟单人-跟单管理详情")
	@GetMapping("/management/details")
	public R<FollowerManagementDetailVO> getFollowerManagement(Long followerTradeAccountId, Long clientId, Long accountGroupId) {
		return R.data(applicationService.getFollowerManagement(followerTradeAccountId, clientId, accountGroupId));
	}

	@ApiOperation(value = "跟单人-跟单管理-进行中")
	@GetMapping("/management/in_progress")
	public R<IPage<FollowerInProgressBagVO>> listInProgressBag(Query query, Long followerTradeAccountId, Long clientId, Long accountGroupId) {
		IPage page = Condition.getPage(query);
		return R.data(page.setRecords(applicationService.listInProgressBag(page, followerTradeAccountId, clientId, accountGroupId)));
	}

	@ApiOperation(value = "跟单人-跟单管理-已结束")
	@GetMapping("/management/end")
	public R<IPage<FollowerEndVO>> listEnd(Query query, Long followerTradeAccountId, Long clientId, Long accountGroupId) {
		IPage page = Condition.getPage(query);
		return R.data(page.setRecords(applicationService.listEnd(followerTradeAccountId, clientId, accountGroupId)));
	}


	@ApiOperation(value = "跟单人-跟单管理-历史仓位")
	@GetMapping("/management/history")
	public R<IPage<FollowerHistoryOrderVO>> listHistoryOrders(Query query, Long followerId) {
		IPage page = Condition.getPage(query);
		FollowerHistoryOrderQuery followerHistoryOrderQuery = new FollowerHistoryOrderQuery();
		followerHistoryOrderQuery.setFollowerId(followerId);
		return R.data(page.setRecords(followerOrdersService.listHistoryOrders(page, followerHistoryOrderQuery)));
	}


	@ApiOperation(value = "跟单人-跟单管理-当前跟单")
	@GetMapping("/current_follower_order")
	public R<IPage<FollowerBagOrderVO>> listBagOrders(Query query, Long followerId, Long leadId) {
		IPage page = Condition.getPage(query);
		FollowerBagOrderQuery query1 = new FollowerBagOrderQuery();
		query1.setFollowerId(followerId);
		query1.setLeadId(leadId);
		return R.data(page.setRecords(followerOrdersService.listBagOrders(page, query1)));
	}


	@ApiOperation(value = "跟单人-跟单管理-历史跟单")
	@GetMapping("/history_follower_order")
	public R<IPage<FollowerHistoryOrderVO>> listHistoryFollowerOrders(Query query, Long followerId, Long leadId) {
		IPage page = Condition.getPage(query);
		FollowerHistoryOrderQuery followerHistoryOrderQuery = new FollowerHistoryOrderQuery();
		followerHistoryOrderQuery.setFollowerId(followerId);
		followerHistoryOrderQuery.setLeadId(leadId);
		return R.data(page.setRecords(followerOrdersService.listHistoryOrders(page, followerHistoryOrderQuery)));
	}

	@ApiOperation(value = "跟单人-详情")
	@GetMapping("/detail")
	public R<FollowerDetailVO> getDetail(@ApiParam(value = "跟单人Id", required = true) @NotNull @RequestParam Long followerId) {
		FollowerEntity followerEntity = followerService.getById(followerId);
		AssertUtils.assertTrue(followerEntity != null, "不存在跟单人");
		FollowerDetailVO vo = new FollowerDetailVO();
		BeanUtils.copyProperties(followerEntity, vo);
		vo.setFollowerId(followerEntity.getId());
		return R.data(vo);
	}

}
