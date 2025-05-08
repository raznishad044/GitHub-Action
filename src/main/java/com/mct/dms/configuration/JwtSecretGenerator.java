package com.mct.dms.configuration;

import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Encoders;
import io.jsonwebtoken.security.Keys;

public class JwtSecretGenerator {
    public static void main(String[] args) {
        byte[] keyBytes = Keys.secretKeyFor(SignatureAlgorithm.HS512).getEncoded();
        String base64Key = Encoders.BASE64.encode(keyBytes);
        System.out.println("Your new secure jwtSecret: " + base64Key);
    }
}
