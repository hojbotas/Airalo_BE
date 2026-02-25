package com.airalo.partner.tests;

import com.airalo.partner.api.AiraloPartnerApiClient;
import com.airalo.partner.config.TestConfig;
import com.airalo.partner.model.EsimSummary;
import com.airalo.partner.model.OrderSummary;
import com.airalo.partner.model.SubmitOrderRequest;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * End-to-end integration test for the Partner API:
 *
 *   1. Request an access token.
 *   2. Submit an order for a configurable number of eSIMs.
 *   3. Fetch each eSIM by ICCID and validate core fields.
 *
 * All variable values (base URL, package_id, quantity, include params)
 * are configured via airalo-test.properties.
 */
@Tag("integration")
public class SubmitOrderAndFetchEsimsTest {

    private static TestConfig config;
    private static AiraloPartnerApiClient apiClient;
    private static String accessToken;

    @BeforeAll
    static void initClientAndToken() {
        config = TestConfig.load();
        apiClient = new AiraloPartnerApiClient(config);
        accessToken = apiClient.getAccessToken();

        assertThat(accessToken)
                .as("access token should not be null or empty")
                .isNotBlank();
    }

    @Test
    @DisplayName("Submit order and validate all eSIMs from the order")
    void submitOrderAndValidateEsims() {
        String packageId = config.getTestPackageId();
        int quantity = config.getTestQuantity();
        String description = "Automation test order " + UUID.randomUUID();

        SubmitOrderRequest request = new SubmitOrderRequest(packageId, quantity, description);
        OrderSummary order = apiClient.submitOrder(accessToken, request);

        assertThat(order.getOrderId())
                .as("order ID")
                .isNotBlank();

        assertThat(order.getPackageId())
                .as("package_id in order")
                .isEqualTo(packageId);

        assertThat(order.getQuantity())
                .as("quantity in order")
                .isEqualTo(quantity);

        List<String> iccids = order.getIccids();
        assertThat(iccids)
                .as("ICCIDs returned by order")
                .hasSize(quantity)
                .allSatisfy(iccid -> assertThat(iccid).isNotBlank());

        for (String iccid : iccids) {
            EsimSummary esim = apiClient.getEsim(accessToken, iccid);

            assertThat(esim.getIccid())
                    .as("eSIM ICCID")
                    .isEqualTo(iccid);

            assertThat(esim.getPackageId())
                    .as("eSIM package_id")
                    .isEqualTo(packageId);

            assertThat(esim.getQrCodeUrl())
                    .as("eSIM QR code URL")
                    .isNotBlank();
        }
    }
}