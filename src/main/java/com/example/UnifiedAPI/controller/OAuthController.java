package com.example.UnifiedAPI.controller;

import com.example.UnifiedAPI.service.OAuthService;
import com.example.UnifiedAPI.util.AuthContext;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/api/oauth")
@RequiredArgsConstructor
public class OAuthController {

    private final OAuthService oAuthService ;
    private final AuthContext authContext;

    @Value("${app.frontend.success-redirect}")
    private String frontendSuccessRedirect ;

    @GetMapping("/connect")
    public ResponseEntity<Map<String,String>> connect(@RequestParam String connector)
    {
        Long tenantId = authContext.getTenantId();
        Long userId = authContext.getUserId();
        String authUrl = oAuthService.generateAuthUrl(connector,tenantId,userId);
        return ResponseEntity.ok(Map.of("authUrl",authUrl));
    }

    @GetMapping("/callback")
    public void callback(@RequestParam(value = "code" , required = false) String authCode , @RequestParam(value = "spapi_oauth_code" , required = false) String spapiAuthCode , @RequestParam("state") String state, HttpServletResponse response) throws IOException
    {
        oAuthService.handleCallBack(authCode,spapiAuthCode,state);
        response.sendRedirect(frontendSuccessRedirect);
    }

    @PostMapping("/disconnect")
    public ResponseEntity<Map<String,String>> disconnect(@RequestParam String connector)
    {
        Long tenantId = authContext.getTenantId();
        oAuthService.disconnect(connector,tenantId);
        return ResponseEntity.ok(Map.of("message",connector+" disconnected Succesfully"));
    }




}
