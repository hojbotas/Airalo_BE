package com.airalo.partner.model;

/**
 * Compact view of the Get eSIM response.
 */
public class EsimSummary {

    private final String iccid;
    private final String packageId;
    private final String qrCodeUrl;

    public EsimSummary(String iccid, String packageId, String qrCodeUrl) {
        this.iccid = iccid;
        this.packageId = packageId;
        this.qrCodeUrl = qrCodeUrl;
    }

    public String getIccid() {
        return iccid;
    }

    public String getPackageId() {
        return packageId;
    }

    public String getQrCodeUrl() {
        return qrCodeUrl;
    }
}