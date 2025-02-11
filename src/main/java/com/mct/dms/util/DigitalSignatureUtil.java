package com.mct.dms.util;

import com.mct.dms.entities.SignatureEntity;

import java.security.*;
import java.util.Base64;

public class DigitalSignatureUtil {

    public static KeyPair generateKeyPair() throws NoSuchAlgorithmException {
        KeyPairGenerator keyGen = KeyPairGenerator.getInstance("RSA");
        keyGen.initialize(2048);
        return keyGen.generateKeyPair();
    }

    // Digitally Sign the Base64 Signature
    public static String signData(String base64Signature, PrivateKey privateKey) throws Exception {
        Signature signature = Signature.getInstance("SHA256withRSA");
        signature.initSign(privateKey);
        signature.update(base64Signature.getBytes());
        return Base64.getEncoder().encodeToString(signature.sign());
    }

    // Verify the Signature
    public static boolean verifySignature(String base64Signature, String signedData, PublicKey publicKey) throws Exception {
        Signature signature = Signature.getInstance("SHA256withRSA");
        signature.initVerify(publicKey);
        signature.update(base64Signature.getBytes());
        byte[] decodedSignature = Base64.getDecoder().decode(signedData);
        return signature.verify(decodedSignature);
    }

    public static void main(String[] args) throws Exception {
        // Generate Keys
        KeyPair keyPair = generateKeyPair();

        // Example Base64 Image String (replace with actual Base64)
        String base64Image = "Base64_Image_String";

        // Sign Data
        String signedData = signData(base64Image, keyPair.getPrivate());
        System.out.println("Signed Data: " + signedData);

        // Verify Signature
        boolean isValid = verifySignature(base64Image, signedData, keyPair.getPublic());
        System.out.println("Is Signature Valid? " + isValid);
    }
}
