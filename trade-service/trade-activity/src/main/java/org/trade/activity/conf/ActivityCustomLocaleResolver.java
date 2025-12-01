package org.trade.activity.conf;

import org.springblade.core.tool.utils.Func;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.LocaleResolver;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Locale;

/**
 * 自定义国际化解析器 LocaleResolver
 */
@Configuration
public class ActivityCustomLocaleResolver implements LocaleResolver {

	@Bean
	public LocaleResolver localeResolver(){
		return new ActivityCustomLocaleResolver();
	}

	@Override
	public Locale resolveLocale(HttpServletRequest request) {
		//获取请求中的语言参数
		String language = request.getHeader("Language");
		//默认的，如果没有就使用默认的
		Locale locale = Locale.getDefault();
		//如果请求的了携带了国际化的参数
		if(!Func.isEmpty(language)){
			locale = Locale.forLanguageTag(language);
		}
		return locale;
	}

	@Override
	public void setLocale(HttpServletRequest request, HttpServletResponse response, Locale locale) {

	}
}
