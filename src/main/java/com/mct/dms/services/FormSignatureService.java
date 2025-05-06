package com.mct.dms.services;

import com.mct.dms.entities.digitalSignature.KeyPairEntity;
import com.mct.dms.repositories.digitalSignature.KeyPairRepository;
import com.mct.dms.services.digitalSignture.DigitalSignatureService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.security.KeyPair;
import java.security.PrivateKey;
import java.util.Base64;
import java.util.Optional;

@Service
public class FormSignatureService {


    @Autowired
    private DigitalSignatureService digitalSignatureService;

    @Autowired
    private KeyPairRepository  keyPairRepository;

    public String signForm(String formContent, String userEmail) throws Exception {
        // Check if the user already has a key pair
        Optional<KeyPairEntity> keyPairEntityOptional = keyPairRepository.findByUserEmail(userEmail);

        PrivateKey privateKey;
        if (keyPairEntityOptional.isPresent()) {
            // Use existing private key
            KeyPairEntity keyPairEntity = keyPairEntityOptional.get();
            privateKey = digitalSignatureService.getPrivateKeyFromString(keyPairEntity.getPrivateKey());
        } else {
            // Generate a new key pair
            KeyPair keyPair = digitalSignatureService.generateKeyPair();
            KeyPairEntity keyPairEntity = new KeyPairEntity();
            keyPairEntity.setUserEmail(userEmail);
            keyPairEntity.setPublicKey(Base64.getEncoder().encodeToString(keyPair.getPublic().getEncoded()));
            keyPairEntity.setPrivateKey(Base64.getEncoder().encodeToString(keyPair.getPrivate().getEncoded()));
            keyPairRepository.save(keyPairEntity);
            privateKey = keyPair.getPrivate();
        }

        // Sign the form content
        return digitalSignatureService.signDocument(formContent, privateKey);
    }
}
