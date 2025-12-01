
package org.trade.activity.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.trade.activity.dto.FirstDepositConfigDTO;
import org.trade.activity.entity.FirstDepositConfigEntity;
import org.trade.activity.mapper.FirstDepositConfigMapper;
import org.trade.activity.service.IFirstDepositConfigService;
import org.trade.activity.vo.FirstDepositConfigVO;

import java.util.Date;


@Service
@Slf4j
public class FirstDepositConfigServiceImpl extends ServiceImpl<FirstDepositConfigMapper, FirstDepositConfigEntity> implements IFirstDepositConfigService {

	@Autowired
	private FirstDepositConfigMapper firstDepositConfigMapper;

	@Override
	public FirstDepositConfigVO firstDepositConfigQuery() {
		return firstDepositConfigMapper.firstDepositConfigQuery();
	}

	@Override
	public Boolean saveOrUpdate(FirstDepositConfigDTO firstDepositConfigDTO) {
		FirstDepositConfigEntity firstDepositConfigEntity = new FirstDepositConfigEntity();
		BeanUtils.copyProperties(firstDepositConfigDTO, firstDepositConfigEntity);
		firstDepositConfigEntity.setVarietyRewards(JSON.toJSONString(firstDepositConfigDTO.getVarietyRewards()));
		if (firstDepositConfigDTO.getId() == null) {
			firstDepositConfigEntity.setCreateTime(new Date());
		}
		return super.saveOrUpdate(firstDepositConfigEntity);
	}
}
