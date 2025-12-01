package org.trade.payment.mq;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.rabbitmq.client.Channel;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.constant.RabbitMqConstant;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.context.annotation.Lazy;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.trade.payment.entity.DepositOrderEntity;
import org.trade.payment.entity.ReceiveResource;
import org.trade.payment.entity.RechargeAddressEntity;
import org.trade.payment.enums.CertificateSatusEnum;
import org.trade.payment.enums.ChanelPaymentTypeEnum;
import org.trade.payment.enums.DOrdrderSatusEnum;
import org.trade.payment.enums.ReceiveEnum;
import org.trade.payment.service.IDepositOrderService;
import org.trade.payment.service.IReceiveResourceService;
import org.trade.payment.service.IRechargeAddressService;

import javax.annotation.Resource;
import java.io.IOException;

@Component
@Slf4j
@RabbitListener(queues = RabbitMqConstant.DLX_QUEUE)
public class DelayMessageConsumer {

	@Resource
	private IDepositOrderService depositOrderService;

	@Resource
	private IRechargeAddressService rechargeAddressService;

	@Resource
	@Lazy
	private IReceiveResourceService receiveResourceService;

	/**
	 * 监听死信队列处理延时消息
	 */
	@RabbitHandler
	@Transactional(rollbackFor = Exception.class)
	public void handleDelayedMessage(String param, Message message, Channel channel) throws IOException {
		log.info("收到订单取消消息: " + param);
		final long deliveryTag = message.getMessageProperties().getDeliveryTag();
		try {
			DepositOrderEntity depositOrderEntity = depositOrderService.getBaseMapper().selectOne(
				Wrappers.<DepositOrderEntity>lambdaQuery()
					.eq(DepositOrderEntity::getOrderNo, param)
					.eq(DepositOrderEntity::getStatus, DOrdrderSatusEnum.WAIT.getStatus())
					.last("FOR UPDATE")
			);
			if (null == depositOrderEntity) {
				channel.basicAck(deliveryTag, false);
				return;
			}
			//更新订单状态为已失效
			if (depositOrderEntity.getPaymentType().equals(ChanelPaymentTypeEnum.CHAIN)) {
				//更新充值钱包地址为可用
				updateOrderData(depositOrderEntity);
			} else if (depositOrderEntity.getPaymentType().equals(ChanelPaymentTypeEnum.OTC) && depositOrderEntity.getReleaseStatus().intValue() == 1) {
				//释放收款资源
				if (depositOrderEntity.getCertificateStatus().getStatus().equals(CertificateSatusEnum.NOSUBMIT.getStatus())) {
					QueryWrapper<ReceiveResource> receiveResourceQueryWrapper = new QueryWrapper<>();
					receiveResourceQueryWrapper.eq("channel_id", depositOrderEntity.getChannelId());
					receiveResourceQueryWrapper.eq("account", depositOrderEntity.getAddress());
					ReceiveResource receiveResource = receiveResourceService.getOne(receiveResourceQueryWrapper);
					receiveResource.setStatus(ReceiveEnum.IDLE);
					log.info("{}资源更新结果updateOrdertatus={},{}", receiveResource.getAccount(), JSON.toJSON(receiveResource), true);
					receiveResourceService.saveOrUpdate(receiveResource);
					depositOrderEntity.setReleaseStatus(2);
					depositOrderService.saveOrUpdate(depositOrderEntity);
				}
			}
			channel.basicAck(deliveryTag, false);
		} catch (Exception e) {
			if (e instanceof OptimisticLockingFailureException) {
				channel.basicNack(deliveryTag, false, true);
			} else {
				channel.basicNack(deliveryTag, false, false);
			}
		}
	}

	private void updateOrderData(DepositOrderEntity depositOrderEntity) {
		QueryWrapper<RechargeAddressEntity> queryWrapperAddress = new QueryWrapper<>();
		queryWrapperAddress.eq("address", depositOrderEntity.getAddress());
		queryWrapperAddress.eq("channel_no", depositOrderEntity.getChannelNo());
		queryWrapperAddress.eq("status", 1);
		RechargeAddressEntity rechargeAddressEntity = rechargeAddressService.getOne(queryWrapperAddress);
		rechargeAddressEntity.setStatus(0);
		rechargeAddressService.updateById(rechargeAddressEntity);
		depositOrderEntity.setStatus(DOrdrderSatusEnum.FAIL);
		//钱包地址释放
		depositOrderEntity.setReleaseStatus(2);
		depositOrderService.saveOrUpdate(depositOrderEntity);
	}

}
