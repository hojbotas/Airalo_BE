package com.airalo.partner.api;

import com.airalo.partner.config.TestConfig;
import com.airalo.partner.http.RestAssuredClient;
import com.airalo.partner.model.EsimSummary;
import com.airalo.partner.model.OrderSummary;
import com.airalo.partner.model.SubmitOrderRequest;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * High-level wrapper for the Airalo Partner API.
 *
 * Encapsulates HTTP and JSON details so test code can stay focused
 * on behaviour and assertions.
 */
public class AiraloPartnerApiClient {

    private final TestConfig config;
    private final RestAssuredClient http;

    public AiraloPartnerApiClient(TestConfig config) {
        this.config = config;
        this.http = new RestAssuredClient(config.getBaseUrl());
    }

    /**
     * Obtains an access token using the client credentials grant.
     * Endpoint: POST /v2/token
     */
    public String getAccessToken() {
        Map<String, Object> form = new LinkedHashMap<>();
        form.put("client_id", config.getClientId());
        form.put("client_secret", config.getClientSecret());
        form.put("grant_type", "client_credentials");

        Response response = http.postMultipart(AiraloEndpoints.TOKEN, form);

        if (response.statusCode() != 200) {
            throw new IllegalStateException("Token request failed: " + response.statusCode()
                    + " " + response.asString());
        }

        JsonPath json = response.jsonPath();
        String token = json.getString("data.access_token");

        if (token == null || token.isBlank()) {
            throw new IllegalStateException("No data.access_token in token response: " + response.asString());
        }

        return token;
    }

    /**
     * Submits an order for eSIMs.
     * Endpoint: POST /v2/orders
     */
    public OrderSummary submitOrder(String accessToken, SubmitOrderRequest request) {
        Map<String, Object> form = new LinkedHashMap<>();
        form.put("quantity", String.valueOf(request.getQuantity()));
        form.put("package_id", request.getPackageId());
        form.put("type", request.getType());
        if (request.getDescription() != null) {
            form.put("description", request.getDescription());
        }

        Response response = http.postMultipartAuth(AiraloEndpoints.SUBMIT_ORDER, accessToken, form);

        if (response.statusCode() != 200) {
            throw new IllegalStateException("Submit order failed: " + response.statusCode()
                    + " " + response.asString());
        }

        JsonPath json = response.jsonPath();

        String orderId = String.valueOf(json.getInt("data.id"));
        String packageId = json.getString("data.package_id");
        int quantity = Integer.parseInt(json.getString("data.quantity"));

        List<String> iccids = json.getList("data.sims.iccid", String.class);
        if (iccids == null || iccids.isEmpty()) {
            throw new IllegalStateException("Order response contained no eSIM ICCIDs: " + response.asString());
        }

        return new OrderSummary(orderId, packageId, quantity, iccids);
    }

    /**
     * Retrieves details of a specific eSIM by ICCID.
     * Endpoint: GET /v2/sims/{sim_iccid}
     */
    public EsimSummary getEsim(String accessToken, String iccid) {
        String path = AiraloEndpoints.getEsim(iccid);

        Map<String, Object> query = new LinkedHashMap<>();
        if (!config.getIncludeParam().isBlank()) {
            query.put("include", config.getIncludeParam());
        }

        Response response = http.get(path, accessToken, query);

        if (response.statusCode() != 200) {
            throw new IllegalStateException("Get eSIM failed for " + iccid + ": "
                    + response.statusCode() + " " + response.asString());
        }

        JsonPath json = response.jsonPath();

        String responseIccid = json.getString("data.iccid");
        String packageId = json.getString("data.simable.package_id");
        String qrCodeUrl = json.getString("data.qrcode_url");

        return new EsimSummary(responseIccid, packageId, qrCodeUrl);
    }
}