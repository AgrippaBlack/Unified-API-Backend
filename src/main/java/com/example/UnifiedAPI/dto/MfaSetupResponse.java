package com.example.UnifiedAPI.dto;

public class MfaSetupResponse {

    private String secret ;
    private String qrDataUri ;

    public MfaSetupResponse(String secret, String qrDataUri) {
        this.secret = secret;
        this.qrDataUri = qrDataUri;
    }

    public MfaSetupResponse() {
    }

    public String getSecret() {
        return secret;
    }

    public void setSecret(String secret) {
        this.secret = secret;
    }

    public String getQrDataUri() {
        return qrDataUri;
    }

    public void setQrDataUri(String qrDataUri) {
        this.qrDataUri = qrDataUri;
    }
}
