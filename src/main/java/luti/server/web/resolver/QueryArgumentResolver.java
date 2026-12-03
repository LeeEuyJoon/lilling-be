package luti.server.web.resolver;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import org.springframework.core.MethodParameter;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;
import org.springframework.web.servlet.HandlerMapping;

import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.http.HttpServletRequest;

@Component
public class QueryArgumentResolver implements HandlerMethodArgumentResolver {

	private final ObjectMapper objectMapper;

	public QueryArgumentResolver(ObjectMapper objectMapper) {
		this.objectMapper = objectMapper;
	}

	@Override
	public boolean supportsParameter(MethodParameter parameter) {
		return parameter.hasParameterAnnotation(ResolveQuery.class);
	}

	@Override
	public Object resolveArgument(MethodParameter parameter,
								  ModelAndViewContainer mavContainer,
								  NativeWebRequest webRequest,
								  WebDataBinderFactory binderFactory) throws Exception {

		HttpServletRequest request = (HttpServletRequest) webRequest.getNativeRequest();

		Map<String, Object> params = new HashMap<>();
		params.putAll(extractQueryParams(request));
		params.putAll(extractPathVariables(request));
		putIfPresent(params, "memberId", extractMemberId());
		putIfPresent(params, "userAgent", extractUserAgent(request));

		return objectMapper.convertValue(params, parameter.getParameterType());
	}

	private Map<String, Object> extractQueryParams(HttpServletRequest request) {
		Map<String, Object> result = new HashMap<>();
		request.getParameterMap().forEach((k, v) ->
				result.put(k, v.length == 1 ? v[0] : Arrays.asList(v)));
		return result;
	}

	private Map<String, String> extractPathVariables(HttpServletRequest request) {
		@SuppressWarnings("unchecked")
		Map<String, String> pathVars = (Map<String, String>)
				request.getAttribute(HandlerMapping.URI_TEMPLATE_VARIABLES_ATTRIBUTE);
		return pathVars != null ? pathVars : Map.of();
	}

	private Long extractMemberId() {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		return AuthExtractor.extractMemberId(authentication);
	}

	private String extractUserAgent(HttpServletRequest request) {
		return request.getHeader("User-Agent");
	}

	private void putIfPresent(Map<String, Object> params, String key, Object value) {
		if (value != null) {
			params.put(key, value);
		}
	}

}
