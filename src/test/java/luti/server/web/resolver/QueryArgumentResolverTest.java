package luti.server.web.resolver;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Map;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.MethodParameter;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.servlet.HandlerMapping;

import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.http.HttpServletRequest;
import luti.server.application.query.RedirectQuery;

@ExtendWith(MockitoExtension.class)
@DisplayName("QueryArgumentResolver - resolveArgument() 단위 테스트")
class QueryArgumentResolverTest {

	@Mock
	private NativeWebRequest webRequest;

	@Mock
	private HttpServletRequest request;

	@Mock
	private MethodParameter parameter;

	private QueryArgumentResolver resolver;

	@BeforeEach
	void setUp() {
		resolver = new QueryArgumentResolver(new ObjectMapper());
	}

	@AfterEach
	void tearDown() {
		SecurityContextHolder.clearContext();
	}

	// -------------------------------------------------------------------------
	// User-Agent 수집 (이번 봇 제외 기능으로 추가된 부분)
	// -------------------------------------------------------------------------

	@Nested
	@DisplayName("User-Agent 수집")
	class UserAgentCollection {

		@Test
		@DisplayName("User-Agent 헤더 있음 - Query 객체의 userAgent 필드에 그대로 채워짐")
		void userAgent_헤더_있음_Query에_반영() throws Exception {
			// Given
			when(webRequest.getNativeRequest()).thenReturn(request);
			when(request.getParameterMap()).thenReturn(Map.of());
			when(request.getAttribute(HandlerMapping.URI_TEMPLATE_VARIABLES_ATTRIBUTE))
				.thenReturn(Map.of("shortCode", "abc1234"));
			String userAgent = "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36";
			when(request.getHeader("User-Agent")).thenReturn(userAgent);
			doReturn(RedirectQuery.class).when(parameter).getParameterType();

			System.out.println("=== User-Agent 헤더 있음 ===");
			System.out.println("userAgent: " + userAgent);

			// When
			RedirectQuery result = (RedirectQuery) resolver.resolveArgument(parameter, null, webRequest, null);

			// Then
			assertEquals("abc1234", result.getShortCode());
			assertEquals(userAgent, result.getUserAgent());

			System.out.println("조립된 Query.userAgent: " + result.getUserAgent());
		}

		@Test
		@DisplayName("User-Agent 헤더 없음 - Query 객체의 userAgent 필드가 null")
		void userAgent_헤더_없음_Query에_null() throws Exception {
			// Given
			when(webRequest.getNativeRequest()).thenReturn(request);
			when(request.getParameterMap()).thenReturn(Map.of());
			when(request.getAttribute(HandlerMapping.URI_TEMPLATE_VARIABLES_ATTRIBUTE))
				.thenReturn(Map.of("shortCode", "abc1234"));
			when(request.getHeader("User-Agent")).thenReturn(null);
			doReturn(RedirectQuery.class).when(parameter).getParameterType();

			System.out.println("=== User-Agent 헤더 없음 ===");

			// When
			RedirectQuery result = (RedirectQuery) resolver.resolveArgument(parameter, null, webRequest, null);

			// Then
			assertEquals("abc1234", result.getShortCode());
			assertNull(result.getUserAgent());

			System.out.println("조립된 Query.userAgent: " + result.getUserAgent());
		}
	}

	// -------------------------------------------------------------------------
	// supportsParameter 검증 (기존 동작, 회귀 방지용)
	// -------------------------------------------------------------------------

	@Nested
	@DisplayName("supportsParameter 검증")
	class SupportsParameter {

		@Test
		@DisplayName("@ResolveQuery 붙은 파라미터 - true 반환")
		void ResolveQuery_붙은_파라미터_true() {
			// Given
			when(parameter.hasParameterAnnotation(ResolveQuery.class)).thenReturn(true);

			// When & Then
			assertTrue(resolver.supportsParameter(parameter));

			System.out.println("=== @ResolveQuery 붙은 파라미터 ===");
		}

		@Test
		@DisplayName("@ResolveQuery 없는 파라미터 - false 반환")
		void ResolveQuery_없는_파라미터_false() {
			// Given
			when(parameter.hasParameterAnnotation(ResolveQuery.class)).thenReturn(false);

			// When & Then
			assertFalse(resolver.supportsParameter(parameter));

			System.out.println("=== @ResolveQuery 없는 파라미터 ===");
		}
	}
}
