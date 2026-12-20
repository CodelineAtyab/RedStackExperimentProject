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

/**
 * Hands-on RSA-2048 encryption/decryption lab demonstrating both key directions
 * and why an attacker cannot decrypt or re-sign without the matching key.
 */
public class CryptoLabApp {

    private static final String RSA_ALGORITHM = "RSA";
    private static final String RSA_TRANSFORMATION = "RSA/ECB/PKCS1Padding";

    public static void main(String[] args) throws Exception {
        PrivateKey privateKey = loadPrivateKey("keys/private.pem");
        PublicKey publicKey = loadPublicKey("keys/public.pem");

        String message = "Assalam O Alaikum Red Stack";

        System.out.println("== Private key -> Public key ==");
        String signedBase64 = encryptWithPrivateKey(message, privateKey);
        String verifiedText = decryptWithPublicKey(signedBase64, publicKey);
        System.out.println("Original  : " + message);
        System.out.println("Encrypted : " + signedBase64);
        System.out.println("Decrypted : " + verifiedText);
        System.out.println("Match     : " + message.equals(verifiedText));
        System.out.println();

        System.out.println("== Public key -> Private key ==");
        String secretBase64 = encryptWithPublicKey(message, publicKey);
        String decryptedText = decryptWithPrivateKey(secretBase64, privateKey);
        System.out.println("Original  : " + message);
        System.out.println("Encrypted : " + secretBase64);
        System.out.println("Decrypted : " + decryptedText);
        System.out.println("Match     : " + message.equals(decryptedText));
        System.out.println();

        System.out.println("== Attacker: Public key -> Public key ==");
        try {
            String forgedAttempt = encryptWithPublicKey(message, publicKey);
            decryptWithPublicKey(forgedAttempt, publicKey);
        } catch (GeneralSecurityException e) {
            System.out.println("Decryption failed: " + e.getClass().getSimpleName());
        }
    }

    /** Loads a PKCS#8 private key from a PEM file. */
    public static PrivateKey loadPrivateKey(String pemFilePath) throws IOException, GeneralSecurityException {
        byte[] keyBytes = readPemBytes(pemFilePath, "PRIVATE KEY");
        PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(keyBytes);
        return KeyFactory.getInstance(RSA_ALGORITHM).generatePrivate(spec);
    }

    /** Loads an X.509 public key from a PEM file. */
    public static PublicKey loadPublicKey(String pemFilePath) throws IOException, GeneralSecurityException {
        byte[] keyBytes = readPemBytes(pemFilePath, "PUBLIC KEY");
        X509EncodedKeySpec spec = new X509EncodedKeySpec(keyBytes);
        return KeyFactory.getInstance(RSA_ALGORITHM).generatePublic(spec);
    }

    /** Encrypts UTF-8 text using the private key and returns Base64. */
    public static String encryptWithPrivateKey(String text, PrivateKey key) throws GeneralSecurityException {
        byte[] encrypted = transformRsa(Cipher.ENCRYPT_MODE, key, text.getBytes(StandardCharsets.UTF_8));
        return Base64.getEncoder().encodeToString(encrypted);
    }

    /** Decrypts a Base64 string using the public key and returns UTF-8 text. */
    public static String decryptWithPublicKey(String base64Text, PublicKey key) throws GeneralSecurityException {
        byte[] decrypted = transformRsa(Cipher.DECRYPT_MODE, key, Base64.getDecoder().decode(base64Text));
        return new String(decrypted, StandardCharsets.UTF_8);
    }

    /** Encrypts UTF-8 text using the public key and returns Base64. */
    public static String encryptWithPublicKey(String text, PublicKey key) throws GeneralSecurityException {
        byte[] encrypted = transformRsa(Cipher.ENCRYPT_MODE, key, text.getBytes(StandardCharsets.UTF_8));
        return Base64.getEncoder().encodeToString(encrypted);
    }

    /** Decrypts a Base64 string using the private key and returns UTF-8 text. */
    public static String decryptWithPrivateKey(String base64Text, PrivateKey key) throws GeneralSecurityException {
        byte[] decrypted = transformRsa(Cipher.DECRYPT_MODE, key, Base64.getDecoder().decode(base64Text));
        return new String(decrypted, StandardCharsets.UTF_8);
    }

    private static byte[] readPemBytes(String pemFilePath, String label) throws IOException {
        String pem = Files.readString(Path.of(pemFilePath), StandardCharsets.UTF_8);
        String base64 = pem
                .replace("-----BEGIN " + label + "-----", "")
                .replace("-----END " + label + "-----", "")
                .replaceAll("\\s+", "");
        return Base64.getDecoder().decode(base64);
    }

    private static byte[] transformRsa(int mode, Key key, byte[] input) throws GeneralSecurityException {
        Cipher cipher = Cipher.getInstance(RSA_TRANSFORMATION);
        cipher.init(mode, key);
        return cipher.doFinal(input);
    }
}
