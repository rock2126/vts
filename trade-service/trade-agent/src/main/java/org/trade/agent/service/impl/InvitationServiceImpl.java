
package org.trade.agent.service.impl;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.secure.utils.AuthUtil;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.trade.agent.entity.AgentAccountGroupEntity;
import org.trade.agent.entity.InvitationEntity;
import org.trade.agent.enums.UserTypeEnum;
import org.trade.agent.mapper.InvitationMapper;
import org.trade.agent.service.IAccountGroupService;
import org.trade.agent.service.IInvitationService;
import org.trade.agent.util.InvitationCode;
import org.trade.agent.util.ShortLinkGenerator;
import org.trade.agent.vo.InvitationAddVO;
import org.trade.agent.vo.InvitationVO;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


@Service
@Slf4j
public class InvitationServiceImpl extends ServiceImpl<InvitationMapper, InvitationEntity> implements IInvitationService {

	@Resource
	private InvitationMapper invitationMapper;

	@Resource
	private IAccountGroupService accountGroupService;

	@Override
	public List<InvitationVO> invitationList() {
		log.info("查看邀请链接={}", JSON.toJSON(AuthUtil.getUserId()));
		List<InvitationVO> invitationVOS = new ArrayList<>();
		List<InvitationEntity> invitationEntityList = invitationMapper.selectList(Wrappers.<InvitationEntity>query().lambda().eq(InvitationEntity::getAgentId, AuthUtil.getUserId()));
		if (CollectionUtils.isEmpty(invitationEntityList)) {
			return invitationVOS;
		}
		invitationEntityList.forEach(invitationEntity -> {
			InvitationVO invitationVO = new InvitationVO();
			//invitationVO.setInvitationLink("?code=" + ShortLinkGenerator.encryptParam(param));
			if (invitationEntity.getUserType().equals(UserTypeEnum.USER)) {
				invitationVO.setInvitationLink("?invitationCode=" + invitationEntity.getInvitationCode() + "&accountGroupName=" + invitationEntity.getAccountGroupName());
			} else {
				invitationVO.setInvitationLink("?invitationCode=" + invitationEntity.getInvitationCode());
			}
			BeanUtils.copyProperties(invitationEntity, invitationVO);
			invitationVOS.add(invitationVO);
		});
		return invitationVOS;
	}

	@Override
	public Boolean saveInvitation(InvitationAddVO invitationAddVO) {
		// 将字符串转换为 List<Long>
		List<Long> accountGroupIdList = Collections.singletonList(invitationAddVO.getAccountGroupId());
		if (CollectionUtils.isEmpty(accountGroupIdList)) {
			throw new IllegalStateException("账户组不能为空");
		}
		//查询账户组实体
		List<AgentAccountGroupEntity> accountGroupEntityList = accountGroupService.getBaseMapper().selectList(
			new QueryWrapper<AgentAccountGroupEntity>().in("id", accountGroupIdList).eq("is_simulate", 0)
		);
		//转换为 Map<Long, String>
		Map<Long, String> accountGroupMap = accountGroupEntityList.stream()
			.collect(Collectors.toMap(
				AgentAccountGroupEntity::getId,
				AgentAccountGroupEntity::getGroupName
			));
		//创建 InvitationEntity 并复制属性
		InvitationEntity invitationEntity = new InvitationEntity();
		BeanUtils.copyProperties(invitationAddVO, invitationEntity);
		// 构建账户组名称
		String groupAccountName = accountGroupIdList.stream()
			.map(accountGroupMap::get)
			.filter(name -> name != null)
			.collect(Collectors.joining(","));
		invitationEntity.setAccountGroupName(groupAccountName);
		if (invitationAddVO.getId() == null) {
			invitationEntity.setInvitationCode(InvitationCode.generateInvitationCode());
		}
		invitationEntity.setAgentId(invitationAddVO.getAgentId());
		invitationEntity.setId(invitationAddVO.getId());
		try {
			// 插入或更新数据库
			return saveOrUpdate(invitationEntity);
		} catch (Exception e) {
			log.error("新增邀请链接失败={}", e.getMessage());
			// 处理异常
			throw new IllegalArgumentException("操作失败");
		}
	}

	@Override
	public InvitationVO getAgentInviationLink() {
		log.info("查看邀请链接");
		InvitationEntity invitationEntity = invitationMapper.selectOne(Wrappers.<InvitationEntity>query().lambda().eq(InvitationEntity::getAgentId, 0));
		if (null != invitationEntity) {
			InvitationVO invitationVO = new InvitationVO();
			invitationVO.setInvitationLink(invitationEntity.getInvitationCode());
			return invitationVO;
		}
		return new InvitationVO();
	}

}
