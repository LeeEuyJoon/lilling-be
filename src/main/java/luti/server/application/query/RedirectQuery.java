package luti.server.application.query;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import luti.server.application.result.RedirectResult;

public class RedirectQuery implements IQuery<RedirectResult> {

    private final String shortCode;
    private final String userAgent;

    @JsonCreator
    public RedirectQuery(@JsonProperty("shortCode") String shortCode, @JsonProperty("userAgent") String userAgent) {
        this.shortCode = shortCode;
        this.userAgent = userAgent;
    }

    public String getShortCode() {
        return shortCode;
    }

    public String getUserAgent() {
        return userAgent;
    }
}
