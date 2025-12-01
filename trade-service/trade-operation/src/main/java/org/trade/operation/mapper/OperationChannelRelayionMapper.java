package org.trade.operation.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.trade.operation.entity.OperationChannelRelayionEntity;
import org.trade.operation.vo.OperationChannelRelayionVO;

import java.util.List;

public interface OperationChannelRelayionMapper extends BaseMapper<OperationChannelRelayionEntity> {


	List<OperationChannelRelayionVO> getChannelList();
}
