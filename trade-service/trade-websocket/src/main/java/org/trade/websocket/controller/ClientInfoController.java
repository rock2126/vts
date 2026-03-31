package org.trade.websocket.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.secure.annotation.PreAuth;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.constant.RoleConstant;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.RandomType;
import org.springblade.core.tool.utils.StringUtil;
import org.trade.websocket.enmus.OnlineStatus;
import org.trade.websocket.enmus.P2PContentType;
import org.trade.websocket.entity.ClientInfo;
import org.trade.websocket.service.IClientInfoService;
import org.trade.websocket.vo.ClientInfoVO;
import org.trade.websocket.wrapper.ClientInfoWrapper;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/client-info")
@Tag(name = "客户端信息管理", name = "客户端信息")
public class ClientInfoController extends BladeController {

	private final IClientInfoService clientInfoService;

	/**
	 * 列表
	 * @param clientInfo
	 * @param query
	 * @return
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 1)
	@Operation(summary = "分页", description = "")
	public R<IPage<ClientInfoVO>> list(ClientInfo clientInfo, Query query) {
		// 只查看在线的
		clientInfo.setStatus(OnlineStatus.ONLINE.getCode());
		IPage<ClientInfo> pages = clientInfoService.page(Condition.getPage(query), Condition.getQueryWrapper(clientInfo));
		return R.data(ClientInfoWrapper.build().pageVO(pages));
	}

	/**
	 * 在线状态 字典
	 *
	 * @return
	 */
	@GetMapping("/dict/online")
	@ApiOperationSupport(order = 2)
	@Operation(summary = "多终端 字典", description = "")
	public R selectMoreClient() {
		return R.data(OnlineStatus.getDict());
	}


	@GetMapping("/dict/p2p/type")
	@ApiOperationSupport(order = 3)
	@Operation(summary = "P2P消息类型 字典", description = "")
	public R selectP2PMessageType() {
		return R.data(P2PContentType.getDict());
	}

	@PostMapping("send/p2p/force-logout")
	@ApiOperationSupport(order = 4)
	@Operation(summary = "强制下线", description = "")
	public R forceLogoutMessage(String ids) {
		if (Func.isEmpty(ids)) {
			return R.fail("非法请求参数！");
		}
		return R.status(clientInfoService.sendForceLogoutMessage(AuthUtil.getTenantId(), ids));
	}

	@PostMapping("send/p2p/param-setting")
	@ApiOperationSupport(order = 5)
	@Operation(summary = "参数设置", description = "")
	public R paramSettingMessage(String ids, String content) {
		if (Func.isAnyBlank(ids, content)) {
			return R.fail("非法请求参数！");
		}
		return R.status(clientInfoService.paramSettingMessage(AuthUtil.getTenantId(), ids, content));
	}

	@PostMapping("send/p2p/chat")
	@ApiOperationSupport(order = 5)
	@Operation(summary = "聊天消息", description = "用户ID、消息内容")
	public R sendChatMessage(String id, String content) {
		if (Func.isAnyBlank(id, content)) {
			return R.fail("非法请求参数！");
		}
		return R.status(clientInfoService.sendChatMessage(AuthUtil.getTenantId(), id, content));
	}

	@PostMapping("/send/market")
	@ApiOperationSupport(order = 6)
	@Operation(summary = "发送行情数据", description = "")
	public R sendMarketMessage(String msgId, String msgBody) {
		return R.status(clientInfoService.sendMarketMessage(msgId, msgBody));
	}

	@PostMapping("/test/send/big-screen")
	@ApiOperationSupport(order = 6)
	@Operation(summary = "测试-大屏消息", description = "")
	public R testSendChatMessage() {
		Map<String, Object> onlineUserNum = new HashMap<>();
		onlineUserNum.put("num", StringUtil.random(3, RandomType.INT));

		return R.status(clientInfoService.sendBigScreenMessage(AuthUtil.getTenantId(), onlineUserNum));
	}

	@PostMapping("/send/sendPaymentOrderStatus")
	@ApiOperationSupport(order = 7)
	@Operation(summary = "发送支付订单状态", description = "")
	public R sendPaymentOrderStatus(String msgId, String msgBody) {
		return R.status(clientInfoService.sendPaymentOrderStatus(msgId, msgBody));
	}

}
