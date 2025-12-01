package org.trade.operation.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.core.tool.api.R;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.trade.operation.entity.OperationChannelRelayionEntity;
import org.trade.operation.service.IOperationChannelService;
import org.trade.operation.mapper.OperationChannelRelayionMapper;
import org.trade.operation.vo.OperationChannelRelayionVO;

import java.util.ArrayList;
import java.util.List;


@Service
public class OperationChannelServiceImpl extends ServiceImpl<OperationChannelRelayionMapper, OperationChannelRelayionEntity> implements IOperationChannelService {


	@Override
	public R<List<OperationChannelRelayionVO>> getChannelUser(List<Long> userIdList) {
		QueryWrapper<OperationChannelRelayionEntity> queryWrapper = new QueryWrapper<>();
		queryWrapper.in("client_id", userIdList);
		List<OperationChannelRelayionEntity> operationChannelRelayionEntities = baseMapper.selectList(queryWrapper);
		List<OperationChannelRelayionVO> relayionVOS = new ArrayList<>();
		if (!CollectionUtils.isEmpty(operationChannelRelayionEntities)) {
			operationChannelRelayionEntities.forEach(operationChannelRelayionEntity -> {
				OperationChannelRelayionVO operationChannelRelayionVO = new OperationChannelRelayionVO();
				BeanUtils.copyProperties(operationChannelRelayionEntity, operationChannelRelayionVO);
				relayionVOS.add(operationChannelRelayionVO);
			});
		}
		return R.data(relayionVOS);
	}

	@Override
	public List<OperationChannelRelayionVO> getChannelList() {
		return baseMapper.getChannelList();
	}
}
