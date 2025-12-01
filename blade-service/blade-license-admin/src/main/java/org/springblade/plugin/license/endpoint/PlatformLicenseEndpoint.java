package org.springblade.plugin.license.endpoint;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.log.exception.ServiceException;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.plugin.license.common.enmus.SecretType;
import org.springblade.core.tool.utils.SpringUtil;
import org.springblade.plugin.license.enmus.AuditStatusType;
import org.springblade.plugin.license.entity.PlatformLicense;
import org.springblade.plugin.license.props.AdminProperties;
import org.springblade.plugin.license.service.IPlatformLicenseService;
import org.springblade.plugin.license.service.IPlatformTradeAmountService;
import org.springblade.plugin.license.vo.CollectTradeAmountVO;
import org.springblade.plugin.license.vo.PlatformLicenseVO;
import org.springblade.core.redis.cache.BladeRedis;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.jackson.JsonUtil;
import org.springblade.core.tool.utils.Func;
import org.springframework.beans.BeanUtils;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Map;
import java.util.UUID;

/**
 * License管理-平台授权管理 控制器
 *
 * @author zhaoxz
 * @since 2022-07-03
 */
@Slf4j
@ApiIgnore
@AutoConfiguration
@ConditionalOnProperty(value = AdminProperties.PROPERTIES_PREFIX + ".enabled", havingValue = "true")
@RestController
@AllArgsConstructor
@RequestMapping("/platform-license")
@Api(value = "License管理-平台授权管理", tags = "License管理-平台授权管理接口")
public class PlatformLicenseEndpoint extends BladeController {

	private final IPlatformLicenseService licenseService;
	private final BladeRedis bladeRedis;
	private final IPlatformTradeAmountService platformTradeAmountService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入license")
	public R<PlatformLicenseVO> detail(PlatformLicense license) {
		// 查询授权信息
		PlatformLicense detail = licenseService.getOne(Condition.getQueryWrapper(license));
		PlatformLicenseVO platformLicense = new PlatformLicenseVO();
		BeanUtils.copyProperties(detail, platformLicense);

		// 查询交易额和交易次数
		CollectTradeAmountVO collectTradeAmount = platformTradeAmountService.countTradeCountOrAmount(detail.getLicenseId());
		if (collectTradeAmount != null) {
			platformLicense.setTradeCount(collectTradeAmount.getTradeCount());
			platformLicense.setTradeAmount(collectTradeAmount.getTradeAmount());
		}

		return R.data(platformLicense);
	}

	/**
	 * 分页 License管理-平台授权管理
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入license")
	public R<IPage<PlatformLicense>> list(@ApiIgnore @RequestParam Map<String, Object> license, Query query) {
		IPage<PlatformLicense> pages = licenseService.page(Condition.getPage(query),
				Condition.getQueryWrapper(license, PlatformLicense.class).orderByDesc("create_time"));
		return R.data(pages);
	}

	/**
	 * 自定义分页 License管理-平台授权管理
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入license")
	public R<IPage<PlatformLicenseVO>> page(PlatformLicenseVO license, Query query) {
		IPage<PlatformLicenseVO> pages = licenseService.selectLicensePage(Condition.getPage(query), license);
		return R.data(pages);
	}

	/**
	 * 新增或修改 License管理-平台授权管理
	 */
	@ApiLog(value = "License平台授权管理-新增或修改")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入license")
	public R submit(@Valid @RequestBody Map<String, Object> licenseMap) {
		PlatformLicense license = JsonUtil.toPojo(licenseMap, PlatformLicense.class);
		return R.status(licenseService.saveOrUpdate(license));
	}

	/**
	 * 删除 License管理-平台授权管理
	 */
	@ApiLog(value = "License平台授权管理-删除")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 7)
	@ApiOperation(value = "逻辑删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(licenseService.deleteLogic(Func.toLongList(ids)));
	}

	/**
	 * 下载license文件
	 *
	 * @param id
	 * @param response
	 */
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "License下载", notes = "传入id")
	@GetMapping("/download/file")
	public void downloadRepository(String id, HttpServletResponse response) {
		PlatformLicense license = licenseService.getById(id);
		if (Func.isEmpty(license)) {
			throw new ServiceException("非法数据请求");
		}
		String filePath = licenseService.buildLicenseFile(license);
		File file = new File(filePath);
		try {
			// 下载后资源名称
			String fileName = new StringBuffer(license.getProjectName()).append(file.getName()).toString();
			fileName = URLEncoder.encode(fileName, StandardCharsets.UTF_8.name());
			response.setCharacterEncoding("utf-8");
			// 设置Content-type，即告诉客户端所发送的数据属于什么类型
			response.setHeader("Content-type", "application/json");
			// 设置扩展头，当Content-Type 的类型为要下载的类型时 , 这个信息头会告诉浏览器这个文件的名字和类型。
//			response.setHeader("Content-Disposition", "attachment;filename=" + fileName);
			response.addHeader("Content-disposition", "attachment;filename=" + fileName + ";filename*=UTF-8" + fileName); // 内容描述
			response.addHeader("filename", fileName); // 文件名

			// 发送给客户端的数据
			OutputStream outputStream = response.getOutputStream();
			byte[] buff = new byte[1024];
			BufferedInputStream bis = new BufferedInputStream(new FileInputStream(new File(filePath)));
			int len = 0;
			while ((len = bis.read(buff)) > 0) {
				outputStream.write(buff, 0, len);
			}

			if (outputStream != null) {
				outputStream.flush();
				outputStream.close();
			}
			if (bis != null) {
				bis.close();
			}
			response.flushBuffer();
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			log.info("License管理，文件下载，删除临时文件，路径：{}", file.getPath());
			file.delete();
		}

	}

	/**
	 * 加密类型 字典
	 *
	 * @return
	 */
	@GetMapping("/secret-type-select")
	@ApiOperationSupport(order = 9)
	@ApiOperation(value = "加密类型 字典", notes = "")
	public R secretTypeSelect() {
		return R.data(SecretType.getDict());
	}

	/**
	 * 审核状态 字典
	 *
	 * @return
	 */
	@GetMapping("/audit-status-select")
	@ApiOperationSupport(order = 10)
	@ApiOperation(value = "审核状态 字典", notes = "")
	public R auditStatusSelect() {
		return R.data(AuditStatusType.getDict());
	}

	/**
	 * License平台授权管理-审核
	 * @param id
	 * @param auditStatus
	 * @param auditComment
	 * @return
	 */
//	@ApiLog(value = "License平台授权管理-审核") // TODO 加上 @ApiLog 报错 java.io.IOException: UT010029: Stream is closed
	@PostMapping("/audit")
	@ApiOperationSupport(order = 11)
	@ApiOperation(value = "审核", notes = "传入审核状态和审核意见")
	public R submit(Long id, String auditStatus, String auditComment) {
		return R.status(licenseService.auditLicense(id, auditStatus, auditComment));
	}

	/**
	 * 远程校验License
	 *
	 * @param licenseId
	 * @param encryptLic lic内容的对称密文
	 * @return
	 */
	@ApiLog(value = "License平台授权管理-远程校验")
	@PostMapping("/remote-check")
	@ApiOperationSupport(order = 11)
	@ApiOperation(value = "远程授权", notes = "")
	public R checkRemoteLicense(String licenseId, String encryptLic, String clientPublicKey, String sign, String encryptSymmetryKey) {
		HttpServletRequest request = this.getRequest();
		String nonce = request.getHeader("nonce");
		String timestamp = request.getHeader("timestamp");
		if (Func.isAnyBlank(nonce, timestamp, licenseId, encryptLic, sign, encryptSymmetryKey)) {
			log.error("License管理，远程授权，校验失败，参数非法！");
			return R.fail("授权校验失败！");
		}
		// 校验nonce，防止非法访问，2分钟内部不允许重复
		String nonceCacheKey = String.format("license:nonce:%s", nonce);
		if (Func.isNotEmpty(bladeRedis.get(nonceCacheKey))) {
			log.error("License管理，远程授权，校验失败，重复请求！");
			return R.fail("授权校验失败！");
		}
		bladeRedis.setEx(nonceCacheKey, 1, Duration.ofMillis(2));

		// 校验timestamp，防止过期访问,5分钟有效
		Long currentTime = System.currentTimeMillis();
		if (Math.abs(currentTime - Func.toLong(timestamp)) > 300000) {
			log.error("License管理，远程授权，校验失败，请求已过期！");
			return R.fail("授权校验失败！");
		}

		// 存储访问次数，避免过度访问（每分钟5次）
		String licenseCheckKey = String.format("license:num:%s", licenseId);
		bladeRedis.getZSetOps().add(licenseCheckKey, UUID.randomUUID().toString(), currentTime);
		Integer count = bladeRedis.getZSetOps().rangeByScore(licenseCheckKey, currentTime - 60000, currentTime).size();
		if (count > 5) {
			log.error("License管理，远程授权，校验失败，请求次数超限！");
			return R.fail("授权校验失败！");
		}

		// 调用解析授权
		return R.data(licenseService.checkRemoteLicense(nonce, timestamp, licenseId, encryptLic, clientPublicKey, sign, encryptSymmetryKey));
	}

}
