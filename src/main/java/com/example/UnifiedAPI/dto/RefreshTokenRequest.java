package com.example.UnifiedAPI.dto;

import jakarta.validation.constraints.NotBlank;

public class RefreshTokenRequest {

    @NotBlank(message = "Refresh Token Plain Text is Mandatory")
    private String refreshTokenPlainText ;

    public String getRefreshTokenPlainText() {
        return refreshTokenPlainText;
    }

    public void setRefreshTokenPlainText(String refreshTokenPlainText) {
        this.refreshTokenPlainText = refreshTokenPlainText;
    }
}
