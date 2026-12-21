# Crypto Lab Notes: RSA, AES-256, and Base64

- **Partner:** `<Partner Name>` *(fill in your pair partner's name)*
- **Online Tool Used:** [CyberChef](https://gchq.github.io/CyberChef/)

> **Practice keys only.** All keys in this lab were generated solely for practice. `keys/private.pem` is ignored via `.gitignore` and never committed.

---

## Part 1: Online Tools (in Pairs)

### Exercise A: Make your key pair

- My practice public key is saved at `keys/public.pem` (2048-bit RSA, PEM format).
- **What do the first lines of each key look like?**
  - Public key (X.509): `-----BEGIN PUBLIC KEY-----`
  - Private key (PKCS#8): `-----BEGIN PRIVATE KEY-----` *(or `-----BEGIN RSA PRIVATE KEY-----` for PKCS#1)*
- **Which one is longer?**
  - The **private key** is much longer (around 1,700+ characters / ~28 lines vs ~450 characters / ~9 lines for the public key) because it stores the modulus, public exponent, private exponent, and prime factors (`p`, `q`, etc.), whereas the public key only stores the modulus and public exponent.

---

### Exercise B: Send each other secret messages

| Direction | Plain text | Encrypted with receiver's public key (Base64) |
| --- | --- | --- |
| Me -> Partner | `Meet at 10 in Lab 2` | `<paste Base64 encrypted with partner's public key>` |
| Partner -> Me | `<partner's plain text after decrypting>` | `<paste Base64 received from partner>` |

- **Try to decrypt your partner's message to someone else with your private key. What happens? Why?**
  - Decryption **fails** (throws a padding/decryption error such as `BadPaddingException` or a CyberChef RSA Decrypt error). Because the message was encrypted with someone else's public key, only the matching private key from *that* person's key pair can unlock it—my private key cannot.

---

### Exercise C: Both directions with your own keys (alone)

1. **Public key -> Private key (Confidentiality):** Works. Encrypting with my public key and decrypting with my private key returns the exact original sentence.
2. **Private key -> Public key (Signing / Integrity):** Works (`RSA Sign` / `RSA Verify` in CyberChef). Locking with my private key and unlocking with my public key returns the exact original sentence.
3. **Attacker (Public key -> Public key):** **Fails** with `BadPaddingException` (or RSA decryption error in CyberChef).
   *(Screenshot: save to `screenshots/exercise-c-attacker-error.png` if captured locally.)*

- **How step 3 connects to the "attacker changes the JWT" story:**
  When Google creates an ID token, it hashes `header.payload` with SHA-256 and locks that hash with Google's **private key**. If an attacker intercepts the token and changes a claim in the payload (like `email`), the old signature no longer matches the new payload. Because the attacker does not have Google's private key, they cannot create a valid new signature. Even if the attacker tries to lock the new hash using Google's **public key** instead, your app's attempt to unlock it with Google's public key fails immediately—just like step 3 failed above.

---

### Exercise D: AES-256 (shared key)

- **Settings:** AES-256-CBC, PKCS#7/PKCS#5 padding, 256-bit key (64 hex chars), 16-byte IV (32 hex chars), Base64 output.
- **Practice Key (hex):** `00112233445566778899aabbccddeeff00112233445566778899aabbccddeeff`
- **Practice IV (hex):** `0102030405060708090a0b0c0d0e0f10`
- **Plain text:** `Assalam O Alaikum Red Stack`
- **Encrypted (Base64):** `Egp9bXcugT1JLZWGbM7/FWkHmRPc7Csim307F8Vukv0=`
- **Decrypted with same key & IV:** `Assalam O Alaikum Red Stack`
- **Change one character of the key (`0` -> `1` at start) and try again:**
  - Fails with: `Padding is invalid and cannot be removed.` (wrong key produces garbage bytes that fail padding validation, or garbled text if padding happens to match).

- **How is AES different from RSA?**
  - **AES** is **symmetric**: the exact same shared secret key both encrypts and decrypts. It is very fast and works on data of any length. **RSA** is **asymmetric**: it uses two different mathematically linked keys (public and private) and is much slower and size-limited (2048-bit RSA with PKCS1 padding can encrypt at most 245 bytes).
- **Why can't you just put Google's AES key on the internet the way Google publishes its public keys?**
  - Because with AES, anyone who has the key to *verify/decrypt* also has the key to *encrypt/create* valid tokens. If Google published an AES key, anyone on the internet could forge Google ID tokens for any user.

---

### Exercise E: UTF-8 and Base64

| Input | UTF-8 bytes (hex) | Base64 |
| --- | --- | --- |
| `Red Stack` | `52 65 64 20 53 74 61 63 6b` | `UmVkIFN0YWNr` |
| `سلام` | `d8 b3 d9 84 d8 a7 d9 85` | `2LPZhNin2YU=` |
| `Kumail` | `4b 75 6d 61 69 6c` | `S3VtYWls` |

- **Decoded `QXNzYWxhbSBPIEFsYWlrdW0=`:** `Assalam O Alaikum`
- **How many bytes is `سلام` in UTF-8, and why is it more than 4?**
  - `سلام` is **8 bytes** in UTF-8. Basic English ASCII characters fit in 1 byte each, while Arabic characters have higher Unicode code points (`U+0633`, `U+0644`, `U+0627`, `U+0645`), which take **2 bytes each** in UTF-8 (`4 × 2 = 8` bytes).
- **Is Base64 a safe way to hide a password? Why not?**
  - **No.** Base64 is just an encoding format, not encryption—there is no secret key. Anyone can decode a Base64 string back to the original password in a fraction of a second.

---

## How My App Runs the Two JWT Signature Checks

1. **Check 1 (Unlock with Google's public key):** The app takes the JWT signature and unlocks it using Google's public key (matched by `kid` from Google's JWKS). If this fails, the signature was not created by Google's private key, so the app rejects the token.
2. **Check 2 (Compare SHA-256 hashes):** Unlocking the signature reveals the SHA-256 hash Google computed. The app independently computes the SHA-256 hash of the `header.payload` it received and compares the two hashes. If they match, nothing in the header or payload was changed; if they differ, the token was tampered with and is rejected.

---

## Part 2: Java Crypto Lab (`CryptoLabApp.java`)

- Implemented in `src/main/java/com/redstack/cryptolab/CryptoLabApp.java` using Java's built-in `java.security` and `javax.crypto` (`KeyFactory`, `Cipher`, `java.util.Base64`, `StandardCharsets.UTF_8`) with `RSA/ECB/PKCS1Padding`.
- Reads keys from `keys/private.pem` (PKCS#8) and `keys/public.pem` (X.509). `private*.pem` is excluded via `.gitignore`.
- Implements all six methods (`loadPrivateKey`, `loadPublicKey`, `encryptWithPrivateKey`, `decryptWithPublicKey`, `encryptWithPublicKey`, `decryptWithPrivateKey`) and runs all three scenarios from `main`.

---

## Blockers

No blockers.

## Questions I Still Have

- None for now.
