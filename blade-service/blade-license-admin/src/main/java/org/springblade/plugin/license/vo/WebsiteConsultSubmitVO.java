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
package org.springblade.plugin.license.vo;

import lombok.Data;

import jakarta.validation.constraints.Size;
import java.io.Serializable;

/**
 * 官网留言咨询 视图实体类
 *
 * @author BladeX
 * @since 2025-05-22
 */
@Data
public class WebsiteConsultSubmitVO implements Serializable {
	private static final long serialVersionUID = 1L;

	/** 姓 */
	@Size(max = 64)
	private String surname;

	/** 名 */
	@Size(max = 64)
	private String name;

	/** 邮箱 */
	@Size(max = 128)
	private String email;

	/** 手机 */
	@Size(max = 32)
	private String phone;

	/** 公司 */
	@Size(max = 255)
	private String company;

	/** 咨询内容 */
	@Size(max = 1024)
	private String consultation;

}
