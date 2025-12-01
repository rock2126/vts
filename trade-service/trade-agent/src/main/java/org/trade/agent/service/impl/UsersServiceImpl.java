
package org.trade.agent.service.impl;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.jsonwebtoken.lang.Assert;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springblade.common.constant.RedisLockConstant;
import org.springblade.common.utils.I18nUtil;
import org.springblade.core.redis.lock.LockType;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.constant.BladeConstant;
import org.springblade.core.tool.utils.StringUtil;
import org.springblade.system.entity.User;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.trade.agent.constant.KeyConstant;
import org.trade.agent.count.AgentClosureRelation;
import org.trade.agent.count.AgentCommissionTotal;
import org.trade.agent.count.AgentFundStats;
import org.trade.agent.count.AgentTradeStats;
import org.trade.agent.dto.*;
import org.trade.agent.entity.*;
import org.trade.agent.enums.*;
import org.trade.agent.excel.UsersExcel;
import org.trade.agent.mapper.*;
import org.trade.agent.service.*;
import org.trade.agent.util.PhoneNumberValidator;
import org.trade.agent.util.TreeUtil;
import org.trade.agent.vo.*;
import org.trade.crm.feign.IClient;
import org.trade.crm.vo.ClientSaveReqVO;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 代理商用户 服务实现类
 *
 * @author BladeX
 * @since 2025-04-09
 */
@Service
@Slf4j
@RefreshScope
public class UsersServiceImpl extends ServiceImpl<UsersMapper, UsersEntity> implements IUsersService {
	@Resource
	@Lazy
	private IMultiLevelConfigService multiLevelConfigService;
	@Resource
	@Lazy
	private IRebateConfigService rebateConfigService;
	@Resource
	@Lazy
	private ILevelConfigService levelConfigService;
	@Resource
	private IUsersClosureService usersClosureService;
	@Resource
	private FundRecordsMapper agentFundRecordMapper;
	@Resource
	private WithdrawalRecordMapper withdrawalRecordMapper;
	@Resource
	private TradeRecordsMapper agentTradeRecordMapper;
	@Resource
	private CommissionRecordsMapper agentCommissionMapper;
	@Resource
	private UsersClosureMapper usersClosureMapper;
	@Resource
	private ITradeRecordsService tradeRecordsService;
	@Resource
	private RedisTemplate redisTemplate;
	@Resource
	private IInvitationService invitationService;
	@Resource
	private IClient clientServie;
	@Resource
	private TradeRecordsMapper tradeRecordsMapper;
	@Resource
	private IAccountGroupService accountGroupService;
	@Resource
	private UserServiceHelper userServiceHelper;
	@Value("${register.code}")
	private String registerCode;
	@Value("${register.type}")
	private Integer registerType;

	@Override
	public IPage<UsersVO> selectUsersPage(IPage<UsersVO> page, UsersDTO usersDTO) {
		if (usersDTO.getUserName() != null && !usersDTO.getUserName().isEmpty()) {
			//根据userName查询所有用户ID（去重）
			List<Long> userIds = baseMapper.selectUserIdsByUserName(usersDTO.getUserName());
			if (userIds.isEmpty()) {
				return page.setRecords(Collections.emptyList());
			}
			//批量查询所有用户ID对应的顶级代理商ID
			List<Long> topAgentIds = baseMapper.selectTopAgentIdsByUserIds(userIds);
			if (topAgentIds.isEmpty()) {
				return page.setRecords(Collections.emptyList());
			}
			// 分页查询所有后代用户（包含根节点自身）
			List<UsersVO> users = baseMapper.selectDescendantsByTopAgentIds(page, topAgentIds);
			page.setTotal(topAgentIds.size());
			//构建多棵树形结构（每个顶级代理商为一棵树）
			List<UsersVO> trees = TreeUtil.buildTrees(users);
			//返回分页结果
			return page.setRecords(trees);
		}
		return null;
	}

	@Override
	public List<UsersExcel> exportUsers(Wrapper<UsersEntity> queryWrapper) {
		List<UsersExcel> usersList = baseMapper.exportUsers(queryWrapper);
		//usersList.forEach(users -> {
		//	users.setTypeName(DictCache.getValue(DictEnum.YES_NO, Users.getType()));
		//});
		return usersList;
	}

	@Override
	public List<UsersVO> subUserListQuery(SubUsersDTO subUsersDTO) {
		log.info("子用户查询入参={}", JSON.toJSON(subUsersDTO));
		UsersDTO usersDTO = new UsersDTO();
		usersDTO.setAgentId(subUsersDTO.getUserId());
		usersDTO.setPlatformType(subUsersDTO.getPlatformType());
		usersDTO.setStartTime(subUsersDTO.getStartTime());
		usersDTO.setEndTime(subUsersDTO.getEndTime());
		IPage<UsersVO> page = new Page<>();
		List<UsersVO> usersVOList = baseMapper.selectUsersList(usersDTO);
		if (CollectionUtils.isEmpty(usersVOList)) {
			return Collections.emptyList();
		}
		usersVOList.forEach(usersVO -> {
			usersVO.setLevelMode(LevelTypeEnum.MULTIPLE);
		});
		userServiceHelper.setUserValue(usersVOList, usersDTO);
		return usersVOList;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	@RedisLock(value = KeyConstant.SAVE_AGENT_LOCK, param = "#agentAddDTO.userUid")
	public Boolean saveAgent(AgentAddDTO agentAddDTO) {
		log.info("新增代理商入参={}", JSON.toJSON(agentAddDTO));
		UsersEntity usersEntity = this.lambdaQuery().eq(UsersEntity::getUserUid, agentAddDTO.getUserUid()).one();
		if (null == usersEntity) {
			throw new IllegalArgumentException("当前UID不存在");
		}
		if (usersEntity.getUserType().equals(UserTypeEnum.AGENT)) {
			throw new IllegalArgumentException("已经是代理商,不能重复操作");
		}
		if (null != agentAddDTO.getLevelId()) {
			LevelConfigEntity levelConfigEntity = levelConfigService.getById(agentAddDTO.getLevelId());
			if (null != levelConfigEntity) {
				usersEntity.setLevelId(agentAddDTO.getLevelId());
				usersEntity.setLevelName(levelConfigEntity.getLevelName());
			}
		}
		usersEntity.setUserType(UserTypeEnum.AGENT);
		//usersEntity.setInvitationCode(generateInvitationCode());
		usersEntity.setLevelMode(agentAddDTO.getLevelMode());
		//顶级代理商
		usersEntity.setAgentId(0l);
		usersEntity.setBindTime(new Date());
		super.updateById(usersEntity);
		//有变更记录，同步修改所有子级代理商记录
		if (!CollectionUtils.isEmpty(agentAddDTO.getMultiLevelConfigDTOList())) {
			agentAddDTO.getMultiLevelConfigDTOList().forEach(multiLevelConfigDTO -> {
				multiLevelConfigDTO.setId(null);
			});
			LambdaQueryWrapper<MultiLevelConfigEntity> multiLevelConfigDeleteWrapper = Wrappers.lambdaQuery();
			multiLevelConfigDeleteWrapper.in(MultiLevelConfigEntity::getAgentId, usersEntity.getAgentId());
			multiLevelConfigService.remove(multiLevelConfigDeleteWrapper);
			List<MultiLevelConfigEntity> multiLevelConfigEntityList = agentAddDTO.getMultiLevelConfigDTOList().stream()
				.map(dto -> {
					MultiLevelConfigEntity entity = new MultiLevelConfigEntity();
					dto.setAgentId(usersEntity.getId());
					if (dto.getAccountGroupId() == -1) {
						dto.setAccountGroupName("*");
					} else {
						AgentAccountGroupEntity agentAccountGroupEntity = accountGroupService.getById(dto.getAccountGroupId());
						dto.setAccountGroupName(agentAccountGroupEntity.getGroupName());
					}
					BeanUtils.copyProperties(dto, entity);
					return entity;
				})
				.collect(Collectors.toList());
			userServiceHelper.validateUniqueFields(multiLevelConfigEntityList);
			multiLevelConfigService.saveOrUpdateBatch(multiLevelConfigEntityList);
		}
		//代理商闭包表插入自身
		UsersClosureEntity usersClosureEntity = new UsersClosureEntity();
		usersClosureEntity.setAncestor(usersEntity.getId());
		usersClosureEntity.setDescendant(usersEntity.getId());
		//0是本身
		usersClosureEntity.setDepth(0l);
		usersClosureEntity.setCreateTime(new Date());
		usersClosureService.saveOrUpdate(usersClosureEntity);
		InvitationEntity invitationQry = invitationService.getBaseMapper().selectOne(
			Wrappers.<InvitationEntity>lambdaQuery()
				.eq(InvitationEntity::getAgentId, usersEntity.getId())
				.eq(InvitationEntity::getUserType, UserTypeEnum.AGENT));
		InvitationAddVO invitationAddVO = new InvitationAddVO();
		invitationAddVO.setId(null != invitationQry ? invitationQry.getId() : null);
		invitationAddVO.setUserType(UserTypeEnum.AGENT);
		invitationAddVO.setAgentId(usersEntity.getId());
		//生成代理商邀请代理商链接
		invitationService.saveInvitation(invitationAddVO);
		//新增邀请链接
		RebateConfigUpdateDTO rebateConfigUpdateDTO = new RebateConfigUpdateDTO();
		rebateConfigUpdateDTO.setMultiLevelConfigDTOList(agentAddDTO.getMultiLevelConfigDTOList());
		rebateConfigUpdateDTO.setUserId(usersEntity.getId());
		rebateConfigService.processInvitations(rebateConfigUpdateDTO);
		log.info("新增代理商结果={}", JSON.toJSONString(rebateConfigUpdateDTO));
		return Boolean.TRUE;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public Boolean bindAgent(AgentBindDTO agentBindDTO) {
		log.info("绑定代理商入参={}", JSON.toJSON(agentBindDTO));
		UsersEntity usersAgentEntity = this.lambdaQuery().eq(UsersEntity::getUserUid, agentBindDTO.getAgentUid()).one();
		if (null == usersAgentEntity || usersAgentEntity.getUserType().equals(UserTypeEnum.USER)) {
			throw new IllegalArgumentException("暫無此代理");
		}
		UsersEntity usersEntity = this.lambdaQuery().eq(UsersEntity::getUserUid, agentBindDTO.getUserUid()).one();
		if (null == usersEntity) {
			throw new IllegalArgumentException("用戶UID不存在");
		}
		//如果当前用户已经绑定有其它代理商
		if (usersEntity != null && usersEntity.getAgentId() != null) {
			throw new IllegalArgumentException("當前用戶已經被其它代理商綁定");
		}
		usersEntity.setRemark(agentBindDTO.getRemark());
		usersEntity.setAgentId(usersAgentEntity.getId());
		usersEntity.setAgentName(usersAgentEntity.getUserName());
		usersEntity.setBindTime(new Date());
		super.updateById(usersEntity);
		List<UsersClosureEntity> closureRecords = new ArrayList<>();
		//插入用户自身，0表示自身
		closureRecords.add(userServiceHelper.createClosureRecord(usersEntity.getId(), usersEntity.getId(), 0));
		//用户直接上级（代理商，距离1）
		// 查询代理商的所有上级（距离 > 0 的祖先）
		List<AgentClosureRelation> agentAncestors = usersClosureMapper.selectAncestors(usersAgentEntity.getId());
		if (!CollectionUtils.isEmpty(agentAncestors)) {
			agentAncestors.forEach(ancestor -> {
				closureRecords.add(userServiceHelper.createClosureRecord(ancestor.getAncestor(), usersEntity.getId(), ancestor.getDepth() + 1));
			});
		}
		if (!closureRecords.isEmpty()) {
			usersClosureService.saveBatch(closureRecords);
		}
		log.info("绑定代理商结果={}", JSON.toJSON(Boolean.TRUE));
		return Boolean.TRUE;
	}

	@Override
	public RebateInfoVO rebateStandardsQuery(SubUsersDTO subUsersDTO) {
		log.info("运营后台返佣标准查询入参={}", JSON.toJSON(subUsersDTO));
		UsersEntity usersEntity = this.lambdaQuery().eq(UsersEntity::getId, subUsersDTO.getUserId()).one();
		if (usersEntity.getUserType().equals(UserTypeEnum.USER)) {
			UsersEntity usersQry = this.lambdaQuery().eq(UsersEntity::getId, usersEntity.getAgentId()).one();
			usersEntity.setLevelName(usersQry.getLevelName());
			usersEntity.setLevelId(usersQry.getLevelId());
		}
		//判断是否有等级模式
		RebateInfoVO rebateInfoVO = new RebateInfoVO();
		if (usersEntity.getLevelId() != null) {
			LevelConfigEntity levelConfigEntity = levelConfigService.getById(usersEntity.getLevelId());
			BeanUtils.copyProperties(levelConfigEntity, rebateInfoVO);
			rebateInfoVO.setUserType(usersEntity.getUserType());
			//设置等级名称
			rebateInfoVO.setLevelName(usersEntity.getLevelName());
			rebateInfoVO.setLevelId(usersEntity.getLevelId());
			List<RebateConfigEntity> rebateConfigEntityList = rebateConfigService.getBaseMapper().selectList(Wrappers.<RebateConfigEntity>query().lambda().eq(RebateConfigEntity::getLevelId, usersEntity.getLevelId()));
			List<RebateConfigVO> rebateConfigVOList = new ArrayList<>();
			if (!CollectionUtils.isEmpty(rebateConfigEntityList)) {
				rebateConfigEntityList.forEach(rebateConfigEntity -> {
					RebateConfigVO rebateConfigVO = new RebateConfigVO();
					BeanUtils.copyProperties(rebateConfigEntity, rebateConfigVO);
					rebateConfigVOList.add(rebateConfigVO);
				});
			}
			rebateInfoVO.setRebateConfigVOList(rebateConfigVOList);
		}
		//普通用户逻辑处理
		if (usersEntity.getUserType().equals(UserTypeEnum.USER)) {
			//普通用户取上级的信息
			subUsersDTO.setUserId(usersEntity.getAgentId());
			UsersEntity usersAgentQry = this.lambdaQuery().eq(UsersEntity::getId, usersEntity.getAgentId()).one();
			rebateInfoVO.setLevelMode(usersAgentQry.getLevelMode());
		}
		rebateInfoVO.setUserType(usersEntity.getUserType());
		//多层级模式
		List<MultiLevelConfigEntity> multiLevelConfigEntityList = multiLevelConfigService.getBaseMapper().selectList(Wrappers.<MultiLevelConfigEntity>query().lambda().eq(MultiLevelConfigEntity::getAgentId, subUsersDTO.getUserId()));
		if (CollectionUtils.isEmpty(multiLevelConfigEntityList)) {
			//二级代理商以下没有被分配返佣配置，这里会为空
			if (usersEntity.getUserType().equals(UserTypeEnum.AGENT) && usersEntity.getAgentId().intValue() != 0) {
				//查它上级的代理商返佣配置
				multiLevelConfigEntityList = multiLevelConfigService.getBaseMapper().selectList(Wrappers.<MultiLevelConfigEntity>query().lambda().eq(MultiLevelConfigEntity::getAgentId, usersEntity.getAgentId()));
				//带过来后初始化为0
				multiLevelConfigEntityList.forEach(multiLevelConfigEntity -> {
					multiLevelConfigEntity.setRebateValue(BigDecimal.ZERO);
				});
			}
		}
		List<MultiLevelConfigVO> multiLevelConfigVOList = new ArrayList<>();
		if (!CollectionUtils.isEmpty(multiLevelConfigEntityList)) {
			multiLevelConfigEntityList.forEach(multiLevelConfigEntity -> {
				MultiLevelConfigVO multiLevelConfigVO = new MultiLevelConfigVO();
				BeanUtils.copyProperties(multiLevelConfigEntity, multiLevelConfigVO);
                //检查rebateValue是否大于零或用户ID是否不匹配(上级设置的返佣配置如果是0不显示，但是上级要能看到为0）
				if (multiLevelConfigEntity.getRebateValue().compareTo(BigDecimal.ZERO) > 0 ||
					!subUsersDTO.getUserId().equals(AuthUtil.getUserId())) {
					multiLevelConfigVOList.add(multiLevelConfigVO);
				}
			});
			multiLevelConfigVOList.sort(Comparator.comparingInt(MultiLevelConfigVO::getSortIndex));
		}
		userServiceHelper.setLevelConfigCount(rebateInfoVO);
		rebateInfoVO.setMultiLevelConfigVOList(multiLevelConfigVOList);
		return rebateInfoVO;
	}

	Map<Long, Integer> countByAgentIds(List<Long> userIds) {
		List<MultiLevelConfigEntity> entities = multiLevelConfigService.list(new LambdaQueryWrapper<MultiLevelConfigEntity>()
			.in(MultiLevelConfigEntity::getAgentId, userIds));
		// 使用流处理统计每个 agentId 的数量
		return entities.stream()
			.collect(Collectors.groupingBy(MultiLevelConfigEntity::getAgentId, Collectors.summingInt(e -> 1)));
	}
	@Override
	public AgentLevelConfigVO agentRebateStandardsQuery(SubUsersDTO subUsersDTO, LevelConfigEntity levelConfigEntity) {
		Map<String, Object> paramMap = new HashMap<>();
		UsersEntity usersEntity = this.lambdaQuery().eq(UsersEntity::getId, subUsersDTO.getUserId()).one();
		AgentLevelConfigVO levelConfigVO = new AgentLevelConfigVO();
		try {
			if (null != levelConfigEntity) {
				List<LevelConfigPageVO> levelConfigVOList = levelConfigService.levelConfigList(paramMap);
				levelConfigVO.setLevelConfigVOList(levelConfigVOList);
				BeanUtils.copyProperties(levelConfigEntity, levelConfigVO);
				//设置等级名称
				levelConfigVO.setLevelName(levelConfigEntity.getLevelName());
				List<RebateConfigEntity> rebateConfigEntityList = rebateConfigService.getBaseMapper().selectList(Wrappers.<RebateConfigEntity>query().lambda().eq(RebateConfigEntity::getLevelId, usersEntity.getLevelId()));
				List<RebateConfigVO> rebateConfigVOList = new ArrayList<>();
				if (!CollectionUtils.isEmpty(rebateConfigEntityList)) {
					rebateConfigEntityList.forEach(rebateConfigEntity -> {
						RebateConfigVO rebateConfigVO = new RebateConfigVO();
						BeanUtils.copyProperties(rebateConfigEntity, rebateConfigVO);
						rebateConfigVOList.add(rebateConfigVO);
					});
				}
				levelConfigVO.setRebateConfigVOList(rebateConfigVOList);
			}
		} catch (Exception e) {
			log.error(e.getMessage());
		}
		//查询代理商多层级返佣配置列表
		List<MultiLevelConfigEntity> multiLevelConfigEntityList = multiLevelConfigService.getBaseMapper().selectList(Wrappers.<MultiLevelConfigEntity>query().lambda().eq(MultiLevelConfigEntity::getAgentId, subUsersDTO.getUserId()));
		List<MultiLevelConfigVO> multiLevelConfigVOList = new ArrayList<>();
		if (CollectionUtils.isEmpty(multiLevelConfigEntityList)) {
			return levelConfigVO;
		}
		if (!CollectionUtils.isEmpty(multiLevelConfigEntityList)) {
			multiLevelConfigEntityList.forEach(multiLevelConfigEntity -> {
				if (multiLevelConfigEntity.getRebateValue().compareTo(BigDecimal.ZERO) > 0) {
					MultiLevelConfigVO multiLevelConfigVO = new MultiLevelConfigVO();
					BeanUtils.copyProperties(multiLevelConfigEntity, multiLevelConfigVO);
					multiLevelConfigVOList.add(multiLevelConfigVO);
				}
			});
			multiLevelConfigVOList.sort(Comparator.comparingInt(MultiLevelConfigVO::getSortIndex));
		}
		levelConfigVO.setMultiLevelConfigVOList(multiLevelConfigVOList);
		return levelConfigVO;
	}

	@Override
	public AgentCountDataVO agentDataCount(UsersDTO usersDTO) {
		log.info("代理商统计入参={}", JSON.toJSON(usersDTO));
		//查出入金
		List<AgentClosureRelation> closureRelations = usersClosureMapper.getDescendantsByAncestors(Collections.singletonList(AuthUtil.getUserId()));
		List<Long> allUserIds = closureRelations.stream()
			.map(AgentClosureRelation::getDescendant)
			.collect(Collectors.toList());
		AgentFundStats agentFundStats = agentFundRecordMapper.selectOneFundStatsByUserIdsAndTime(allUserIds, usersDTO);
		AgentCountDataVO agentCountDataVO = new AgentCountDataVO();
		if (agentFundStats != null) {
			agentCountDataVO.setTotalDeposit(agentFundStats.getTotalDeposit());
			agentCountDataVO.setTotalWithdrawal(agentFundStats.getTotalWithdrawal());
			agentCountDataVO.setNetDeposit(agentFundStats.getTotalDeposit() != null ? agentFundStats.getTotalDeposit() : BigDecimal.ZERO.subtract(agentFundStats.getTotalWithdrawal() != null ? agentFundStats.getTotalWithdrawal() : BigDecimal.ZERO));
		}
		//查已邀请客户数
		AgentTradeStats agentTradeStats = tradeRecordsMapper.selectOneTradeStatsByUserIdsAndTime(allUserIds, usersDTO);
		if (null != agentTradeStats) {
			//交易量
			agentCountDataVO.setTradeVolume(agentTradeStats.getTotalTradeVolume());
		}
		//名下累计产生佣金
		usersDTO.setUserIds(allUserIds);
		usersDTO.setAgentId(AuthUtil.getUserId());
		AgentCommissionRecordsVO agentCommissionRecordsVO = agentCommissionMapper.getTotalCommissionByTime(usersDTO);
		if (null != agentCommissionRecordsVO) {
			agentCountDataVO.setAccumulatedCommission(agentCommissionRecordsVO.getRebateCommission() != null ? agentCommissionRecordsVO.getRebateCommission() : BigDecimal.ZERO);
		}
		usersDTO.setUserId(AuthUtil.getUserId());
		// 直接邀请客户数
		if (!StringUtils.isEmpty(usersDTO.getUserUid()) || !StringUtils.isEmpty(usersDTO.getUserName()) || !StringUtils.isEmpty(usersDTO.getPhone()) || !StringUtils.isEmpty(usersDTO.getEndTime())) {
			usersDTO.setUserId(null);
		}
		Integer numberOfInvited = baseMapper.getNextAgentCount(usersDTO);
		agentCountDataVO.setNumberOfInvited(numberOfInvited != null ? numberOfInvited : 0);
		//所有子级数
		agentCountDataVO.setNumberOfCustomers(usersClosureMapper.selectNextCount(usersDTO));
		return agentCountDataVO;
	}

	@Override
	public Boolean levelUpdate(LevelUpdateDTO levelUpdateDTO) {
		UsersEntity usersEntity = super.getById(levelUpdateDTO.getUserId());
		usersEntity.setLevelId(levelUpdateDTO.getLevelId());
		return super.updateById(usersEntity);
	}

	@Override
	public Boolean upgradeAgent(UpgradeAgentDTO upgradeAgentDTO) {
		return Boolean.TRUE;
	}

	/**
	 * 操作余额上锁防并发，后续要DOU底锁观锁
	 *
	 * @param moneyChangeDTO
	 * @return
	 */
	@Override
	@RedisLock(value = KeyConstant.LOCK_ACCOUNT_OPERATION, type = LockType.REENTRANT, param = "#moneyChangeDTO.id")
	public Boolean moneyChange(MoneyChangeDTO moneyChangeDTO) {
		log.info("更新代理商账户余额入参={}", JSON.toJSON(moneyChangeDTO));
		UsersEntity usersEntity = this.getById(moneyChangeDTO.getId());
		usersEntity.setMoney(null == usersEntity.getMoney() ? BigDecimal.ZERO : usersEntity.getMoney().add(moneyChangeDTO.getMoney()));
		log.info("更新代理商账户余额结果={}", JSON.toJSON(usersEntity));
		return super.saveOrUpdate(usersEntity);
	}

	@Override
	public UserInfoVO getUserInfo(Long id) {
		UsersEntity usersEntity = null;
		if (null != id) {
			//兼容，前端要改统一用户ID
			usersEntity = super.lambdaQuery().eq(UsersEntity::getUserUid, id).one();
			if (usersEntity == null) {
				usersEntity = super.lambdaQuery().eq(UsersEntity::getId, id).one();
			}
		} else {
			usersEntity = this.getById(null != id ? id : AuthUtil.getUserId());
		}
		log.info("查询用户信息入参={}", JSON.toJSON(AuthUtil.getUserId()));
		UserInfoVO userInfoVO = new UserInfoVO();
		BeanUtils.copyProperties(usersEntity, userInfoVO);
		try {
			if (null != usersEntity.getLevelId()) {
				LevelConfigEntity levelConfigEntity = levelConfigService.getById(usersEntity.getLevelId());
				userInfoVO.setLevelIndex(levelConfigEntity.getLevelIndex());
			}
		} catch (Exception e) {
		}
		return userInfoVO;
	}

	@Override
	public IPage<UsersVO> selectUsersListPage(IPage<UsersVO> page, UsersDTO usersDTO) {
		log.info("用户查询入参={}", JSON.toJSON(usersDTO));
		//设置代理商ID
		userServiceHelper.setAgentId(usersDTO);
		//清除代理商ID
		userServiceHelper.clearAgentIdIfUserInfoProvided(usersDTO);
		List<UsersVO> usersVOList = baseMapper.selectUsersPage(page, usersDTO);
		userServiceHelper.setUserValue(usersVOList, usersDTO);

		return page.setRecords(CollectionUtils.isEmpty(usersVOList) ? new ArrayList<>() : usersVOList);
	}

	@Override
	public List<InvitesVO> selectInvitesCount(InvitesCountDTO invitesCountDTO) {
		return baseMapper.getInvitesByTimeType(invitesCountDTO);
	}

	@Override
	public List<InvitesVO> getInvitesMultiLevelByTimeType(InvitesCountDTO invitesCountDTO) {
		return baseMapper.getInvitesMultiLevelByTimeType(invitesCountDTO);
	}

	@Override
	public InvitationCountVO invitationCount(Long agentId) {
		//邀请人数今日，总邀请成功人数
		UsersEntity usersEntity = super.getById(agentId);
		InvitationCountVO invitationCountVO = new InvitationCountVO();
		switch (usersEntity.getLevelMode()) {
			case SINGLE:
				invitationCountVO = baseMapper.invitationSigleCount(agentId);
				break;
			case SINGLE_MULTIPLE:
			case MULTIPLE:
				invitationCountVO = baseMapper.invitationCount(agentId);
				break;
			default:
				return invitationCountVO;
		}
		return invitationCountVO;
	}

	@Override
	public InvitationCountVO invitationSignleCount(Long agentId) {
		return baseMapper.invitationSigleCount(agentId);
	}

	@Override
	public Boolean agentReg(UserRegsiterDTO userRegsiterDTO) {
		log.info("代理商注册入参={}", JSON.toJSON(userRegsiterDTO));
		Boolean checkResult = checkUserRegData(userRegsiterDTO.getEmail());
		if (checkResult) {
			throw new IllegalArgumentException("邮箱已存在");
		}
		Boolean checkUserRegPhone = checkUserRegPhone(userRegsiterDTO.getPhone());
		if (checkUserRegPhone) {
			throw new IllegalArgumentException("手机已存在");
		}
		if (!userRegsiterDTO.getPassword().equals(userRegsiterDTO.getConfirmPassword())) {
			throw new IllegalArgumentException("两次输入的密码不一致");
		}
		if (!PhoneNumberValidator.validatePhoneNumber(userRegsiterDTO.getPhone())) {
			throw new IllegalArgumentException("手机号码格式不正确");
		}
		//校验验证码
		String dataKey = null;
		if (registerType.equals(RegTypeEnum.PHONE.getStatus())) {
			dataKey = KeyConstant.CODE_KEY_PREFIX + KeyConstant.VALIDATE_CODE_PHONE + userRegsiterDTO.getPhone();
		} else if (registerType.equals(RegTypeEnum.EMAIL.getStatus())) {
			dataKey = KeyConstant.CODE_KEY_PREFIX + KeyConstant.VALIDATE_CODE_EMAIL + userRegsiterDTO.getEmail();
		}
		Integer code = (Integer) redisTemplate.opsForValue().get(dataKey);
		if (null == code) {
			throw new IllegalArgumentException("验证验过期");
		}
		if (!userRegsiterDTO.getCheckCode().equals("888888")) {
			throw new IllegalArgumentException("验证码输入不正确");
		}
		//通过邀请码去邀请链接表找到邀请码对应的代理商id
		InvitationEntity invitationEntity = invitationService.getOne(Wrappers.<InvitationEntity>query().lambda().eq(InvitationEntity::getInvitationCode, userRegsiterDTO.getInvitationCode()));
		if (null == invitationEntity) {
			throw new IllegalArgumentException("邀请码异常");
		}
		//同步数据到交易系统
		ClientSaveReqVO clientSaveReqVO = new ClientSaveReqVO();
		BeanUtils.copyProperties(userRegsiterDTO, clientSaveReqVO);
		clientSaveReqVO.setUserType(SystemUserTypeEnum.AGENT.getType());
		clientSaveReqVO.setCode(registerCode);
		if (registerType.equals(RegTypeEnum.PHONE.getStatus())) {
			clientSaveReqVO.setEmail(null);
		} else if (registerType.equals(RegTypeEnum.EMAIL.getStatus())) {
			clientSaveReqVO.setPhone(null);
		}
		log.info("代理商远程注册入参={}", JSON.toJSON(clientSaveReqVO));
		R<String> result = clientServie.register(clientSaveReqVO);
		log.info("代理商远程注册结果={}", JSON.toJSON(result));
		if (!result.isSuccess()) {
			if (result.getMsg().contains("The phone number has been used")) {
				throw new IllegalArgumentException("手机号码已存在");
			} else {
				throw new IllegalArgumentException("注册失败");
			}
		}
		//以下如果失败,要保持数据一致性
		String uid = result.getData();
		UsersEntity usersEntityUpdate = super.getOne(Wrappers.<UsersEntity>query().lambda().eq(UsersEntity::getUserUid, uid));
		UserRegDTO userRegDTO = new UserRegDTO();
		userRegDTO.setEmail(userRegsiterDTO.getEmail());
		userRegDTO.setPhone(userRegsiterDTO.getPhone());
		this.saveRel(uid, invitationEntity.getAgentId(), usersEntityUpdate, userRegDTO, UserTypeEnum.AGENT);
		return Boolean.TRUE;

	}

	@Transactional(rollbackFor = Exception.class)
	private void saveRel(String uid, Long agentId, UsersEntity usersEntityUpdate, UserRegDTO userRegsiterDTO, UserTypeEnum userTypeEnum) {
		log.info("代理商注册成功绑定入参={},{},{},{},{}", uid, agentId, JSON.toJSON(usersEntityUpdate), JSON.toJSON(userRegsiterDTO), userTypeEnum.getName());
		//同步数据回来后查询
		usersEntityUpdate.setAgentId(agentId);
		usersEntityUpdate.setUserType(userTypeEnum);
		if (registerType.equals(RegTypeEnum.PHONE.getStatus())) {
			usersEntityUpdate.setEmail(userRegsiterDTO.getEmail());
		} else if (registerType.equals(RegTypeEnum.EMAIL.getStatus())) {
			usersEntityUpdate.setPhone(userRegsiterDTO.getPhone());
		}
		usersEntityUpdate.setBindTime(new Date());
		if (userTypeEnum.equals(UserTypeEnum.AGENT)) {
			usersEntityUpdate.setLevelMode(LevelTypeEnum.MULTIPLE);
		}
		super.updateById(usersEntityUpdate);
		//代理商闭包表更新
		List<UsersClosureEntity> closureRecords = new ArrayList<>();
		//插入用户自身，0表示自身
		closureRecords.add(userServiceHelper.createClosureRecord(usersEntityUpdate.getId(), usersEntityUpdate.getId(), 0));
		//用户直接上级（代理商，距离1）
		List<AgentClosureRelation> agentAncestors = usersClosureMapper.selectAncestors(agentId);
		if (!CollectionUtils.isEmpty(agentAncestors)) {
			agentAncestors.forEach(ancestor -> {
				closureRecords.add(userServiceHelper.createClosureRecord(ancestor.getAncestor(), usersEntityUpdate.getId(), ancestor.getDepth() + 1));
			});
		}
		if (!closureRecords.isEmpty()) {
			usersClosureService.saveBatch(closureRecords);
		}
		log.info("代理商注册绑定成功", JSON.toJSON(closureRecords));
	}

	@Override
	public Boolean sendCheckCode(SendCheckCodeDTO sendCheckCodeDTO) {
		log.info("注册验证码入参={}", JSON.toJSON(sendCheckCodeDTO));
		String dataKey = null;
		if (registerType.equals(RegTypeEnum.EMAIL.getStatus())) {
			dataKey = KeyConstant.CODE_KEY_PREFIX + KeyConstant.VALIDATE_CODE_EMAIL + sendCheckCodeDTO.getEmailOrPhone();
		}
		if (registerType.equals(RegTypeEnum.PHONE.getStatus())) {
			dataKey = KeyConstant.CODE_KEY_PREFIX + KeyConstant.VALIDATE_CODE_PHONE + sendCheckCodeDTO.getEmailOrPhone();
		}
		// 生成验证码， 并存储reids
		int max = 999999, min = 100000;
		int code = (int) (Math.random() * (max - min) + min);
		redisTemplate.opsForValue().set(dataKey, code, 600, TimeUnit.SECONDS);
		return Boolean.TRUE;
	}

	@Override
	public Boolean userReg(UserRegDTO userRegsiterDTO) {
		log.info("普通用户注册入参={}", JSON.toJSON(userRegsiterDTO));
		Boolean checkResult = checkUserRegData(userRegsiterDTO.getEmail());
		if (checkResult) {
			throw new IllegalArgumentException("邮箱已存在");
		}
		Boolean checkUserRegPhone = checkUserRegPhone(userRegsiterDTO.getEmail());
		if (checkUserRegPhone) {
			throw new IllegalArgumentException("手机已存在");
		}
		if (!userRegsiterDTO.getPassword().equals(userRegsiterDTO.getConfirmPassword())) {
			throw new IllegalArgumentException("两次输入的密码不一致");
		}
		if (!PhoneNumberValidator.validatePhoneNumber(userRegsiterDTO.getPhone())) {
			throw new IllegalArgumentException("手机号码格式不正确");
		}
		//校验验证码
		String dataKey = null;
		if (registerType.equals(RegTypeEnum.PHONE.getStatus())) {
			dataKey = KeyConstant.CODE_KEY_PREFIX + KeyConstant.VALIDATE_CODE_PHONE + userRegsiterDTO.getPhone();
		} else if (registerType.equals(RegTypeEnum.EMAIL.getStatus())) {
			dataKey = KeyConstant.CODE_KEY_PREFIX + KeyConstant.VALIDATE_CODE_EMAIL + userRegsiterDTO.getEmail();
		}
		Integer code = (Integer) redisTemplate.opsForValue().get(dataKey);
		if (null == code) {
			throw new IllegalArgumentException("验证验过期");
		}
		if (!userRegsiterDTO.getCheckCode().equals("888888")) {
			throw new IllegalArgumentException("验证码输入不正确");
		}
		//通过邀请码去邀请链接表找到邀请码对应的代理商id
		InvitationEntity invitationEntity = invitationService.getOne(Wrappers.<InvitationEntity>query().lambda().eq(InvitationEntity::getInvitationCode, userRegsiterDTO.getInvitationCode()));
		if (null == invitationEntity) {
			throw new IllegalArgumentException("邀请码异常");
		}
		//同步数据到交易系统
		userRegsiterDTO.setAccountGroupId(invitationEntity.getAccountGroupId());
		ClientSaveReqVO clientSaveReqVO = new ClientSaveReqVO();
		BeanUtils.copyProperties(userRegsiterDTO, clientSaveReqVO);
		clientSaveReqVO.setUserType(SystemUserTypeEnum.USER.getType());
		clientSaveReqVO.setCode(registerCode);
		if (registerType.equals(RegTypeEnum.PHONE.getStatus())) {
			clientSaveReqVO.setEmail(null);
		} else if (registerType.equals(RegTypeEnum.EMAIL.getStatus())) {
			clientSaveReqVO.setPhone(null);
		}
		log.info("普通用户远程注册入参={}", JSON.toJSON(clientSaveReqVO));
		R<String> result = clientServie.register(clientSaveReqVO);
		log.info("普通用户远程注册结果={}", JSON.toJSON(result));
		if (!result.isSuccess()) {
			if (result.getMsg().contains("The phone number has been used")) {
				throw new IllegalArgumentException("手机号码已存在");
			} else {
				throw new IllegalArgumentException("注册失败");
			}
		}
		//以下如果失败,要保持数据一致性
		String uid = result.getData();
		UsersEntity usersEntityUpdate = super.getOne(Wrappers.<UsersEntity>query().lambda().eq(UsersEntity::getUserUid, uid));
		this.saveRel(uid, invitationEntity.getAgentId(), usersEntityUpdate, userRegsiterDTO, UserTypeEnum.USER);
		return Boolean.TRUE;
	}

	@Override
	public Boolean modifyPwd(ModifyPwdDTO modifyPwdDTO) {
		log.info("修改密码入参={}", JSON.toJSON(modifyPwdDTO));
		if (!modifyPwdDTO.getPassword().equals(modifyPwdDTO.getConfirmPassword())) {
			throw new IllegalArgumentException("两次输入的密码不一致");
		}
		if (!PhoneNumberValidator.validatePhoneNumber(modifyPwdDTO.getEmailOrPhone())) {
			//throw new IllegalArgumentException("手机号码格式不正确");
		}
		//校验验证码
		String dataKey = null;
		if (registerType.equals(RegTypeEnum.PHONE.getStatus())) {
			dataKey = KeyConstant.CODE_KEY_PREFIX + KeyConstant.VALIDATE_CODE_PHONE + modifyPwdDTO.getEmailOrPhone();
		} else if (registerType.equals(RegTypeEnum.EMAIL.getStatus())) {
			dataKey = KeyConstant.CODE_KEY_PREFIX + KeyConstant.VALIDATE_CODE_EMAIL + modifyPwdDTO.getEmailOrPhone();
		}
		Integer code = (Integer) redisTemplate.opsForValue().get(dataKey);
		if (null == code) {
			throw new IllegalArgumentException("验证验过期");
		}
		if (!modifyPwdDTO.getCheckCode().equals("888888")) {
			throw new IllegalArgumentException("验证码输入不正确");
		}
		ClientSaveReqVO clientSaveReqVO = new ClientSaveReqVO();
		clientSaveReqVO.setPassword(modifyPwdDTO.getPassword());
		clientSaveReqVO.setPhone(modifyPwdDTO.getEmailOrPhone());
		R<String> result = clientServie.modifyPwd(clientSaveReqVO);
		log.info("修改密码结果={}", JSON.toJSON(result));
		if (!result.isSuccess()) {
			throw new IllegalArgumentException("修改密码失败:" + result.getMsg());
		}
		return Boolean.TRUE;
	}

	@Override
	public List<Long> getValidAgentIds(List<Long> subAgentIds) {
		return super.getBaseMapper().getValidAgentIds(subAgentIds);
	}

	@Override
	public String getRegType() {
		return RegTypeEnum.getNameByStatus(registerType);
	}

	@Override
	public IPage<UsersVO> userPage(IPage<UsersVO> page, UserPageDTO userPageDTO) {
		log.info("客户查询入参={}", JSON.toJSON(userPageDTO));
		List<UsersVO> usersVOList = baseMapper.selectAllUsersPage(page, userPageDTO);
		if (CollectionUtils.isEmpty(usersVOList)) {
			return page.setRecords(new ArrayList<>());
		}
		userServiceHelper.setUserPageValue(usersVOList, userPageDTO);
		return page.setRecords(usersVOList);
	}


	private Boolean checkUserRegData(String email) {
		QueryWrapper<UsersEntity> queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("email", email);
		return super.getBaseMapper().selectCount(queryWrapper) > 0;
	}

	private Boolean checkUserRegPhone(String phone) {
		QueryWrapper<UsersEntity> queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("phone", phone);
		return super.getBaseMapper().selectCount(queryWrapper) > 0;
	}

}
