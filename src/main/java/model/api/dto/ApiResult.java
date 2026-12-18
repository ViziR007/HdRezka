package model.api.dto;

import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import lombok.Value;

/**
 * The answer of the site's API. The site always replies with HTTP 200 and puts the real status
 * in the body, e.g. {"responseCode": 201, "message": "User created!"}, so that body code is the one to check.
 */
@Value
public class ApiResult {
    private static final int BODY_PREVIEW_LENGTH = 200;

    int responseCode;
    String message;

    public static ApiResult from(Response response) {
        String body = response.asString();
        // An overloaded or bot-checking site answers with an HTML page; say so instead of a JSON parse error.
        if (!body.trim().startsWith("{")) {
            throw new IllegalStateException("API did not answer with JSON. HTTP " + response.statusCode() + ", body starts with: "
                    + body.substring(0, Math.min(body.length(), BODY_PREVIEW_LENGTH)));
        }
        JsonPath json = JsonPath.from(body);
        return new ApiResult(json.getInt("responseCode"), json.getString("message"));
    }
}
