package com.example.UnifiedAPI.service;

import lombok.RequiredArgsConstructor;
import org.jasypt.encryption.StringEncryptor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EncryptionService {

    private final StringEncryptor stringEncryptor;

    public String encrypt(String value)
    {
        if(value==null)
        {
            return null;
        }
        return stringEncryptor.encrypt(value);
    }

    public String decrypt(String encryptedValue)
    {
        if(encryptedValue==null)
        {
            return null;
        }
        return stringEncryptor.decrypt(encryptedValue);
    }


}
