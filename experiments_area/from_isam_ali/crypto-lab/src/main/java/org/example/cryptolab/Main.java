package org.example.cryptolab;

import javax.crypto.Cipher;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

/**
 * Crypto Lab (ticket #941) — RSA 2048, cipher "RSA/ECB/PKCS1Padding".
 *
 * Demonstrates asymmetric encryption both directions and the "attacker" case:
 *   1. Private key -> Public key   (lock with private, unlock with public = the signature idea)
 *   2. Public key  -> Private key  (lock with public,  unlock with private = confidentiality)
 *   3. Attacker: Public key -> Public key  (fails, caught, no crash)
 *
 * Keys are READ FROM .pem FILES (never hard-coded). If the files are missing they are
 * generated once so the program is runnable after a clone (the private key is .gitignored).
 */
public class Main {

    private static final String RSA_TRANSFORMATION = "RSA/ECB/PKCS1Padding";
    private static final String PRIVATE_KEY_PATH = "keys/private.pem";
    private static final String PUBLIC_KEY_PATH = "keys/public.pem";
    private static final String MESSAGE = "Assalam O Alaikum Red Stack";

    public static void main(String[] args) throws Exception {
        // Make sure a key pair exists on disk (the private key is gitignored).
        generateKeyFilesIfMissing(PRIVATE_KEY_PATH, PUBLIC_KEY_PATH);

        // Step 1: load both keys from their .pem files.
        PrivateKey privateKey = loadPrivateKey(PRIVATE_KEY_PATH);
        PublicKey publicKey = loadPublicKey(PUBLIC_KEY_PATH);

        // Step 2: private -> public (the JWT signature direction).
        System.out.println("== Private key -> Public key ==");
        String enc1 = encryptWithPrivateKey(MESSAGE, privateKey);
        String dec1 = decryptWithPublicKey(enc1, publicKey);
        printBlock(MESSAGE, enc1, dec1);

        // Step 3: public -> private (confidentiality direction).
        System.out.println();
        System.out.println("== Public key -> Private key ==");
        String enc2 = encryptWithPublicKey(MESSAGE, publicKey);
        String dec2 = decryptWithPrivateKey(enc2, privateKey);
        printBlock(MESSAGE, enc2, dec2);

        // Step 4: attacker — encrypt with public, try to decrypt with the SAME public key.
        System.out.println();
        System.out.println("== Attacker: Public key -> Public key ==");
        try {
            String attackerEnc = encryptWithPublicKey(MESSAGE, publicKey);
            // Wrong key on purpose: unlock a public-locked message with the public key.
            decryptWithPublicKey(attackerEnc, publicKey);
            System.out.println("Unexpected: decryption succeeded (should not happen)");
        } catch (GeneralSecurityException e) {
            System.out.println("Decryption failed: " + e.getClass().getSimpleName());
        }
    }

    // ---------- Step 1: load keys from PEM files ----------

    public static PrivateKey loadPrivateKey(String pemFilePath) throws IOException, GeneralSecurityException {
        byte[] der = pemToDer(readPem(pemFilePath));
        PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(der);
        return KeyFactory.getInstance("RSA").generatePrivate(spec);
    }

    public static PublicKey loadPublicKey(String pemFilePath) throws IOException, GeneralSecurityException {
        byte[] der = pemToDer(readPem(pemFilePath));
        X509EncodedKeySpec spec = new X509EncodedKeySpec(der);
        return KeyFactory.getInstance("RSA").generatePublic(spec);
    }

    // ---------- Steps 2 & 3: the four encrypt/decrypt methods ----------

    public static String encryptWithPrivateKey(String text, PrivateKey key) throws GeneralSecurityException {
        return encrypt(text, key);
    }

    public static String decryptWithPublicKey(String base64Text, PublicKey key) throws GeneralSecurityException {
        return decrypt(base64Text, key);
    }

    public static String encryptWithPublicKey(String text, PublicKey key) throws GeneralSecurityException {
        return encrypt(text, key);
    }

    public static String decryptWithPrivateKey(String base64Text, PrivateKey key) throws GeneralSecurityException {
        return decrypt(base64Text, key);
    }

    // ---------- shared crypto helpers ----------

    private static String encrypt(String text, java.security.Key key) throws GeneralSecurityException {
        Cipher cipher = Cipher.getInstance(RSA_TRANSFORMATION);
        cipher.init(Cipher.ENCRYPT_MODE, key);
        byte[] encrypted = cipher.doFinal(text.getBytes(StandardCharsets.UTF_8));
        return Base64.getEncoder().encodeToString(encrypted);
    }

    private static String decrypt(String base64Text, java.security.Key key) throws GeneralSecurityException {
        Cipher cipher = Cipher.getInstance(RSA_TRANSFORMATION);
        cipher.init(Cipher.DECRYPT_MODE, key);
        byte[] decrypted = cipher.doFinal(Base64.getDecoder().decode(base64Text));
        return new String(decrypted, StandardCharsets.UTF_8);
    }

    private static void printBlock(String original, String encrypted, String decrypted) {
        System.out.printf("%-9s : %s%n", "Original", original);
        System.out.printf("%-9s : %s (%d chars)%n", "Encrypted", encrypted, encrypted.length());
        System.out.printf("%-9s : %s%n", "Decrypted", decrypted);
        System.out.printf("%-9s : %s%n", "Match", original.equals(decrypted));
    }

    // ---------- PEM helpers ----------

    private static String readPem(String pemFilePath) throws IOException {
        return Files.readString(Path.of(pemFilePath), StandardCharsets.UTF_8);
    }

    /** Strip the BEGIN/END lines and whitespace, then Base64-decode to DER bytes. */
    private static byte[] pemToDer(String pem) {
        String base64 = pem
                .replaceAll("-----BEGIN [^-]+-----", "")
                .replaceAll("-----END [^-]+-----", "")
                .replaceAll("\\s", "");
        return Base64.getDecoder().decode(base64);
    }

    // ---------- key generation (only if the .pem files are missing) ----------

    private static void generateKeyFilesIfMissing(String privatePath, String publicPath) throws Exception {
        Path priv = Path.of(privatePath);
        Path pub = Path.of(publicPath);
        if (Files.exists(priv) && Files.exists(pub)) {
            return;
        }
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        KeyPair pair = generator.generateKeyPair();

        if (priv.getParent() != null) {
            Files.createDirectories(priv.getParent());
        }
        // PrivateKey.getEncoded() is PKCS#8 DER; PublicKey.getEncoded() is X.509 DER.
        Files.writeString(priv, toPem("PRIVATE KEY", pair.getPrivate().getEncoded()), StandardCharsets.UTF_8);
        Files.writeString(pub, toPem("PUBLIC KEY", pair.getPublic().getEncoded()), StandardCharsets.UTF_8);
        System.out.println("(generated a new key pair at " + privatePath + " and " + publicPath + ")");
    }

    private static String toPem(String label, byte[] der) {
        String body = Base64.getMimeEncoder(64, "\n".getBytes(StandardCharsets.UTF_8))
                .encodeToString(der);
        return "-----BEGIN " + label + "-----\n" + body + "\n-----END " + label + "-----\n";
    }
}
