package com.example.UnifiedAPI.service;

import com.example.UnifiedAPI.entity.RecoveryCode;
import com.example.UnifiedAPI.entity.TotpSecret;
import com.example.UnifiedAPI.entity.User;
import com.example.UnifiedAPI.exception.InvalidOperationException;
import com.example.UnifiedAPI.exception.ResourceNotFoundException;
import com.example.UnifiedAPI.repository.RecoveryCodeRepository;
import com.example.UnifiedAPI.repository.TotpSecretRepository;
import com.google.zxing.qrcode.encoder.QRCode;
import dev.samstevens.totp.code.*;
import dev.samstevens.totp.exceptions.QrGenerationException;
import dev.samstevens.totp.qr.QrData;
import dev.samstevens.totp.qr.QrGenerator;
import dev.samstevens.totp.qr.ZxingPngQrGenerator;
import dev.samstevens.totp.secret.DefaultSecretGenerator;
import dev.samstevens.totp.secret.SecretGenerator;
import dev.samstevens.totp.time.SystemTimeProvider;
import dev.samstevens.totp.time.TimeProvider;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.jasypt.encryption.StringEncryptor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TotpService {

    private static final Logger log = LoggerFactory.getLogger(TotpService.class);
    private static final String ISSUER = "UnifyAPI";
    private static final int RECOVERY_CODE_COUNT = 10;

    private final TotpSecretRepository totpSecretRepository;
    private final RecoveryCodeRepository recoveryCodeRepository ;
    private final StringEncryptor stringEncryptor;

    private final SecretGenerator secretGenerator = new DefaultSecretGenerator();
    private final QrGenerator qrGenerator = new ZxingPngQrGenerator();
    private final TimeProvider timeProvider = new SystemTimeProvider();
    private final CodeGenerator codeGenerator = new DefaultCodeGenerator();
    private final CodeVerifier codeVerifier = new DefaultCodeVerifier(codeGenerator,timeProvider);

    @Transactional
    public SetupResult startSetup(User user)
    {
        totpSecretRepository.findByUser_Id(user.getId()).ifPresent(existing->{
                if(existing.isEnabled())
                {
                    throw new InvalidOperationException("MFA already Enabled");
                }

                totpSecretRepository.delete(existing);
        });

        String secret = secretGenerator.generate();
        String encryptedSecret = stringEncryptor.encrypt(secret);

        TotpSecret totpSecret = new TotpSecret();
        totpSecret.setUser(user);
        totpSecret.setSecretEncrypted(encryptedSecret);
        totpSecret.setEnabled(false);
        totpSecret.setCreatedAt(LocalDateTime.now());
        totpSecretRepository.save(totpSecret);

        String qrDataUri = buildQRCode(secret , user.getEmail());

        log.info("MFA SetUp Initiated for User {} ", user.getEmail());

        return new SetupResult(secret,qrDataUri);

    }

    private String buildQRCode(String secret, String email) {

        QrData data = new QrData.Builder()
                .label(email)
                .secret(secret)
                .issuer(ISSUER)
                .algorithm(HashingAlgorithm.SHA1)
                .digits(6)
                .period(30)
                .build();

        try {
            byte[] imageData = qrGenerator.generate(data);
            String mimeType = qrGenerator.getImageMimeType();
            return "data:" + mimeType + ";base64,"+Base64.getEncoder().encodeToString(imageData);
        } catch(QrGenerationException e)
        {
            throw new RuntimeException("Failed to generate QR Code" , e);
        }

    }

    @Transactional
    public List<String> verifySetup(User user , String code)
    {
        TotpSecret totpSecret = totpSecretRepository.findByUser_Id(user.getId())
                .orElseThrow(()-> new ResourceNotFoundException("No MFA Setup Pending for this user"));

        if(totpSecret.isEnabled())
        {
            throw new InvalidOperationException("MFA Already Enabled");
        }

        String secret = stringEncryptor.decrypt(totpSecret.getSecretEncrypted());

        if(!codeVerifier.isValidCode(secret,code))
        {
            throw new InvalidOperationException("Invalid Verifier Code ");
        }

        totpSecret.enable();
        totpSecretRepository.save(totpSecret);

        List<String> plainTextCodes = generateRecoveryCodes(user);

        log.info("MFA Enabled for user {} ", user.getId());
        return plainTextCodes;
    }

    public boolean verifyCode(User user , String code)
    {
        TotpSecret totpSecret = totpSecretRepository.findByUser_Id(user.getId())
                .orElseThrow(()->new ResourceNotFoundException("MFA Not setup or enabled for this user"));

        if(!totpSecret.isEnabled())
        {
            throw new InvalidOperationException("MFA Not setup for this user");
        }

        String secret = stringEncryptor.decrypt(totpSecret.getSecretEncrypted());

        return codeVerifier.isValidCode(secret,code);
    }

    @Transactional
    public boolean verifyRecoveryCode(User user , String plainText)
    {
        String hash = hashCode(plainText);

        RecoveryCode code = recoveryCodeRepository.findByCodeHashAndUser_Id(hash,user.getId())
                .orElseThrow(()->new ResourceNotFoundException("No such Account with this reovery code found"));

        if(code==null||code.isUsed())
        {
            return false;
        }

        code.markUsed();
        recoveryCodeRepository.save(code);

        log.info("Recovery Code used for user {} ",user.getId());

         return true;
    }

    @Transactional
    public void disable(User user)
    {
        totpSecretRepository.findByUser_Id(user.getId())
                .ifPresent(totpSecretRepository::delete);

        recoveryCodeRepository.deleteByUserId(user.getId());
        log.info("MFA Disabled for User {} and all it related codes have been removed",user.getId());

    }

    public boolean isEnabled(Long userId)
    {
        return totpSecretRepository.findByUser_Id(userId)
                .map(TotpSecret::isEnabled)
                .orElse(false);
    }

    private List<String> generateRecoveryCodes(User user) {
        recoveryCodeRepository.deleteByUserId(user.getId());
        SecureRandom random = new SecureRandom();
        List<String> plainTextCodes = new ArrayList<>();

        for (int i = 0; i < RECOVERY_CODE_COUNT; i++) {
            byte[] bytes = new byte[6];
            random.nextBytes(bytes);
            String plainText = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
            plainTextCodes.add(plainText);

            RecoveryCode recoveryCode = new RecoveryCode();
            recoveryCode.setUser(user);
            recoveryCode.setCodeHash(hashCode(plainText));
            recoveryCode.setCreatedAt(LocalDateTime.now());
            recoveryCodeRepository.save(recoveryCode);
        }

        return plainTextCodes;
    }

    private String hashCode(String plainText)
    {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(plainText.getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(hash);
        } catch (Exception e) {
            throw new RuntimeException("FAILED to hash recovery codes",e);
        }
    }

    public static class SetupResult {
        private final String secret;
        private final String qrDataUri ;

        public SetupResult(String secret, String qrDataUri) {
            this.secret = secret;
            this.qrDataUri = qrDataUri;
        }

        public String getQrDataUri() {
            return qrDataUri;
        }

        public String getSecret() {
            return secret;
        }
    }








}
