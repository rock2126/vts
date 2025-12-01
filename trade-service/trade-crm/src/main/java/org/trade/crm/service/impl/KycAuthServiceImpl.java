/*
 *      Copyright (c) 2018-2028, Chill Zhuang All rights reserved.
 *
 *  Redistribution and use in source and binary forms, with or without
 *  modification, are permitted provided that the following conditions are met:
 *
 *  Redistributions of source code must retain the above copyright notice,
 *  this list of conditions and the following disclaimer.
 *  Redistributions in binary form must reproduce the above copyright
 *  notice, this list of conditions and the following disclaimer in the
 *  documentation and/or other materials provided with the distribution.
 *  Neither the name of the dreamlu.net developer nor the names of its
 *  contributors may be used to endorse or promote products derived from
 *  this software without specific prior written permission.
 *  Author: Chill 庄骞 (smallchill@163.com)
 */
package org.trade.crm.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.tencentcloudapi.common.Credential;
import com.tencentcloudapi.common.exception.TencentCloudSDKException;
import com.tencentcloudapi.faceid.v20180301.FaceidClient;
import com.tencentcloudapi.faceid.v20180301.models.*;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.utils.I18nUtil;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.api.R;
import org.springblade.resource.feign.ISmsClient;
import org.springblade.resource.feign.IUploadClient;
import org.springblade.system.entity.User;
import org.springblade.system.feign.IUserClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import org.springframework.util.Base64Utils;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import org.trade.crm.constant.KeyConstant;
import org.trade.crm.constant.TencentFaceidProperties;
import org.trade.crm.dto.FaceAuthDTO;
import org.trade.crm.dto.FaceAuthUpdateDTO;
import org.trade.crm.entity.ClientEntity;
import org.trade.crm.entity.KycAuthEntity;
import org.trade.crm.enums.ExamineStatus;
import org.trade.crm.mapper.KycAuthMapper;
import org.trade.crm.service.IClientService;
import org.trade.crm.service.IKycAuthService;
import org.trade.crm.serviceUtils.ISendSmsService;
import org.trade.crm.vo.ExamineVO;
import org.trade.crm.vo.KycAuthVO;

import javax.annotation.Resource;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.*;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * KYC身份认证 服务实现类
 *
 * @author trade
 * @since 2024-05-11
 */
@Service
@Slf4j
public class KycAuthServiceImpl extends ServiceImpl<KycAuthMapper, KycAuthEntity> implements IKycAuthService {

	@Autowired
	private IClientService clientService;
	@Autowired
	private IUserClient userClient;

	@Autowired
	private ISendSmsService sendSmsService;


	@Resource
	private TencentFaceidProperties tencentFaceidProperties;


	@Resource
	private RedisTemplate redisTemplate;


	@Resource
	private IUploadClient uploadFile;

	/**
	 * 审核
	 *
	 * @param examineVO
	 * @return
	 */
	@Override
	@Transactional
	public Boolean examine(ExamineVO examineVO) {
		KycAuthEntity kycAuth = super.getById(examineVO.getId());
		Assert.notNull(kycAuth, I18nUtil.language("validate.not_null", "kycAuth"));
		Assert.isTrue(kycAuth.getStatus() == ExamineStatus.TODO, I18nUtil.language("crm.examine_fail"));
		kycAuth.setAuditUserId(AuthUtil.getUserId());
		kycAuth.setAuditTime(new Date());
		kycAuth.setStatus(examineVO.getStatus());
		kycAuth.setRemark(examineVO.getRemark());
		super.saveOrUpdate(kycAuth);
		sendSmsService.sendKycAuthMsg(kycAuth);
		if (examineVO.getStatus() == ExamineStatus.SUCCESS) {
			User user = new User();
			user.setId(kycAuth.getClientId());
			user.setRealName(kycAuth.getLastName() + "•" + kycAuth.getFirstName());
			R<Boolean> booleanR = userClient.updateUserInfo(user);
			Assert.isTrue(booleanR.isSuccess() && booleanR.getData(), I18nUtil.language("crm.edit_userinfo_fail"));
			// 修改客户信息
			ClientEntity clientEntity = clientService.getById(kycAuth.getClientId());
			clientEntity.setCountry(kycAuth.getCountry());
			clientEntity.setIdentificationType(kycAuth.getIdentificationType());
			clientEntity.setIdentificationCode(kycAuth.getIdentificationCode());
			clientEntity.setLastName(kycAuth.getLastName());
			clientEntity.setFirstName(kycAuth.getFirstName());
			clientEntity.setIsKycAuth(true);
			clientEntity.setKycAuthId(kycAuth.getId());
			return clientService.saveOrUpdate(clientEntity);
		}
		return true;
	}

	@Override
	public IPage<KycAuthVO> selectKycAuthPage(IPage<KycAuthVO> page, KycAuthVO kycAuth) {
		return page.setRecords(baseMapper.selectKycAuthPage(page, kycAuth));
	}

	@Override
	public DetectAuthResponse getFaceAuthUrl(FaceAuthDTO faceAuthDTO) {
		ClientEntity clientEntity = clientService.getClientInfo(AuthUtil.getUserId());
		if (null == clientEntity) {
			throw new IllegalArgumentException("实名认证信息为空");
		}
		String countKey = KeyConstant.VALIDATE_FACE_COUNT + AuthUtil.getUserId();
		long count = redisTemplate.opsForValue().increment(countKey, 1).longValue();
		if (count == 1) {
			// 计算到下一个0点的时间
			LocalDateTime now = LocalDateTime.now();
			LocalDateTime midnight = now.toLocalDate().plusDays(1).atStartOfDay();
			long secondsUntilMidnight = java.time.Duration.between(now, midnight).getSeconds();
			// 设置过期时间到下一个0点
			redisTemplate.expire(countKey, secondsUntilMidnight, TimeUnit.SECONDS);
		}
		if (count >= 10) {
			throw new IllegalArgumentException("人脸核身验证频繁,请明天再试");
		}
		Credential cred = new Credential(tencentFaceidProperties.getSecretId(), tencentFaceidProperties.getSecretKey());
		FaceidClient client = new FaceidClient(cred, tencentFaceidProperties.getRegion());
		DetectAuthRequest req = new DetectAuthRequest();
		req.setRuleId(tencentFaceidProperties.getRuleId());
		req.setIdCard(clientEntity.getIdentificationCode());
		req.setRedirectUrl(faceAuthDTO.getRedirectUrl());
		req.setName(clientEntity.getLastName() + clientEntity.getFirstName());
		req.setTerminalType("H5");
		DetectAuthResponse resp = null;
		try {
			resp = client.DetectAuth(req);
		} catch (TencentCloudSDKException e) {
			throw new RuntimeException(e);
		}
		clientEntity.setBizToken(resp.getBizToken());
		clientService.saveOrUpdate(clientEntity);
		return resp;
	}

	@Override
	public String getAuthResult(String bizToken) {
		return null;
	}

	@Override
	public void handleFaceAuthCallback(JSONObject callbackData) {
		log.info("人脸核身回调的数据＝｛｝", callbackData.toJSONString());
	}

	@Override
	public void updateFaceResult() {
		//查询所有通过基础认证的数据
		QueryWrapper<ClientEntity> queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("is_base_auth", 1)
			.eq("is_kyc_auth", 0);
		List<ClientEntity> clientEntityList = clientService.getBaseMapper().selectList(queryWrapper);
		if (!CollectionUtils.isEmpty(clientEntityList)) {
			clientEntityList.forEach(clientEntity -> {
				FaceAuthUpdateDTO faceAuthUpdateDTO = new FaceAuthUpdateDTO();
				faceAuthUpdateDTO.setBizToken(clientEntity.getBizToken());
				updateFaceResult(faceAuthUpdateDTO);
			});
		}
	}

	public GetDetectInfoEnhancedResponse queryFaceIdResult(String bizToken) {
		try {
			// 1. 初始化认证对象（从配置获取）
			Credential cred = new Credential(tencentFaceidProperties.getSecretId(), tencentFaceidProperties.getSecretKey());
			// 2. 创建FaceID客户端
			FaceidClient client = new FaceidClient(cred, tencentFaceidProperties.getRegion());
			// 3. 创建查询请求对象
			GetDetectInfoEnhancedRequest req = new GetDetectInfoEnhancedRequest();
			req.setBizToken(bizToken);
			req.setInfoType("0");
			req.setRuleId(tencentFaceidProperties.getRuleId());
			// 4. 执行查询
			return client.GetDetectInfoEnhanced(req);
		} catch (TencentCloudSDKException e) {
			throw new IllegalArgumentException("人脸核身查询失败", e);
		}
	}


	@Override
	@Transactional(rollbackFor = Exception.class)
	public Boolean updateFaceResult(FaceAuthUpdateDTO faceAuthDTO) {
		if (StringUtils.isEmpty(faceAuthDTO.getBizToken())) {
			return Boolean.FALSE;
		}
		try {
			GetDetectInfoEnhancedResponse getDetectInfoEnhancedResponse = queryFaceIdResult(faceAuthDTO.getBizToken());
			DetectInfoText detectInfoText = getDetectInfoEnhancedResponse.getText();
			if (detectInfoText.getErrCode().intValue() != 0) {
				return Boolean.FALSE;
			}
			if (detectInfoText.getErrCode().intValue() == 0) {
				String baseFrame = getDetectInfoEnhancedResponse.getBestFrame().getBestFrame();
				String authImage = uploadImage(baseFrame);
				//人脸识别成功
				Long userId = AuthUtil.getUserId();
				// 查询现在是否有审核中或者审核成功
				QueryWrapper<KycAuthEntity> queryWrapper1 = new QueryWrapper<>();
				queryWrapper1.eq("client_id", userId);
				queryWrapper1.in("status", ExamineStatus.TODO.getCode(), ExamineStatus.SUCCESS.getCode());
				// 查询基础认证
				ClientEntity client = clientService.getById(userId);
				if (this.count(queryWrapper1) > 0||!client.getIsBaseAuth()) {
					return Boolean.TRUE;
				}
				// 生成KYC认证审核记录
				KycAuthEntity kycAuth = new KycAuthEntity();
				kycAuth.setCountry(client.getCountry());
				kycAuth.setIdentificationType(client.getIdentificationType());
				kycAuth.setIdentificationCode(client.getIdentificationCode());
				kycAuth.setLastName(client.getLastName());
				kycAuth.setFirstName(client.getFirstName());
				//存储人脸相片
				kycAuth.setAuthImgsUrl(authImage);
				kycAuth.setStatus(ExamineStatus.SUCCESS);
				kycAuth.setClientId(userId);// 客户提交记录客户ID
				kycAuth.setAuditUserId(AuthUtil.getUserId());
				kycAuth.setAuditTime(new Date());
				kycAuth.setRemark("  ");
				// 报错提交认证审核记录
				saveOrUpdate(kycAuth);
				// 修改客户信息
				ClientEntity clientEntity = clientService.getById(kycAuth.getClientId());
				clientEntity.setCountry(kycAuth.getCountry());
				clientEntity.setIdentificationType(kycAuth.getIdentificationType());
				clientEntity.setIdentificationCode(kycAuth.getIdentificationCode());
				clientEntity.setLastName(kycAuth.getLastName());
				clientEntity.setFirstName(kycAuth.getFirstName());
				clientEntity.setIsKycAuth(true);
				clientEntity.setKycAuthId(kycAuth.getId());
				clientService.saveOrUpdate(clientEntity);
				User user = new User();
				user.setId(kycAuth.getClientId());
				user.setRealName(kycAuth.getLastName() + "•" + kycAuth.getFirstName());
				R<Boolean> booleanR = userClient.updateUserInfo(user);
				Assert.isTrue(booleanR.isSuccess() && booleanR.getData(), I18nUtil.language("crm.edit_userinfo_fail"));
				sendSmsService.sendKycAuthMsg(kycAuth);
			}
			return Boolean.TRUE;
		} catch (Exception e) {
			return Boolean.FALSE;
		}
	}

	private String uploadImage(String base64Image) {
		try {
			String processedBase64 = processBase64Data(base64Image);
			MultipartFile multipartFile = convertBase64ToMultipartFile(processedBase64);
			R<String> r = uploadFile.uploadFile(multipartFile);
			if (r.isSuccess()) {
				return r.getData();
			} else {
				log.error("上传失败: {}", r.getMsg());
				throw new RuntimeException("上传失败失败: " + r.getMsg());
			}
		} catch (Exception e) {
			log.error("图片上传处理失败", e);
			throw new RuntimeException("图片上传处理失败: " + e.getMessage());
		}
	}

	private MultipartFile convertBase64ToMultipartFile(String base64Data) {
		try {
			byte[] imageBytes = Base64Utils.decodeFromString(base64Data);
			byte[] compressedImage = compressImage(imageBytes);
			String imageType = detectImageFormat(compressedImage);
			// 确保文件名包含正确扩展名
			String fileName = generateFileName(imageType);
			return new InMemoryMultipartFile(
				"file",
				fileName,
				"image/" + imageType, // 动态设置 MIME 类型
				compressedImage
			);
		} catch (Exception e) {
			throw new RuntimeException("Base64转换失败: " + e.getMessage(), e);
		}
	}

	private String detectImageFormat(byte[] imageBytes) {
		try (InputStream is = new ByteArrayInputStream(imageBytes)) {
			String format = ImageIO.getImageReaders(ImageIO.createImageInputStream(is))
				.next()
				.getFormatName()
				.toLowerCase();
			return format.equals("jpeg") ? "jpg" : format;
		} catch (IOException e) {
			return "jpg"; // 默认格式
		}
	}

	private byte[] compressImage(byte[] imageBytes) throws IOException {
		try (ByteArrayInputStream bais = new ByteArrayInputStream(imageBytes);
			 ByteArrayOutputStream baos = new ByteArrayOutputStream()) {

			BufferedImage image = ImageIO.read(bais);
			if (image == null) {
				// 无法读取图片，返回原始数据
				return imageBytes;
			}
			// 使用高质量压缩
			if (ImageIO.write(image, "jpg", baos)) {
				return baos.toByteArray();
			} else {
				// 压缩失败返回原始数据
				return imageBytes;
			}
		} catch (Exception e) {
			log.warn("图片压缩失败，使用原始数据", e);
			return imageBytes;
		}
	}

	private String generateFileName(String imageType) {
		return "face_" + UUID.randomUUID() + "." + imageType;
	}

	private String processBase64Data(String base64Data) {
		if (base64Data.contains("base64,")) {
			return base64Data.split("base64,")[1];
		}
		return base64Data;
	}


	// 内存中的MultipartFile实现
	private static class InMemoryMultipartFile implements MultipartFile {
		private final String name;
		private final String originalFilename;
		private final String contentType;
		private final byte[] content;

		public InMemoryMultipartFile(String name, String originalFilename,
									 String contentType, byte[] content) {
			this.name = name;
			this.originalFilename = originalFilename;
			this.contentType = contentType;
			this.content = content;
		}

		@Override
		public String getName() {
			return name;
		}

		@Override
		public String getOriginalFilename() {
			return originalFilename;
		}

		@Override
		public String getContentType() {
			return contentType;
		}

		@Override
		public boolean isEmpty() {
			return content == null || content.length == 0;
		}

		@Override
		public long getSize() {
			return content.length;
		}

		@Override
		public byte[] getBytes() {
			return content;
		}

		@Override
		public InputStream getInputStream() {
			return new ByteArrayInputStream(content);
		}

		@Override
		public void transferTo(File dest) throws IOException, IllegalStateException {
			try (FileOutputStream fos = new FileOutputStream(dest)) {
				fos.write(content);
			}
		}
	}


}
