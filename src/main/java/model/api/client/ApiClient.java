package model.api.client;

import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

import static params.GeneralParam.BASE_URL;

/**
 * The one place that knows how to talk to the site's API: base URL, body format and reporting.
 * Every request and response is attached to the Allure report by {@link AllureRestAssured}.
 */
public final class ApiClient {

    private static final RequestSpecification BASE_SPEC = new RequestSpecBuilder()
            .setBaseUri(BASE_URL)
            // The site's API takes HTML-form fields, not JSON.
            .setContentType(ContentType.URLENC)
            .addFilter(new AllureRestAssured())
            .build();

    private ApiClient() {
    }

    /** A new request with the common settings; each call gets its own copy, so threads never share one. */
    public static RequestSpecification request() {
        return RestAssured.given().spec(BASE_SPEC);
    }
}
