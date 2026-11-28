package com.example.UnifiedAPI.dto;

import java.util.List;

public class MfaVerifySetupResponse {

    private String message ;
    private List<String> recoveryCodes;

    public MfaVerifySetupResponse() {
    }

    public MfaVerifySetupResponse(List<String> recoveryCodes, String message) {
        this.recoveryCodes = recoveryCodes;
        this.message = message;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public List<String> getRecoveryCodes() {
        return recoveryCodes;
    }

    public void setRecoveryCodes(List<String> recoveryCodes) {
        this.recoveryCodes = recoveryCodes;
    }
}
