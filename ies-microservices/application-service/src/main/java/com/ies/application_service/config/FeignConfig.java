package com.ies.application_service.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import feign.RequestInterceptor;
import jakarta.servlet.http.HttpServletRequest;

/**
 * Feign client configuration class.
 * <p>
 * Provides custom interceptors to propagate incoming authorization headers 
 * during inter-service Feign calls.
 * </p>
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@Configuration
public class FeignConfig {

	/**
	 * Creates a request interceptor that extracts the Authorization header from 
	 * the current HTTP request and adds it to outgoing Feign requests.
	 *
	 * @return the configured RequestInterceptor
	 */
	@Bean
	public RequestInterceptor requestInterceptor() {

	    return requestTemplate -> {

	        RequestAttributes attributes = RequestContextHolder.getRequestAttributes();

	        if (attributes instanceof ServletRequestAttributes servletAttributes) {

	            HttpServletRequest request = servletAttributes.getRequest();

	            String authorization = request.getHeader("Authorization");

	            if (authorization != null && !authorization.isBlank()) {
	                requestTemplate.header("Authorization", authorization);
	            }
	        }
	    };
	}
}