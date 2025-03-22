package com.mct.dms.util.digitalsignatureUtils;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;

import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.spec.PKCS8EncodedKeySpec;

public class KeyEncryptionUtils {

    private static final String ALGORITHM = "AES";
    private static final int KEY_SIZE = 128; // AES key size

    // Generate a new AES key (for demonstration purposes)
    public static SecretKey generateSecretKey() throws Exception {
        KeyGenerator keyGenerator = KeyGenerator.getInstance(ALGORITHM);
        keyGenerator.init(KEY_SIZE);
        return keyGenerator.generateKey();
    }

    // Encrypt the private key using AES
    public static byte[] encryptPrivateKey(PrivateKey privateKey, SecretKey secretKey) throws Exception {
        Cipher cipher = Cipher.getInstance(ALGORITHM);
        cipher.init(Cipher.ENCRYPT_MODE, secretKey);
        return cipher.doFinal(privateKey.getEncoded());
    }

    // Decrypt the private key using AES
    public static PrivateKey decryptPrivateKey(byte[] encryptedPrivateKey, SecretKey secretKey) throws Exception {
        Cipher cipher = Cipher.getInstance(ALGORITHM);
        cipher.init(Cipher.DECRYPT_MODE, secretKey);
        byte[] decryptedKeyBytes = cipher.doFinal(encryptedPrivateKey);

        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
        return keyFactory.generatePrivate(new PKCS8EncodedKeySpec(decryptedKeyBytes));
    }

    // Example usage
    public static void main(String[] args) throws Exception {
        // Generate a secret key (in practice, securely store and retrieve this key)
        SecretKey secretKey = generateSecretKey();

        // Example private key (replace with actual private key)
        PrivateKey privateKey = KeyGenerationUtils.generateRSAKeyPair().getPrivate();

        // Encrypt the private key
        byte[] encryptedPrivateKey = encryptPrivateKey(privateKey, secretKey);

        // Decrypt the private key
        PrivateKey decryptedPrivateKey = decryptPrivateKey(encryptedPrivateKey, secretKey);

        // Verify that the decrypted key matches the original key
        System.out.println("Keys match: " + privateKey.equals(decryptedPrivateKey));
    }
}