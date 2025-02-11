package com.mct.dms.repositories;

import lombok.Getter;
import lombok.Setter;

import java.security.PublicKey;

@Getter
@Setter
public class SignatureVerificationRequest {

    private String base64Signature;
    private PublicKey publicKey;
}
