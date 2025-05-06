package com.mct.dms.dto.digitalSignature;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class SignatureVerificationResponse {
    private boolean valid;
    private Long documentId;
    private String message;
    private LocalDateTime verificationTime; // ✅ Keep as LocalDateTime
    private String algorithm;
    private String publicKeyFingerprint;
    private String signer; // optional
}
