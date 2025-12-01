package org.trade.operation.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.trade.operation.entity.StatUserEntity;
import org.trade.operation.mapper.StatUserMapper;
import org.trade.operation.service.IStatUserService;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 用户统计 service impl
 * Created by lwb on 2024/8/9.
 */
@Service
public class StatUserServiceImpl extends ServiceImpl<StatUserMapper, StatUserEntity> implements IStatUserService {
	@Override
	public StatUserEntity findStatUserDay(String currentDate) {
		StatUserEntity  statUserEntity=super.baseMapper.findStatUserDay(currentDate);
		if(null!=statUserEntity){
			statUserEntity.setTotalWithdraw(statUserEntity.getTotalWithdraw().abs().subtract(statUserEntity.getTotalWithdrawBack()));
		}
		return statUserEntity;
	}

	@Override
	public StatUserEntity findByDateStr(String str) {
		return super.baseMapper.findByDateStr(str);
	}

	@Override
	public StatUserEntity findStatUserMonth() {
		StatUserEntity  statUserEntity=baseMapper.findStatUserMonth();
		if(null!=statUserEntity){
			statUserEntity.setTotalWithdraw(statUserEntity.getTotalWithdraw().abs().subtract(statUserEntity.getTotalWithdrawBack()));
		}
		return statUserEntity;
	}

	@Override
	public IPage<StatUserEntity> findStatUserByPage(IPage<StatUserEntity> page, Map map) {
		List<StatUserEntity> statUserEntityList = baseMapper.findStatUserByPage(page, map);
		if (!CollectionUtils.isEmpty(statUserEntityList)) {
			statUserEntityList.forEach(statUserEntity -> {
				try{
					statUserEntity.setNetValue(statUserEntity.getNetValue().subtract(statUserEntity.getPlatformProfit()));
				}catch (Exception e){

				}
			});
		}
		if (CollectionUtils.isEmpty(statUserEntityList)) {
			statUserEntityList = new ArrayList<StatUserEntity>();
		}
		return page.setRecords(statUserEntityList);
	}

}
