/**
 * BladeX Commercial License Agreement
 * Copyright (c) 2018-2099, https://bladex.cn. All rights reserved.
 * <p>
 * Use of this software is governed by the Commercial License Agreement
 * obtained after purchasing a license from BladeX.
 * <p>
 * 1. This software is for development use only under a valid license
 * from BladeX.
 * <p>
 * 2. Redistribution of this software's source code to any third party
 * without a commercial license is strictly prohibited.
 * <p>
 * 3. Licensees may copyright their own code but cannot use segments
 * from this software for such purposes. Copyright of this software
 * remains with BladeX.
 * <p>
 * Using this software signifies agreement to this License, and the software
 * must not be used for illegal purposes.
 * <p>
 * THIS SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY. The author is
 * not liable for any claims arising from secondary or illegal development.
 * <p>
 * Author: Chill Zhuang (bladejava@qq.com)
 */
package org.springblade.core.literule.provider;

import java.io.Serializable;

/**
 * 规则上下文接口
 * 所有规则上下文类都应实现此接口
 *
 * @author BladeX
 */
public interface RuleContext extends Serializable {

	/**
	 * 是否执行成功
	 *
	 * @return 是否成功
	 */
	boolean isSuccess();

	/**
	 * 设置执行状态
	 *
	 * @param success 执行状态
	 */
	void setSuccess(boolean success);
}
