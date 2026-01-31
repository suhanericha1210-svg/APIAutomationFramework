package com.api.test.util;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.Map;

import static io.restassured.RestAssured.given;

public class RestAssuredUtil {

    // Factory method to build RequestSpecification
    public static RequestSpecification getRequestSpec(Map<String, String> queryParam,
                                                      Map<String, String> headers) {

        RequestSpecBuilder builder = new RequestSpecBuilder();

        // Set Content-Type
        builder.setContentType(ContentType.JSON);

        // Add headers if present
        if (headers != null && !headers.isEmpty()) {
            builder.addHeaders(headers);
        }

        // Add query params if present
        if (queryParam != null && !queryParam.isEmpty()) {
            builder.addQueryParams(queryParam);
        }

        return builder.build();
    }

    // Your main API method
    public static Response getResponse(Map<String, String> queryParam,
                                       Map<String, String> headers,
                                       String url) {

        RequestSpecification requestSpec = getRequestSpec(queryParam, headers);

        Response response =
                given()
                        .spec(requestSpec)          // use built spec here
                        .when()
                        .get(url)
                        .then()
                        .assertThat()
                        .statusCode(200)
                        .extract()
                        .response();

        return response;
    }
}
