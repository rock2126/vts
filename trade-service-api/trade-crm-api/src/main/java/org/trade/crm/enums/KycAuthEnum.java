package org.trade.crm.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * KYC 认证方式
 */
@Getter
@AllArgsConstructor
public enum KycAuthEnum {
	NOT("0", "无认证"),
	UPLOAD_INFO_AUTH("10", "上传信息审核"),
	TENCENT_THREE_AUTH("20", "腾讯三要素审核"),
	TENCENT_FACE_AUTH("30", "腾讯人脸审核");

	/** 编码 */
	@EnumValue
	private final String code;

	/** 名称 */
	private final String name;
}
