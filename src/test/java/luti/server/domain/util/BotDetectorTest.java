package luti.server.domain.util;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@DisplayName("BotDetector - isBot() 단위 테스트")
class BotDetectorTest {

	// -------------------------------------------------------------------------
	// 검색엔진/SEO 크롤러
	// -------------------------------------------------------------------------

	@Nested
	@DisplayName("검색엔진/SEO 크롤러 - 봇으로 판별")
	class SearchEngineCrawlers {

		@ParameterizedTest(name = "[{index}] {0}")
		@DisplayName("Googlebot/bingbot/SemrushBot 등 - true 반환")
		@ValueSource(strings = {
			"Mozilla/5.0 (compatible; Googlebot/2.1; +http://www.google.com/bot.html)",
			"Mozilla/5.0 AppleWebKit/537.36 (KHTML, like Gecko; compatible; bingbot/2.0; +http://www.bing.com/bingbot.htm)",
			"Mozilla/5.0 (compatible; SemrushBot/7~bl; +http://www.semrush.com/bot.html)",
			"Mozilla/5.0 (compatible; SeznamBot/4.0; +https://o-seznam.cz/napoveda/vyhledavani/en/seznambot-crawler/)",
			"Mozilla/5.0 (compatible; AhrefsBot/7.0; +http://ahrefs.com/robot/)",
		})
		void 검색엔진_크롤러_true(String userAgent) {
			System.out.println("=== 검색엔진 크롤러 UA: " + userAgent + " ===");

			assertTrue(BotDetector.isBot(userAgent));
		}
	}

	// -------------------------------------------------------------------------
	// 메신저 링크 미리보기 봇
	// -------------------------------------------------------------------------

	@Nested
	@DisplayName("메신저 링크 미리보기 봇 - 봇으로 판별")
	class LinkPreviewBots {

		@ParameterizedTest(name = "[{index}] {0}")
		@DisplayName("Slackbot/Discordbot/TelegramBot/KakaoTalk 등 - true 반환")
		@ValueSource(strings = {
			"Slackbot-LinkExpanding 1.0 (+https://api.slack.com/robots)",
			"Mozilla/5.0 (compatible; Discordbot/2.0; +https://discordapp.com)",
			"TelegramBot (like TwitterBot)",
			"KakaoTalk-Scrap/1.0",
			"facebookexternalhit/1.1 (+http://www.facebook.com/externalhit_uatext.php)",
		})
		void 링크미리보기_봇_true(String userAgent) {
			System.out.println("=== 링크 미리보기 봇 UA: " + userAgent + " ===");

			assertTrue(BotDetector.isBot(userAgent));
		}
	}

	// -------------------------------------------------------------------------
	// 실제 브라우저
	// -------------------------------------------------------------------------

	@Nested
	@DisplayName("실제 브라우저 - 봇 아님으로 판별")
	class RealBrowsers {

		@ParameterizedTest(name = "[{index}] {0}")
		@DisplayName("Chrome/Safari/Firefox 등 - false 반환")
		@ValueSource(strings = {
			"Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36",
			"Mozilla/5.0 (iPhone; CPU iPhone OS 18_7 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/27.0.1 Mobile/15E148 Safari/604.1",
			"Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:109.0) Gecko/20100101 Firefox/119.0",
		})
		void 일반_브라우저_false(String userAgent) {
			System.out.println("=== 일반 브라우저 UA: " + userAgent + " ===");

			assertFalse(BotDetector.isBot(userAgent));
		}
	}

	// -------------------------------------------------------------------------
	// 경계값 처리
	// -------------------------------------------------------------------------

	@Nested
	@DisplayName("경계값 처리")
	class EdgeCases {

		@Test
		@DisplayName("userAgent null - true 반환 (봇으로 취급)")
		void userAgent_null_true() {
			System.out.println("=== userAgent null ===");

			assertTrue(BotDetector.isBot(null));
		}

		@Test
		@DisplayName("userAgent 빈 문자열 - true 반환 (봇으로 취급)")
		void userAgent_빈문자열_true() {
			System.out.println("=== userAgent 빈 문자열 ===");

			assertTrue(BotDetector.isBot(""));
		}

		@Test
		@DisplayName("userAgent 공백만 - true 반환 (봇으로 취급)")
		void userAgent_공백만_true() {
			System.out.println("=== userAgent 공백만 ===");

			assertTrue(BotDetector.isBot("   "));
		}

		@Test
		@DisplayName("대소문자 혼용(bOt) - 대소문자 무관하게 true 반환")
		void 대소문자_혼용_true() {
			String userAgent = "Some-Custom-CrAwLeR/1.0";
			System.out.println("=== 대소문자 혼용 UA: " + userAgent + " ===");

			assertTrue(BotDetector.isBot(userAgent));
		}
	}
}
