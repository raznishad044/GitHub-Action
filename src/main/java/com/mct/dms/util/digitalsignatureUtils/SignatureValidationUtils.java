package com.mct.dms.util.digitalsignatureUtils;

import java.security.cert.CertificateExpiredException;
import java.security.cert.CertificateNotYetValidException;
import java.security.cert.X509Certificate;
import java.util.Date;

public class SignatureValidationUtils {

    // ✅ Validate if a digital signature is still valid
    public static boolean isSignatureValid(X509Certificate certificate) {
        try {
            // Get the current date
            Date currentDate = new Date();

            // Check if the certificate is still valid
            certificate.checkValidity(currentDate);
            return true;
        } catch (CertificateExpiredException e) {
            System.out.println("❌ Signature Expired: " + e.getMessage());
            return false;
        } catch (CertificateNotYetValidException e) {
            System.out.println("❌ Signature Not Yet Valid: " + e.getMessage());
            return false;
        }
    }
}
