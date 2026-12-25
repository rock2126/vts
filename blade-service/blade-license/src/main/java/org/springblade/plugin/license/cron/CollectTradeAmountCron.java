package org.springblade.plugin.license.cron;

import com.alibaba.fastjson.JSON;
import com.alibaba.nacos.common.utils.UuidUtils;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.plugin.license.common.enmus.SecretType;
import org.springblade.core.plugin.license.common.util.RSAUtil;
import org.springblade.core.plugin.license.common.util.SM2Utils;
import org.springblade.core.plugin.license.common.util.SM4Utils;
import org.springblade.core.plugin.license.common.util.SignUtil;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.AesUtil;
import org.springblade.core.tool.utils.DigestUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.StringUtil;
import org.springblade.plugin.license.entity.CurrentAuthInfo;
import org.springblade.plugin.license.entity.TradeAmountRecordsEntity;
import org.springblade.plugin.license.service.ICurrentAuthInfoService;
import org.springblade.plugin.license.service.ITradeAmountRecordsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.trade.core.feign.IOrdersClient;
import org.trade.core.vo.CollectTradeAmountParamVO;
import org.trade.core.vo.CollectTradeAmountVO;

import jakarta.annotation.Resource;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import static org.springblade.core.plugin.license.common.constant.UtilConstant.PRIVATE_KEY;

/**
 * 每天晚上0点 采集前一天交易额
 */
@Slf4j
@Component
public class CollectTradeAmountCron {

	@Autowired
	private IOrdersClient ordersClient;
	@Autowired
	private ITradeAmountRecordsService tradeAmountRecordsService;
	@Autowired
	private ICurrentAuthInfoService currentAuthInfoService;

	@Value("${vts.license.enabled:false}")
	private boolean licenseEnabled;

	/**
	 * 采集前一天交易额
	 */
	@Scheduled(cron = "0 0 0 * * ? ")	// 每天晚上0点
//	@Scheduled(cron = "0 * * * * ? ")
	public void checkLicense(){
		if (!licenseEnabled) {
			return;
		}
		// 查询授权信息
		List<CurrentAuthInfo> list = currentAuthInfoService.list(Wrappers.<CurrentAuthInfo>lambdaQuery().eq(CurrentAuthInfo::getStatus, 1));
		// 未配置License信息。请用超管用户（管理租户）登录管理后台更新授权。
		if (Func.isEmpty(list) || list.size()>1) {
			log.warn("No License information is configured. Please log in to the admin background as the admin tenant to update the authorization.");
			return;
		}
		CurrentAuthInfo currentAuthInfo = list.get(0);

		// 查询上一次采集记录
		QueryWrapper<TradeAmountRecordsEntity> tarQw = new QueryWrapper<>();
		tarQw.orderByDesc("id");
		tarQw.last("limit 1");
		TradeAmountRecordsEntity lastRecord = tradeAmountRecordsService.getOne(tarQw);
		log.info("上一次采集记录：{}", JSON.toJSONString(lastRecord));

		// 取上一次采集记录的结束时间为本次采集记录的开始时间，如果为空则从1970-01-01为开始时间
		LocalDateTime lastTime = null;
		String lastHash = null;
		if (lastRecord == null) {
			lastTime = LocalDateTime.of(1970, 1, 1, 0, 0, 0);
			lastHash = StringUtil.randomUUID();
		} else {
			lastTime = lastRecord.getEndTime();
			lastHash = lastRecord.getSign();
		}
		log.info("上一次Hash值：{}", lastHash);

		LocalDateTime endTime = LocalDateTime.now();
		R<CollectTradeAmountVO> collectTradeAmountR = ordersClient.collectTradeAmount(new CollectTradeAmountParamVO(lastTime, endTime));
		log.info("本次采集交易额返回：{}", JSON.toJSONString(collectTradeAmountR));

		if (collectTradeAmountR.isSuccess() && collectTradeAmountR.getData() != null) {
			CollectTradeAmountVO collectTradeAmount = collectTradeAmountR.getData();
			DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

			// 签名 = 交易次数 + 交易额 + 开始时间 + 结束时间 + 上次hash
			String plainText = collectTradeAmount.getTradeCount()
				+ "," + collectTradeAmount.getTradeAmount().toPlainString()
				+ "," + lastTime.format(formatter)
				+ "," + endTime.format(formatter);
			String newHash = DigestUtil.sha256Hex(plainText + "," + lastHash);
			plainText = plainText + "," + newHash;
			log.info("明文：{}", plainText);

			try {
				String cipherText = encryptInfo(plainText, currentAuthInfo.getSecretType(), currentAuthInfo.getPublicKey());
				log.info("密文：{}", cipherText);

				// 存储采集交易额
				TradeAmountRecordsEntity tradeAmountRecords = new TradeAmountRecordsEntity();
				tradeAmountRecords.setStartTime(lastTime);
				tradeAmountRecords.setEndTime(endTime);
				tradeAmountRecords.setTradeCount(collectTradeAmount.getTradeCount());
				tradeAmountRecords.setTradeAmount(collectTradeAmount.getTradeAmount());
				tradeAmountRecords.setSign(newHash);
				tradeAmountRecords.setCipherText(cipherText);
				tradeAmountRecords.setLicenseId(currentAuthInfo.getLicenseId());
				tradeAmountRecordsService.save(tradeAmountRecords);

				// 统计交易次数和交易额
				CollectTradeAmountVO collectTradeAmountAll = tradeAmountRecordsService.countTradeCountOrAmount();
				// 修改授权信息的交易次数和交易额
				if (collectTradeAmountAll != null) {
					// 记录导出ID
					CurrentAuthInfo currentAuthInfoUpdate = new CurrentAuthInfo();
					currentAuthInfoUpdate.setId(currentAuthInfo.getId());
					currentAuthInfoUpdate.setTradeCount(collectTradeAmountAll.getTradeCount());
					currentAuthInfoUpdate.setTradeAmount(collectTradeAmountAll.getTradeAmount());
					boolean updateBl = currentAuthInfoService.updateById(currentAuthInfoUpdate);
				}
			} catch (Exception e) {
				log.error("加密失败, ", e);
				throw new RuntimeException(e);
			}
		}
	}

	/**
	 * // 通过服务器公钥对参数做加密
	 * @return
	 */
	private String encryptInfo(String plainText, Integer secretType, String serverPublicKey) throws Exception {
		// 通过服务器公钥对参数做加密
		String encryptText = null;
		if (secretType == SecretType.SM2.getType()) encryptText = SM2Utils.encrypt(serverPublicKey, plainText); // 非对称加密，交易额内容
		else encryptText = RSAUtil.encrypt(serverPublicKey, plainText); // 非对称加密，交易额内容
		return encryptText;
	}
}
