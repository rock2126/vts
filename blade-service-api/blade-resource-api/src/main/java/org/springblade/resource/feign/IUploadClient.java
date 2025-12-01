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
package org.springblade.resource.feign;

import org.springblade.core.launch.constant.AppConstant;
import org.springblade.core.sms.model.SmsResponse;
import org.springblade.core.tool.api.R;
import org.springblade.resource.config.FeignMultipartSupportConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.multipart.MultipartFile;


@FeignClient(
	value = AppConstant.APPLICATION_RESOURCE_NAME,
	configuration = FeignMultipartSupportConfig.class, // 确保这里指定了配置
	fallback = IUploadClientFallback.class
)
public interface IUploadClient {
	String API_PREFIX = "/client";

	String UPLOAD_FILE = API_PREFIX + "/upload-file";

	@PostMapping(
		value = UPLOAD_FILE,
		consumes = MediaType.MULTIPART_FORM_DATA_VALUE
	)
	R<String> uploadFile(@RequestPart("file") MultipartFile file);

}
