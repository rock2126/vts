package org.trade.operation.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.core.tool.api.R;
import org.trade.operation.entity.OperationChannelRelayionEntity;
import org.trade.operation.vo.OperationChannelRelayionVO;

import java.util.List;

public interface IOperationChannelService extends IService<OperationChannelRelayionEntity> {


	R<List<OperationChannelRelayionVO>> getChannelUser(List<Long> userIdList);


	List<OperationChannelRelayionVO> getChannelList();
}
