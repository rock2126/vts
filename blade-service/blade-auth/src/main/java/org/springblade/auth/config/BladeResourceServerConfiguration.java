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
package org.springblade.auth.config;

import lombok.AllArgsConstructor;
import lombok.SneakyThrows;
import org.springblade.auth.exception.AuthExceptionEntryPoint;
import org.springblade.auth.exception.CustomAccessDeniedHandler;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.oauth2.config.annotation.web.configuration.ResourceServerConfigurerAdapter;

/**
 * 自定义资源放行
 *
 * @author Chill
 */
@Configuration(proxyBeanMethods = false)
@AllArgsConstructor
public class BladeResourceServerConfiguration extends ResourceServerConfigurerAdapter {

	private final CustomAccessDeniedHandler customAccessDeniedHandler;

	@Override
	@SneakyThrows
	public void configure(HttpSecurity http) throws Exception {
		http.authorizeHttpRequests(auth -> auth
				.requestMatchers(
					"/actuator/**",
					"/oauth/captcha",
					"/oauth/logout",
					"/oauth/clear-cache",
					"/oauth/render/**",
					"/oauth/callback/**",
					"/oauth/revoke/**",
					"/oauth/refresh/**",
					"/oauth/login",
					"/oauth/form",
					"/token/**",
					"/mobile/**",
					"/static/**",
					"/v2/api-docs").permitAll()
				.anyRequest().authenticated())
			.csrf(AbstractHttpConfigurer::disable);

		// 指定自定义的 AuthExceptionEntryPoint 和 CustomAccessDeniedHandler
		http.oauth2ResourceServer(oauth2 -> oauth2
			.authenticationEntryPoint(new AuthExceptionEntryPoint())
			.accessDeniedHandler(customAccessDeniedHandler));

	}

}
