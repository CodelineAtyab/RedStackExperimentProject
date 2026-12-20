package com.redstack.cryptolab;

import javax.crypto.Cipher;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.security.Key;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

public class CryptoLab {

    private static final String CIPHER = "RSA/ECB/PKCS1Padding";
    private static final String MESSAGE = "Assalam O Alaikum Red Stack";

    public static void main(String[] args) throws Exception {
        String privatePath = args.length > 0 ? args[0] : "keys/private.pem";
        String publicPath = args.length > 1 ? args[1] : "keys/public.pem";

        // Step 1: load the keys from .pem files
        PrivateKey privateKey = loadPrivateKey(privatePath);
        PublicKey publicKey = loadPublicKey(publicPath);

        // Step 2: lock with the private key, unlock with the public key
        System.out.println("== Private key -> Public key ==");
        String signed = encryptWithPrivateKey(MESSAGE, privateKey);
        printResult(MESSAGE, signed, decryptWithPublicKey(signed, publicKey));

        System.out.println();

        // Step 3: lock with the public key, unlock with the private key
        System.out.println("== Public key -> Private key ==");
        String secret = encryptWithPublicKey(MESSAGE, publicKey);
        printResult(MESSAGE, secret, decryptWithPrivateKey(secret, privateKey));

        System.out.println();

        // Step 4: the attacker only has the public key
        System.out.println("== Attacker: Public key -> Public key ==");
        String attackerText = encryptWithPublicKey(MESSAGE, publicKey);
        try {
            String result = decryptWithPublicKey(attackerText, publicKey);
            System.out.println("Unexpected success: " + result);
        } catch (GeneralSecurityException e) {
            System.out.println("Decryption failed: " + e.getClass().getSimpleName());
        }
    }

    // ---------- Step 1: load keys ----------

    public static PrivateKey loadPrivateKey(String pemFilePath) throws IOException, GeneralSecurityException {
        byte[] der = readPem(pemFilePath, "PRIVATE KEY"); // PKCS#8
        return KeyFactory.getInstance("RSA").generatePrivate(new PKCS8EncodedKeySpec(der));
    }

    public static PublicKey loadPublicKey(String pemFilePath) throws IOException, GeneralSecurityException {
        byte[] der = readPem(pemFilePath, "PUBLIC KEY"); // X.509 SubjectPublicKeyInfo
        return KeyFactory.getInstance("RSA").generatePublic(new X509EncodedKeySpec(der));
    }

    /** A PEM file is Base64 text between BEGIN and END lines. Strip them and decode. */
    private static byte[] readPem(String pemFilePath, String type) throws IOException {
        String pem = Files.readString(Path.of(pemFilePath), StandardCharsets.UTF_8);
        String begin = "-----BEGIN " + type + "-----";
        String end = "-----END " + type + "-----";
        if (!pem.contains(begin)) {
            throw new IllegalArgumentException(pemFilePath + " does not start with " + begin
                    + " (convert PKCS#1 keys with: openssl pkcs8 -topk8 -nocrypt -in old.pem -out private.pem)");
        }
        String base64 = pem.substring(pem.indexOf(begin) + begin.length(), pem.indexOf(end))
                .replaceAll("\\s", "");
        return Base64.getDecoder().decode(base64);
    }

    // ---------- Step 2: private -> public ----------

    public static String encryptWithPrivateKey(String text, PrivateKey key) throws GeneralSecurityException {
        return encrypt(text, key);
    }

    public static String decryptWithPublicKey(String base64Text, PublicKey key) throws GeneralSecurityException {
        return decrypt(base64Text, key);
    }

    // ---------- Step 3: public -> private ----------

    public static String encryptWithPublicKey(String text, PublicKey key) throws GeneralSecurityException {
        return encrypt(text, key);
    }

    public static String decryptWithPrivateKey(String base64Text, PrivateKey key) throws GeneralSecurityException {
        return decrypt(base64Text, key);
    }

    // ---------- helpers ----------

    private static String encrypt(String text, Key key) throws GeneralSecurityException {
        Cipher cipher = Cipher.getInstance(CIPHER);
        cipher.init(Cipher.ENCRYPT_MODE, key);
        byte[] encrypted = cipher.doFinal(text.getBytes(StandardCharsets.UTF_8));
        return Base64.getEncoder().encodeToString(encrypted);
    }

    private static String decrypt(String base64Text, Key key) throws GeneralSecurityException {
        Cipher cipher = Cipher.getInstance(CIPHER);
        cipher.init(Cipher.DECRYPT_MODE, key);
        byte[] decrypted = cipher.doFinal(Base64.getDecoder().decode(base64Text));
        return new String(decrypted, StandardCharsets.UTF_8);
    }

    private static void printResult(String original, String encrypted, String decrypted) {
        System.out.println("Original  : " + original);
        System.out.println("Encrypted : " + encrypted + " (" + encrypted.length() + " chars)");
        System.out.println("Decrypted : " + decrypted);
        System.out.println("Match     : " + original.equals(decrypted));
    }
}
