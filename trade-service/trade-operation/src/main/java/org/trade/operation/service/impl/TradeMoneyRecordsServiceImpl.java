package org.trade.operation.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.tool.api.R;
import org.springblade.system.entity.User;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.trade.crm.entity.KycAuthEntity;
import org.trade.crm.feign.IClient;
import org.trade.crm.vo.UserDetailVO;
import org.trade.operation.entity.TradeMoneyRecordsEntity;
import org.trade.operation.feign.IOperationChannelClient;
import org.trade.operation.mapper.TradeMoneyRecordsMapper;
import org.trade.operation.service.ITradeMoneyRecordsService;
import org.trade.operation.vo.OperationChannelRelayionVO;
import org.trade.operation.vo.StatMoneyVO;
import org.trade.operation.dto.DepositOrderDetailReqDTO;
import org.trade.operation.dto.DepositOrderReqDTO;
import org.trade.operation.dto.WithdrawalOrderDetailReqDTO;
import org.trade.operation.dto.WithdrawalOrderReqDTO;
import org.trade.operation.vo.DepositOrderCPageVO;
import org.trade.operation.vo.DepositOrderDetailCPageVO;
import org.trade.operation.vo.WithdrawalOrderCPageVO;
import org.trade.operation.vo.WithdrawalOrderDetailCPageVO;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Created by lwb on 2024/8/31.
 */
@Service
public class TradeMoneyRecordsServiceImpl extends ServiceImpl<TradeMoneyRecordsMapper, TradeMoneyRecordsEntity> implements ITradeMoneyRecordsService {

	@Resource
	private IOperationChannelClient operationChannelClient;


	@Resource
	private IClient clientService;
	@Override
	public IPage<TradeMoneyRecordsEntity> findAllByMoneyByPage(IPage<TradeMoneyRecordsEntity> page, Map map) {
		return page.setRecords(super.baseMapper.findAllByMoneyByPage(page,map));
	}

	@Override
	public StatMoneyVO findStatMoney(Map map) {
		StatMoneyVO statMoneyVO=super.baseMapper.findStatMoney(map);
		if(null!=statMoneyVO){
			statMoneyVO.setTotalWithdraw(statMoneyVO.getTotalWithdraw().subtract(statMoneyVO.getTotalWithdrawBack()));
			statMoneyVO.setNetBalance(statMoneyVO.getTotalAmount().subtract(statMoneyVO.getTotalWithdraw()));
		}
		return statMoneyVO;
	}

	@Override
	public Page<DepositOrderCPageVO> depositCrmOrderPageList(IPage<DepositOrderCPageVO> page,DepositOrderReqDTO depositOrderReqDTO) {
		List<DepositOrderCPageVO> depositOrderCPageVOList = baseMapper.selectDepositUerOrderPage(page, depositOrderReqDTO);
		if (!CollectionUtils.isEmpty(depositOrderCPageVOList)) {
			//拼装渠道信息
			List<Long> userIdList = depositOrderCPageVOList.stream().map(DepositOrderCPageVO::getUserId).collect(Collectors.toList());
			R<List<OperationChannelRelayionVO>> channelUserListR = operationChannelClient.getChannelListByUserIdList(userIdList);
			List<OperationChannelRelayionVO> operationChannelRelayionVOS = channelUserListR.getData();
			Map<Long, Long> resultMap = new HashMap<>();
			mappingOperationChannelUser(operationChannelRelayionVOS, resultMap);
			//拼装用户信息
			R<UserDetailVO> userDetailVOR = clientService.getUserDetailList(userIdList);
			Map<Long, Object> userKycInfoMap = new HashMap<>();
			mappingUserKycInfo(userDetailVOR.getData(), userKycInfoMap);
			depositOrderCPageVOList.forEach(depositOrderCPageVO -> {
				//获取用户渠道
				Long channelId = resultMap.get(depositOrderCPageVO.getUserId());
				depositOrderCPageVO.setChannelId(null != channelId ? channelId : null);
				//获取用户KYC信息
				KycAuthEntity kycAuthEntity = (KycAuthEntity) userKycInfoMap.get(depositOrderCPageVO.getUserId());
				if (null != kycAuthEntity) {
					depositOrderCPageVO.setLastName(kycAuthEntity.getLastName());
					depositOrderCPageVO.setFirstName(kycAuthEntity.getFirstName());
				}
			});
		}
		page.setRecords(depositOrderCPageVOList);
		return (Page<DepositOrderCPageVO>) page;
	}

	@Override
	public Page<DepositOrderDetailCPageVO> depositOrderDetailPageList(IPage<DepositOrderDetailCPageVO> page,DepositOrderDetailReqDTO depositOrderDetailReqDTO) {
		List<DepositOrderDetailCPageVO> depositOrderDetailCPageVOList = baseMapper.selectDepositOrderUserDetailPage(page, depositOrderDetailReqDTO);
		if (!CollectionUtils.isEmpty(depositOrderDetailCPageVOList)) {
			//拼装渠道信息
			List<Long> userIdList = depositOrderDetailCPageVOList.stream().map(DepositOrderDetailCPageVO::getUserId).collect(Collectors.toList());
			R<List<OperationChannelRelayionVO>> channelUserListR = operationChannelClient.getChannelListByUserIdList(userIdList);
			List<OperationChannelRelayionVO> operationChannelRelayionVOS = channelUserListR.getData();
			Map<Long, Long> resultMap = new HashMap<>();
			mappingOperationChannelUser(operationChannelRelayionVOS, resultMap);
			//拼装用户信息
			R<UserDetailVO> userDetailVOR = clientService.getUserDetailList(userIdList);
			Map<Long, Object> userKycInfoMap = new HashMap<>();
			mappingUserKycInfo(userDetailVOR.getData(), userKycInfoMap);
			Map<Long, Object> userInfoMap = new HashMap<>();
			mappingUserInfo(userDetailVOR.getData(), userInfoMap);
			depositOrderDetailCPageVOList.forEach(depositOrderDetailCPageVO -> {
				//获取用户渠道
				Long channelId = resultMap.get(depositOrderDetailCPageVO.getUserId());
				depositOrderDetailCPageVO.setChannelId(null != channelId ? channelId : null);
				//获取用户KYC信息
				KycAuthEntity kycAuthEntity = (KycAuthEntity) userKycInfoMap.get(depositOrderDetailCPageVO.getUserId());
				if (null != kycAuthEntity) {
					depositOrderDetailCPageVO.setLastName(kycAuthEntity.getLastName());
					depositOrderDetailCPageVO.setFirstName(kycAuthEntity.getFirstName());
				}
				//获取用户基础信息
				User user = (User) userInfoMap.get(depositOrderDetailCPageVO.getUserId());
				if (null != user) {
					depositOrderDetailCPageVO.setPhone(user.getPhone());
					depositOrderDetailCPageVO.setEmail(user.getEmail());
					depositOrderDetailCPageVO.setRegTime(user.getCreateTime());
				}
			});
		}
		return (Page<DepositOrderDetailCPageVO>) page.setRecords(depositOrderDetailCPageVOList);
	}

	@Override
	public Page<WithdrawalOrderCPageVO> withdrawalCrmOrderPageList(IPage<WithdrawalOrderCPageVO> page,WithdrawalOrderReqDTO withdrawalOrderReqDTO) {
		List<WithdrawalOrderCPageVO> withdrawalOrderPageVOList = baseMapper.selectWithdrawalOrderCPage(page, withdrawalOrderReqDTO);
		if (!CollectionUtils.isEmpty(withdrawalOrderPageVOList)) {
			//拼装渠道信息
			List<Long> userIdList = withdrawalOrderPageVOList.stream().map(WithdrawalOrderCPageVO::getUserId).collect(Collectors.toList());
			R<List<OperationChannelRelayionVO>> channelUserListR = operationChannelClient.getChannelListByUserIdList(userIdList);
			List<OperationChannelRelayionVO> operationChannelRelayionVOS = channelUserListR.getData();
			Map<Long, Long> resultMap = new HashMap<>();
			mappingOperationChannelUser(operationChannelRelayionVOS, resultMap);
			//拼装用户信息
			R<UserDetailVO> userDetailVOR = clientService.getUserDetailList(userIdList);
			Map<Long, Object> userKycInfoMap = new HashMap<>();
			mappingUserKycInfo(userDetailVOR.getData(), userKycInfoMap);
			withdrawalOrderPageVOList.forEach(withdrawalOrderCPageVO -> {
				//获取用户渠道
				Long channelId = resultMap.get(withdrawalOrderCPageVO.getUserId());
				withdrawalOrderCPageVO.setChannelId(null != channelId ? channelId : null);
				//获取用户KYC信息
				KycAuthEntity kycAuthEntity = (KycAuthEntity) userKycInfoMap.get(withdrawalOrderCPageVO.getUserId());
				if (null != kycAuthEntity) {
					withdrawalOrderCPageVO.setLastName(kycAuthEntity.getLastName());
					withdrawalOrderCPageVO.setFirstName(kycAuthEntity.getFirstName());
				}
			});
		}
		return (Page<WithdrawalOrderCPageVO>) page.setRecords(withdrawalOrderPageVOList);
	}

	@Override
	public Page<WithdrawalOrderDetailCPageVO> withdrawalOrderDetailPageList(IPage<WithdrawalOrderDetailCPageVO> page,WithdrawalOrderDetailReqDTO withdrawalOrderDetailReqDTO) {
		List<WithdrawalOrderDetailCPageVO> withdrawalOrderDetailCPageVOS = baseMapper.selectWithdrawalOrderDetailPage(page, withdrawalOrderDetailReqDTO);
		if (!CollectionUtils.isEmpty(withdrawalOrderDetailCPageVOS)) {
			//拼装渠道信息
			List<Long> userIdList = withdrawalOrderDetailCPageVOS.stream().map(WithdrawalOrderDetailCPageVO::getUserId).collect(Collectors.toList());
			R<List<OperationChannelRelayionVO>> channelUserListR = operationChannelClient.getChannelListByUserIdList(userIdList);
			List<OperationChannelRelayionVO> operationChannelRelayionVOS = channelUserListR.getData();
			Map<Long, Long> resultMap = new HashMap<>();
			mappingOperationChannelUser(operationChannelRelayionVOS, resultMap);
			//拼装用户信息
			R<UserDetailVO> userDetailVOR = clientService.getUserDetailList(userIdList);
			Map<Long, Object> userKycInfoMap = new HashMap<>();
			Map<Long, Object> userInfMap = new HashMap<>();
			mappingUserKycInfo(userDetailVOR.getData(), userKycInfoMap);
			mappingUserInfo(userDetailVOR.getData(), userInfMap);
			withdrawalOrderDetailCPageVOS.forEach(withdrawalOrderDetailCPageVO -> {
				//获取用户渠道
				Long channelId = resultMap.get(withdrawalOrderDetailCPageVO.getUserId());
				withdrawalOrderDetailCPageVO.setChannelId(null != channelId ? channelId : null);
				//获取用户KYC信息
				KycAuthEntity kycAuthEntity = (KycAuthEntity) userKycInfoMap.get(withdrawalOrderDetailCPageVO.getUserId());
				if (null != kycAuthEntity) {
					withdrawalOrderDetailCPageVO.setLastName(kycAuthEntity.getLastName());
					withdrawalOrderDetailCPageVO.setFirstName(kycAuthEntity.getFirstName());
				}
				//获取用户基础信息
				User user = (User) userInfMap.get(withdrawalOrderDetailCPageVO.getUserId());
				if (null != user) {
					withdrawalOrderDetailCPageVO.setPhone(user.getPhone());
					withdrawalOrderDetailCPageVO.setEmail(user.getEmail());
					withdrawalOrderDetailCPageVO.setRegTime(user.getCreateTime());
				}
			});
		}
		return (Page<WithdrawalOrderDetailCPageVO>) page.setRecords(withdrawalOrderDetailCPageVOS);
	}

	private void mappingUserInfo(UserDetailVO data, Map<Long, Object> userInfMap) {
		if (null != data && !CollectionUtils.isEmpty(data.getUserList())) {
			data.getUserList().forEach(user -> {
				userInfMap.put(user.getId(), user);
			});
		}
	}

	private void mappingUserKycInfo(UserDetailVO data, Map<Long, Object> userKycInfoMap) {
		if (null != data && !CollectionUtils.isEmpty(data.getKycAuthEntityList())) {
			data.getKycAuthEntityList().forEach(kycAuthEntity -> {
				userKycInfoMap.put(kycAuthEntity.getClientId(), kycAuthEntity);
			});
		}
	}

	private void mappingOperationChannelUser(List<OperationChannelRelayionVO> operationChannelRelayionVOS, Map<Long, Long> resultMap) {
		if (!CollectionUtils.isEmpty(operationChannelRelayionVOS)) {
			operationChannelRelayionVOS.forEach(operationChannelRelayionVO -> {
				resultMap.put(operationChannelRelayionVO.getClientId(), operationChannelRelayionVO.getChannelId());
			});
		}
	}


}
