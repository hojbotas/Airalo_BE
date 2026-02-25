package com.airalo.partner.model;

/**
 * Describes the order we want to submit.
 *
 * The API client converts this into multipart form fields.
 */
public class SubmitOrderRequest {

    private final String packageId;
    private final int quantity;
    private final String description;
    private final String type; // for this endpoint, "sim" is the only allowed value

    public SubmitOrderRequest(String packageId, int quantity, String description) {
        this(packageId, quantity, description, "sim");
    }

    public SubmitOrderRequest(String packageId, int quantity, String description, String type) {
        this.packageId = packageId;
        this.quantity = quantity;
        this.description = description;
        this.type = type;
    }

    public String getPackageId() {
        return packageId;
    }

    public int getQuantity() {
        return quantity;
    }

    public String getDescription() {
        return description;
    }

    public String getType() {
        return type;
    }
}