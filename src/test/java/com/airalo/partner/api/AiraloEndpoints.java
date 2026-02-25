package com.airalo.partner.api;

/**
 * Physical REST paths for the Partner API.
 */
public final class AiraloEndpoints {

    private AiraloEndpoints() {}

    /** POST /v2/token */
    public static final String TOKEN = "/v2/token";

    /** POST /v2/orders */
    public static final String SUBMIT_ORDER = "/v2/orders";

    /** GET /v2/sims/{sim_iccid} */
    private static final String GET_ESIM_TEMPLATE = "/v2/sims/%s";

    public static String getEsim(String iccid) {
        return String.format(GET_ESIM_TEMPLATE, iccid);
    }
}