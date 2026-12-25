package org.springblade.plugin.license.cron;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.plugin.license.common.vo.BaseLicenseVO;
import org.springblade.core.tool.jackson.JsonUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.plugin.license.entity.CurrentAuthInfo;
import org.springblade.plugin.license.service.ICurrentAuthInfoService;
import org.springblade.plugin.license.service.ITradeAmountRecordsService;
import org.springblade.plugin.license.util.LicenseManage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.trade.core.vo.CollectTradeAmountVO;

import java.math.BigDecimal;
import java.util.List;

/**
 * 每天晚上1点 远程校验授权信息并上报统计交易额
 */
@Slf4j
@Component
public class CheckLicenseCron {

	@Autowired
	private ICurrentAuthInfoService currentAuthInfoService;

	@Autowired
	private ITradeAmountRecordsService tradeAmountRecordsService;

	@Value("${vts.license.enabled:false}")
	private boolean licenseEnabled;

	/**
	 * 远程校验授权信息并上报当前统计交易额
	 */
	@Scheduled(cron = "0 0 1 * * ? ")
	public void checkLicense() {
		if (!licenseEnabled) {
			log.debug("License remote check is disabled (vts.license.enabled=false).");
			return;
		}
		List<CurrentAuthInfo> list = currentAuthInfoService.list(
			Wrappers.<CurrentAuthInfo>lambdaQuery().eq(CurrentAuthInfo::getStatus, 1));
		if (Func.isEmpty(list) || list.size() > 1) {
			log.warn("No unique active License information is configured; skipping remote license check.");
			return;
		}
		CurrentAuthInfo currentAuthInfo = list.get(0);
		try {
			String licJsonStr = LicenseManage.decryptLicenseContent(
				currentAuthInfo.getEncryptLic(), currentAuthInfo.getSecretType(), currentAuthInfo.getPublicKey());
			BaseLicenseVO licenseVO = JsonUtil.parse(licJsonStr, BaseLicenseVO.class);
			if (licenseVO == null) {
				log.error("Failed to parse decrypted License payload for remote check.");
				return;
			}
			String address = licenseVO.getAddress();
			if (Func.isEmpty(address)) {
				log.debug("License [{}] has no remote check address; running local availability check only.", licenseVO.getLicenseId());
				currentAuthInfoService.checkAuthAvailable(licenseVO, currentAuthInfo.getId());
				return;
			}

			CollectTradeAmountVO tradeStats = tradeAmountRecordsService != null
				? tradeAmountRecordsService.countTradeCountOrAmount() : null;
			BigDecimal tradeAmount = resolveTradeAmount(tradeStats, currentAuthInfo);
			Integer tradeCount = resolveTradeCount(tradeStats, currentAuthInfo);

			boolean verified = executeRemoteCheck(
				licenseVO.getLicenseId(), address, currentAuthInfo.getSecretType(),
				currentAuthInfo.getPublicKey(), licJsonStr, tradeAmount, tradeCount);
			if (!verified) {
				log.error("License remote check failed for licenseId={}, marking license unavailable.", licenseVO.getLicenseId());
				CurrentAuthInfo unavailable = new CurrentAuthInfo();
				unavailable.setId(currentAuthInfo.getId());
				unavailable.setAvailable(2);
				currentAuthInfoService.updateById(unavailable);
				return;
			}
			currentAuthInfoService.checkAuthAvailable(licenseVO, currentAuthInfo.getId());
			log.info("License remote check succeeded for licenseId={}, reported tradeAmount={}, tradeCount={}.",
				licenseVO.getLicenseId(), tradeAmount.toPlainString(), tradeCount);
		} catch (Exception e) {
			log.error("License remote check failed with exception for licenseId={}", currentAuthInfo.getLicenseId(), e);
		}
	}

	protected boolean executeRemoteCheck(String licenseId, String address, Integer secretType,
			String publicKey, String licJsonStr, BigDecimal tradeAmount, Integer tradeCount) throws Exception {
		return LicenseManage.remoteCheckLicense(licenseId, address, secretType, publicKey, licJsonStr, tradeAmount, tradeCount);
	}

	private BigDecimal resolveTradeAmount(CollectTradeAmountVO tradeStats, CurrentAuthInfo currentAuthInfo) {
		if (tradeStats != null && tradeStats.getTradeAmount() != null) {
			return tradeStats.getTradeAmount();
		}
		if (currentAuthInfo.getTradeAmount() != null) {
			return currentAuthInfo.getTradeAmount();
		}
		return BigDecimal.ZERO;
	}

	private Integer resolveTradeCount(CollectTradeAmountVO tradeStats, CurrentAuthInfo currentAuthInfo) {
		if (tradeStats != null && tradeStats.getTradeCount() != null) {
			return tradeStats.getTradeCount();
		}
		if (currentAuthInfo.getTradeCount() != null) {
			return currentAuthInfo.getTradeCount();
		}
		return 0;
	}
}
