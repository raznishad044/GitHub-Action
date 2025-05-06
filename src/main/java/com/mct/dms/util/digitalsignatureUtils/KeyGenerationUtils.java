package com.mct.dms.util.digitalsignatureUtils;

import org.bouncycastle.x509.X509V3CertificateGenerator;

import javax.security.auth.x500.X500Principal;
import java.math.BigInteger;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.cert.X509Certificate;
import java.util.Date;

public class KeyGenerationUtils {

    private static final int KEY_SIZE = 2048;
    private static final String SIGNATURE_ALGORITHM = "SHA256withRSA";
    private static final String DISTINGUISHED_NAME = "CN=DigitalSignature, O=MyCompany, L=MyCity, C=US";

    // 🔹 Generate an RSA Key Pair (Public & Private Key)
    public static KeyPair generateRSAKeyPair() {
        try {
            KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance("RSA");
            keyPairGenerator.initialize(KEY_SIZE, new SecureRandom());
            return keyPairGenerator.generateKeyPair();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Error generating RSA key pair", e);
        }
    }

    // 🔹 Generate a Self-Signed Certificate
    public static X509Certificate generateSelfSignedCertificate(KeyPair keyPair) {
        try {
            X509V3CertificateGenerator certGen = new X509V3CertificateGenerator();
            certGen.setSerialNumber(BigInteger.valueOf(System.currentTimeMillis()));
            certGen.setIssuerDN(new X500Principal(DISTINGUISHED_NAME));
            certGen.setNotBefore(new Date(System.currentTimeMillis()));
            certGen.setNotAfter(new Date(System.currentTimeMillis() + (365 * 24 * 60 * 60 * 1000L))); // 1 year validity
            certGen.setSubjectDN(new X500Principal(DISTINGUISHED_NAME));
            certGen.setPublicKey(keyPair.getPublic());
            certGen.setSignatureAlgorithm(SIGNATURE_ALGORITHM);

            return certGen.generateX509Certificate(keyPair.getPrivate(), "BC");
        } catch (Exception e) {
            throw new RuntimeException("Error generating self-signed certificate", e);
        }
    }
}
