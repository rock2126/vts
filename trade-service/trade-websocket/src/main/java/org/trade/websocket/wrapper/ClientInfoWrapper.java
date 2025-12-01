package org.trade.websocket.wrapper;

import org.springblade.core.mp.support.BaseEntityWrapper;
import org.springblade.core.tool.utils.BeanUtil;
import org.trade.websocket.enmus.OnlineStatus;
import org.trade.websocket.entity.ClientInfo;
import org.trade.websocket.vo.ClientInfoVO;

import java.util.Objects;

public class ClientInfoWrapper extends BaseEntityWrapper<ClientInfo, ClientInfoVO> {

	public static ClientInfoWrapper build() {
		return new ClientInfoWrapper();
	}

	@Override
	public ClientInfoVO entityVO(ClientInfo entity) {
		ClientInfoVO clientInfoVO = Objects.requireNonNull(BeanUtil.copy(entity, ClientInfoVO.class));
		clientInfoVO.setStatusName(OnlineStatus.getName(entity.getStatus()));
		return clientInfoVO;
	}
}
