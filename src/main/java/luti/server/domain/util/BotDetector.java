package luti.server.domain.util;

import java.util.regex.Pattern;

public class BotDetector {

    private static final Pattern BOT_PATTERN = Pattern.compile(
            "bot|crawler|spider|slurp|facebookexternalhit|Slackbot|Discordbot|TelegramBot|KakaoTalk", Pattern.CASE_INSENSITIVE
    );

    public static boolean isBot(String userAgent) {
        if (userAgent == null || userAgent.isBlank()) {
            return true;
        }
        return BOT_PATTERN.matcher(userAgent).find();
    }
}
