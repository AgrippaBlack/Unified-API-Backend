package com.example.UnifiedAPI.dto;

import jakarta.validation.constraints.NotBlank;

public class MfaLoginRequest {

    @NotBlank(message = "Challenege token is required")
    private String challengeToken;

    private String code ;
    private String recoveryCode ;

    public MfaLoginRequest() {
    }

    public String getChallengeToken() {
        return challengeToken;
    }

    public void setChallengeToken(String challengeToken) {
        this.challengeToken = challengeToken;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getRecoveryCode() {
        return recoveryCode;
    }

    public void setRecoveryCode(String recoveryCode) {
        this.recoveryCode = recoveryCode;
    }
}
