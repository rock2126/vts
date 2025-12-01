
package org.trade.agent.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.trade.agent.entity.AgentAccountGroupEntity;
import org.trade.agent.vo.AgentAccountGroupVO;
import org.trade.agent.excel.AccountGroupExcel;
import org.trade.agent.mapper.AccountGroupMapper;
import org.trade.agent.service.IAccountGroupService;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.core.mp.base.BaseServiceImpl;
import java.util.List;

/**
 * 账户组 服务实现类
 *
 * @author BladeX
 * @since 2025-04-09
 */
@Service
@Slf4j
public class AccountGroupServiceImpl extends ServiceImpl<AccountGroupMapper, AgentAccountGroupEntity> implements IAccountGroupService {

	@Override
	public IPage<AgentAccountGroupVO> selectAccountGroupPage(IPage<AgentAccountGroupVO> page, AgentAccountGroupVO accountGroup) {
		return page.setRecords(baseMapper.selectAccountGroupPage(page, accountGroup));
	}

	@Override
	public List<AccountGroupExcel> exportAccountGroup(Wrapper<AgentAccountGroupEntity> queryWrapper) {
		List<AccountGroupExcel> accountGroupList = baseMapper.exportAccountGroup(queryWrapper);
		//accountGroupList.forEach(accountGroup -> {
		//	accountGroup.setTypeName(DictCache.getValue(DictEnum.YES_NO, AccountGroup.getType()));
		//});
		return accountGroupList;
	}


}
