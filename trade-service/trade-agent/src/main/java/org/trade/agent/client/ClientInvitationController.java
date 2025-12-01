package org.trade.agent.client;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.tool.api.R;
import org.springframework.web.bind.annotation.*;
import org.trade.agent.service.IInvitationService;
import org.trade.agent.service.ISettingsService;
import org.trade.agent.vo.AgentAccountGroupVO;
import org.trade.agent.vo.InvitationAddVO;
import org.trade.agent.vo.InvitationVO;

import javax.validation.Valid;
import java.util.List;


@RestController
@AllArgsConstructor
@RequestMapping("agent/inviation")
@Api(value = "代理商后台邀请", tags = "代理商后台邀请")
public class ClientInvitationController extends BladeController {

	private final IInvitationService invitationService;


	@GetMapping("/invitationList")
	@ApiOperation(value = "代理商邀请列表", notes = "传入dto")
	public R<List<InvitationVO>> invitationList() {
		return R.data(invitationService.invitationList());
	}



}
