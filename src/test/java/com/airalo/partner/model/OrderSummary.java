package com.airalo.partner.model;

import java.util.List;

/**
 * Compact view of a successful Submit Order response.
 *
 * Only contains fields that the tests assert on.
 */
public class OrderSummary {

    private final String orderId;
    private final String packageId;
    private final int quantity;
    private final List<String> iccids;

    public OrderSummary(String orderId, String packageId, int quantity, List<String> iccids) {
        this.orderId = orderId;
        this.packageId = packageId;
        this.quantity = quantity;
        this.iccids = iccids;
    }

    public String getOrderId() {
        return orderId;
    }

    public String getPackageId() {
        return packageId;
    }

    public int getQuantity() {
        return quantity;
    }

    public List<String> getIccids() {
        return iccids;
    }
}