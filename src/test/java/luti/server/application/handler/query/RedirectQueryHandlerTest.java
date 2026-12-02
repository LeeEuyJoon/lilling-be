package luti.server.application.handler.query;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import luti.server.application.query.RedirectQuery;
import luti.server.application.result.RedirectResult;
import luti.server.domain.service.ClickCountService;
import luti.server.domain.service.UrlQueryService;
import luti.server.domain.util.Base62Encoder;

@ExtendWith(MockitoExtension.class)
@DisplayName("RedirectQueryHandler - execute() 단위 테스트")
class RedirectQueryHandlerTest {

	@Mock
	private Base62Encoder base62Encoder;

	@Mock
	private UrlQueryService urlQueryService;

	@Mock
	private ClickCountService clickCountService;

	private RedirectQueryHandler handler;

	@BeforeEach
	void setUp() {
		handler = new RedirectQueryHandler(base62Encoder, urlQueryService, clickCountService);
	}

	// -------------------------------------------------------------------------
	// 사람 요청 - 리다이렉트 + 클릭수 집계 모두 수행
	// -------------------------------------------------------------------------

	@Nested
	@DisplayName("사람 요청")
	class HumanRequest {

		@Test
		@DisplayName("일반 브라우저 User-Agent - 리다이렉트 + 클릭수 집계 모두 수행")
		void 사람_UA_리다이렉트_클릭수집계_모두수행() {
			// Given
			String shortCode = "abc1234";
			String userAgent = "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36";
			RedirectQuery query = new RedirectQuery(shortCode, userAgent);

			Long decodedId = 99999L;
			String originalUrl = "https://www.example.com";

			when(base62Encoder.decode(shortCode)).thenReturn(decodedId);
			when(urlQueryService.getOriginalUrl(decodedId)).thenReturn(originalUrl);

			System.out.println("=== 사람 UA 리다이렉트 ===");
			System.out.println("userAgent: " + userAgent);

			// When
			RedirectResult result = handler.execute(query);

			// Then
			assertNotNull(result);
			assertEquals(originalUrl, result.getOriginalUrl());
			verify(clickCountService).recordClick(decodedId);

			System.out.println("originalUrl: " + result.getOriginalUrl());
			System.out.println("recordClick 호출됨 확인");
		}
	}

	// -------------------------------------------------------------------------
	// 봇 요청 - 리다이렉트는 수행하되 클릭수는 집계 안 함
	// -------------------------------------------------------------------------

	@Nested
	@DisplayName("봇 요청")
	class BotRequest {

		@Test
		@DisplayName("Googlebot User-Agent - 리다이렉트는 수행하되 클릭수는 미집계")
		void Googlebot_UA_리다이렉트는_수행_클릭수는_미집계() {
			// Given
			String shortCode = "abc1234";
			String userAgent = "Mozilla/5.0 (compatible; Googlebot/2.1; +http://www.google.com/bot.html)";
			RedirectQuery query = new RedirectQuery(shortCode, userAgent);

			Long decodedId = 99999L;
			String originalUrl = "https://www.example.com";

			when(base62Encoder.decode(shortCode)).thenReturn(decodedId);
			when(urlQueryService.getOriginalUrl(decodedId)).thenReturn(originalUrl);

			System.out.println("=== Googlebot UA 리다이렉트 ===");
			System.out.println("userAgent: " + userAgent);

			// When
			RedirectResult result = handler.execute(query);

			// Then
			assertNotNull(result);
			assertEquals(originalUrl, result.getOriginalUrl());
			verify(clickCountService, never()).recordClick(any());

			System.out.println("originalUrl: " + result.getOriginalUrl() + " (리다이렉트는 정상)");
			System.out.println("recordClick 호출 안 됨 확인");
		}

		@Test
		@DisplayName("User-Agent 없음(null) - 봇으로 취급해 클릭수 미집계")
		void UA_없음_봇으로_취급_클릭수_미집계() {
			// Given
			String shortCode = "abc1234";
			RedirectQuery query = new RedirectQuery(shortCode, null);

			Long decodedId = 99999L;
			String originalUrl = "https://www.example.com";

			when(base62Encoder.decode(shortCode)).thenReturn(decodedId);
			when(urlQueryService.getOriginalUrl(decodedId)).thenReturn(originalUrl);

			System.out.println("=== User-Agent 없는 요청 ===");

			// When
			RedirectResult result = handler.execute(query);

			// Then
			assertNotNull(result);
			assertEquals(originalUrl, result.getOriginalUrl());
			verify(clickCountService, never()).recordClick(any());

			System.out.println("recordClick 호출 안 됨 확인 (UA 없음 = 봇 취급)");
		}

		@Test
		@DisplayName("메신저 링크 미리보기 봇(Slackbot) - 클릭수 미집계")
		void Slackbot_UA_클릭수_미집계() {
			// Given
			String shortCode = "abc1234";
			String userAgent = "Slackbot-LinkExpanding 1.0 (+https://api.slack.com/robots)";
			RedirectQuery query = new RedirectQuery(shortCode, userAgent);

			Long decodedId = 99999L;
			String originalUrl = "https://www.example.com";

			when(base62Encoder.decode(shortCode)).thenReturn(decodedId);
			when(urlQueryService.getOriginalUrl(decodedId)).thenReturn(originalUrl);

			System.out.println("=== Slackbot 링크 미리보기 요청 ===");

			// When
			RedirectResult result = handler.execute(query);

			// Then
			assertEquals(originalUrl, result.getOriginalUrl());
			verify(clickCountService, never()).recordClick(any());

			System.out.println("recordClick 호출 안 됨 확인");
		}
	}

	// -------------------------------------------------------------------------
	// getSupportedQueryType 검증
	// -------------------------------------------------------------------------

	@Nested
	@DisplayName("getSupportedQueryType 검증")
	class SupportedQueryType {

		@Test
		@DisplayName("RedirectQuery 클래스를 반환해야 함")
		void getSupportedQueryType_RedirectQuery_반환() {
			// When
			Class<RedirectQuery> type = handler.getSupportedQueryType();

			// Then
			assertEquals(RedirectQuery.class, type);

			System.out.println("=== getSupportedQueryType 검증 ===");
			System.out.println("반환 타입: " + type.getSimpleName());
		}
	}
}
