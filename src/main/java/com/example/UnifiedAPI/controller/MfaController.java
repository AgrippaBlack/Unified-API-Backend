package com.example.UnifiedAPI.controller;

import com.example.UnifiedAPI.dto.MfaSetupResponse;
import com.example.UnifiedAPI.dto.MfaVerifyRequest;
import com.example.UnifiedAPI.dto.MfaVerifySetupResponse;
import com.example.UnifiedAPI.entity.User;
import com.example.UnifiedAPI.exception.InvalidOperationException;
import com.example.UnifiedAPI.exception.ResourceNotFoundException;
import com.example.UnifiedAPI.repository.UserRepository;
import com.example.UnifiedAPI.service.TotpService;
import com.example.UnifiedAPI.util.AuthContext;
import org.springframework.web.bind.annotation.RequestBody;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/mfa")
@RequiredArgsConstructor
public class MfaController {

    private final TotpService totpService;
    private final AuthContext authContext;
    private final UserRepository userRepository;

    @PostMapping("/enable")
    public ResponseEntity<MfaSetupResponse> enable()
    {
        User user = currentUser();
        TotpService.SetupResult result = totpService.startSetup(user);
        return ResponseEntity.ok(new MfaSetupResponse(result.getSecret(), result.getQrDataUri()));
    }

    @PostMapping("/verify-setup")
    public ResponseEntity<MfaVerifySetupResponse> verifySetup(@Valid @RequestBody MfaVerifyRequest request)
    {
        User user = currentUser();
        List<String> recoverCodes = totpService.verifySetup(user,request.getCode());
        return ResponseEntity.ok(new MfaVerifySetupResponse(recoverCodes,
                "Please store these Recovery Messages somewhere safely as it wont be shown again"));

    }

    @PostMapping("/disable")
    public ResponseEntity<Map<String,String>> disable(@Valid @RequestBody MfaVerifyRequest request)
    {
        User user = currentUser();

        if(!totpService.isEnabled(user.getId()))
        {
            throw new InvalidOperationException("MFA not setup for this user");
        }

        if(!totpService.verifyCode(user,request.getCode()))
        {
            throw new InvalidOperationException("Incorrect Code , please send correct MFA Code");
        }
        totpService.disable(user);
        return ResponseEntity.ok(Map.of("status","success","message","MFA disabled succesfully for this account"));
    }

    private User currentUser()
    {
        Long userId = authContext.getUserId();
        return userRepository.findById(userId)
                .orElseThrow(()->new ResourceNotFoundException("No such User Exists"));
    }


}
