package org.springblade.common.utils;

import java.util.Locale;
import com.google.common.base.CaseFormat;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.tool.utils.StringUtil;
import org.springframework.util.Assert;

import java.lang.reflect.Field;

/**
 * SQL 排序工具类
 */
@Slf4j
public class OrderByUtil {

	/** 排序顺序 */
	public enum OrderBy {
		ASC, DESC;

		public static OrderBy parse(String direction) {
			if (direction == null || direction.isBlank()) return null;
			return valueOf(direction.trim().toUpperCase(Locale.ROOT));
		}
	}

	/**
	 * 验证&转换字段
	 * @param clazz
	 * @param fieldName
	 * @return
	 */
	public static String verifyField(Class<?> clazz, String fieldName) {
		// 驼峰转下划线
		if (StringUtil.isNotBlank(fieldName)) {
			try {
				clazz.getDeclaredField(fieldName);
				String fieldSort = CaseFormat.LOWER_CAMEL.to(CaseFormat.LOWER_UNDERSCORE, fieldName);
				return fieldSort;
			} catch (NoSuchFieldException e) {
				log.error("排序字段不存在：{}", fieldName);
			}
		}
		return null;
	}

}
