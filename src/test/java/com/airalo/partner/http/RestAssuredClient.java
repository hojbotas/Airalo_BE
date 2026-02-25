package com.airalo.partner.http;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

import java.net.URL;
import java.util.Map;

import static io.restassured.RestAssured.given;

/**
 * Wrapper over REST-assured.
 *
 * Exposes only the operations required by the API client.
 *
 */
public class RestAssuredClient {

    public RestAssuredClient(URL baseUrl) {
        RestAssured.baseURI = baseUrl.toString();
    }

    /**
     * Sends a multipart/form-data POST without authentication.
     * Used for the access-token endpoint.
     */
    public Response postMultipart(String path, Map<String, ?> fields) {
        var req = given()
                .accept(ContentType.JSON);

        for (Map.Entry<String, ?> entry : fields.entrySet()) {
            if (entry.getValue() != null) {
                req = req.multiPart(entry.getKey(), String.valueOf(entry.getValue()));
            }
        }

        return req
                .when()
                .post(path)
                .andReturn();
    }

    /**
     * Sends a multipart/form-data POST with a Bearer token.
     * Used for the Submit Order endpoint.
     */
    public Response postMultipartAuth(String path, String bearerToken, Map<String, ?> fields) {
        var req = given()
                .header("Authorization", "Bearer " + bearerToken)
                .accept(ContentType.JSON);

        for (Map.Entry<String, ?> entry : fields.entrySet()) {
            if (entry.getValue() != null) {
                req = req.multiPart(entry.getKey(), String.valueOf(entry.getValue()));
            }
        }

        return req
                .when()
                .post(path)
                .andReturn();
    }

    /**
     * Sends a GET with a Bearer token and optional query parameters.
     * Used for the Get eSIM endpoint.
     */
    public Response get(String path, String bearerToken, Map<String, ?> queryParams) {
        var req = given()
                .header("Authorization", "Bearer " + bearerToken)
                .accept(ContentType.JSON);

        if (queryParams != null && !queryParams.isEmpty()) {
            req = req.queryParams(queryParams);
        }

        return req
                .when()
                .get(path)
                .andReturn();
    }
}