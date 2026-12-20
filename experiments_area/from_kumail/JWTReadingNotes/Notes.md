
## Part 1: Reading

### 1. JWT Structure

**Sources:**
- [JWT.io Introduction](https://jwt.io/introduction)
- [RFC 7519: JSON Web Token (JWT)](https://datatracker.ietf.org/doc/html/rfc7519)
- [RFC 4648 Section 5: Base 64 Encoding with URL and Filename Safe Alphabet](https://datatracker.ietf.org/doc/html/rfc4648#section-5)

1. **What are the three parts of a JWT, and what is in each one?**
   A JWT has three Base64URL-encoded parts separated by dots (`header.payload.signature`):
   - **Header:** JSON metadata describing the token itself—mainly the token type (`typ`, usually `"JWT"`) and the signing algorithm (`alg`, e.g., `"RS256"`), plus optionally the key ID (`kid`).
   - **Payload:** JSON containing **claims**—statements/facts about the user and the token (who issued it, who it is for, who the user is, when it was issued, and when it expires).
   - **Signature:** A cryptographic value computed over `Base64Url(header) + "." + Base64Url(payload)` using the algorithm and key specified in the header. It lets the receiver verify that the token came from the real issuer and was not altered.

2. **What is Base64URL encoding, and why is it not a way to hide data?**
   - **Base64URL encoding** converts raw bytes (or text/JSON) into a URL-safe ASCII string using `A-Z`, `a-z`, `0-9`, `-`, and `_` (avoiding `+`, `/`, and `=` padding so it can safely travel in URLs and HTTP headers).
   - **Why it does not hide data:** Encoding is a completely reversible formatting step that uses no secret key. Anyone who sees the token can immediately decode the header and payload back into readable JSON (for example, using `jwt.io` or a one-line Base64 decoder).

3. **What is a claim? Name at least five registered claims and say what each means.**
   - A **claim** is a key-value pair inside the JWT payload asserting a piece of information about the subject (user) or the token itself.
   - Five **registered claims** (defined in RFC 7519):
     1. `iss` (**Issuer**): Identifies who created and signed the token (for Google, `https://accounts.google.com`).
     2. `sub` (**Subject**): A unique, stable identifier for the user within the issuer (a long numeric string for Google accounts).
     3. `aud` (**Audience**): Identifies who the token is intended for—in our app, our Google OAuth Client ID. Your app must check this so a token issued for another app cannot be reused here.
     4. `exp` (**Expiration Time**): Unix timestamp (seconds since 1970-01-01 UTC) after which the token must be rejected.
     5. `iat` (**Issued At**): Unix timestamp of when the token was created.
     *(Other common registered claims include `nbf` = Not Before, `jti` = JWT ID.)*

4. **What does the `alg` field in the header mean? What does `kid` mean?**
   - `alg` (**Algorithm**): Names the cryptographic algorithm used to sign the token (for example, `RS256` or `HS256`).
   - `kid` (**Key ID**): An identifier telling the verifier *which* public key to use when checking the signature. Providers like Google rotate their signing keys regularly and publish multiple active keys in their JWKS, so `kid` lets your app pick the exact matching key.

---

### 2. Hashing and SHA-256

**Sources:**
- [NIST FIPS 180-4: Secure Hash Standard (SHS)](https://csrc.nist.gov/pubs/fips/180-4/upd1/final)
- [OWASP Cryptographic Storage Cheat Sheet](https://cheatsheetseries.owasp.org/cheatsheets/Cryptographic_Storage_Cheat_Sheet.html)

1. **What is a hash function? What does SHA-256 produce (how long is the output)?**
   - A **hash function** takes an input of any size (a short string, a JSON payload, or an entire file) and deterministically maps it to a fixed-size fingerprint (called a *digest*).
   - **SHA-256** always produces a **256-bit** output, which is **32 bytes** or **64 hexadecimal characters**.

2. **Why is a hash one way? Why is it not the same as encryption?**
   - A cryptographic hash is **one-way** (pre-image resistant) because information is mixed and compressed into a fixed 256-bit digest in a way that cannot be mathematically reversed to recover the original input.
   - **Encryption** is **two-way**: you encrypt plaintext with a key so someone with the right key can decrypt it back to the original data. **Hashing** has no decryption step—you only compare hashes or verify signatures over hashes.

3. **What does "a tiny change in the input gives a completely different hash" mean?**
   - This is the **avalanche effect**: changing even a single bit or character (like `R` to `r` in `"Red Stack"` vs `"red Stack"`) scrambles the internal state of SHA-256 so roughly half the output bits flip, producing an unrelated-looking 64-character hex string. Because of this, tampering with even one character of data is immediately obvious.

---

### 3. RSA and Public/Private Keys

**Sources:**
- [RFC 8017: PKCS #1 — RSA Cryptography Specifications](https://datatracker.ietf.org/doc/html/rfc8017)
- [Cloudflare: What is asymmetric encryption?](https://www.cloudflare.com/learning/ssl/what-is-asymmetric-encryption/)

1. **What is asymmetric cryptography? How is it different from symmetric (one shared secret)?**
   - **Symmetric cryptography** uses **one shared secret key** for both sides (e.g., both signing and verifying, or encrypting and decrypting). Every party that needs to verify must hold the same secret.
   - **Asymmetric cryptography** uses a mathematically linked **key pair**: a **private key** (kept strictly secret by the owner) and a **public key** (freely shared with anyone).

2. **In RSA, what is the private key used for and what is the public key used for, when signing?**
   - **Private key:** Used by the issuer (Google) to **create** the digital signature. Only Google has it, so only Google can produce a valid signature.
   - **Public key:** Used by any relying app (like our Spring Boot app or `jwt.io`) to **verify** that the signature really came from Google's private key and that the data has not changed.

3. **Why can Google publish its public keys for the whole world to see, and it is still safe?**
   - Because in RSA, knowing the public key does **not** allow an attacker to derive the private key (doing so would require factoring huge prime numbers, which is computationally infeasible for modern key sizes like 2048-bit RSA). Anyone can *check* a signature with the public key, but nobody except Google can *forge* a new signature.

---

### 4. Digital Signatures

**Sources:**
- [RFC 7515: JSON Web Signature (JWS)](https://datatracker.ietf.org/doc/html/rfc7515)
- [Google Identity: OpenID Connect (ID Tokens)](https://developers.google.com/identity/openid-connect/openid-connect)
- [JWT.io Introduction](https://jwt.io/introduction)

1. **What is a digital signature? Explain the steps.**
   A digital signature is a cryptographic proof of **authenticity** (who created the message) and **integrity** (that it was not modified).
   - **Signing (Google):**
     1. Take the signing input: `Base64Url(header) + "." + Base64Url(payload)`.
     2. Hash it with **SHA-256** to get a fixed-size digest.
     3. Sign that digest with Google's **RSA private key** to produce the signature bytes, then Base64URL-encode them.
   - **Verifying (Your App / `jwt.io`):**
     1. Take the received `Base64Url(header) + "." + Base64Url(payload)` and hash it with **SHA-256** yourself.
     2. Use Google's **RSA public key** (matched by `kid`) to verify the signature against the hash you just computed. If they match, the token is genuine and unmodified.

   ```text
   [Google]  header.payload --(SHA-256)--> hash --(Google Private Key)--> signature
                                                                              |
                                       ID Token: header.payload.signature ----+
                                                                              v
   [Your App] header.payload --(SHA-256)--> hash <---(Verify with Google Public Key)--- signature
   ```

2. **What does `RS256` mean?**
   - `RS256` stands for **RSASSA-PKCS1-v1_5 using SHA-256** (RSA + SHA-256). It combines **SHA-256** hashing with **RSA** asymmetric signing/verification.

3. **What is the difference between `HS256` and `RS256`? Which one does Google use for its ID tokens, and why?**
   - `HS256` (HMAC with SHA-256) is **symmetric**: the same secret key is used to both sign and verify. If you share that secret with other apps so they can verify tokens, those apps could also *forge* tokens.
   - `RS256` is **asymmetric**: Google keeps the private key secret to sign tokens, and publishes the public keys at `https://www.googleapis.com/oauth2/v3/certs` so thousands of independent apps can verify tokens without ever being able to forge them.
   - Google uses **`RS256`** for its ID tokens for exactly this reason: many different client apps need to verify Google's tokens safely without sharing a secret.

---

### 5. Integrity in Information Security

**Sources:**
- [NIST Glossary: CIA Triad](https://csrc.nist.gov/glossary/term/cia_triad)
- [OWASP JSON Web Token Cheat Sheet for Java](https://cheatsheetseries.owasp.org/cheatsheets/JSON_Web_Token_for_Java_Cheat_Sheet.html)

1. **What is the CIA triad? Give one everyday example of each.**
   - **Confidentiality:** Keeping information secret from unauthorized people. *Example:* Locking your banking app behind a password/biometrics and encrypting traffic with HTTPS so someone on public Wi-Fi cannot read your balance.
   - **Integrity:** Ensuring data has not been tampered with or altered in transit or storage. *Example:* A sealed tamper-evident medicine bottle, or a file checksum verifying a software download was not corrupted or modified.
   - **Availability:** Ensuring systems and data are accessible when legitimate users need them. *Example:* A store's card payment terminal and website staying online during a busy sale.

2. **What does integrity mean? Which part of a JWT protects integrity?**
   - **Integrity** means you can trust that the data you received is exact and unaltered since the issuer created it.
   - The **signature** (third part of the JWT) protects integrity, because it is computed over both the header and the payload.

3. **Does a JWT signature protect confidentiality? Why not? So what must you never put in a JWT payload?**
   - **No.** A signed JWT (JWS) only Base64URL-encodes the header and payload—anyone holding the token can decode and read them.
   - Therefore, you must **never** put secrets or sensitive data in a JWT payload (such as passwords, API secrets, credit card numbers, or private personal data that the token holder shouldn't see). *(If confidentiality is needed, you would use JWE — JSON Web Encryption — or keep sensitive data on the server.)*

4. **An attacker changes `"email"` in the payload to someone else's email and sends the token. What happens when your app checks it, and why?**
   - **The signature check fails and the app rejects the token.**
   - Changing `"email"` changes the `Base64Url(payload)` string, which produces a completely different SHA-256 hash. Because the attacker does not have Google's private key, they cannot generate a matching signature for the modified payload—so verification with Google's public key fails.

---

## Part 2: Hands-On with Your Own ID Token

I never commit the real token. Values below are rewritten or hidden.

> **Hidden values on purpose.** I didn't put anything from my real token in these notes: no `kid`, client ID, `at_hash`, `nonce` or timestamps. None of them is a password on its own, but they all come from my real credential and my own sign-in, so I kept them out of the repo. The tables still explain what every field means.
>
> **No screenshots on purpose.** I didn't add any screenshots for this ticket, for safety. The jwt.io page shows my full real ID token on one side and my name, email and Google account ID on the other. Even blurred, I didn't want any part of a real credential or my personal details in the repo.

### Exercise A: Decode your token

I signed in with Google on my OAuth app (`desk_api_OAuth`), copied the ID token, and inspected it in [jwt.io](https://jwt.io).

#### Header fields

| Field | Example / Hidden Value | Meaning |
| --- | --- | --- |
| `alg` | `"RS256"` | Signing algorithm: RSA with SHA-256. |
| `kid` | `<hidden>` | Key ID identifying which Google public key in the JWKS signed this token. |
| `typ` | `"JWT"` | Media/token type declaring that this is a JSON Web Token. |

#### Payload claims

| Claim | Example / Hidden Value | Meaning |
| --- | --- | --- |
| `iss` | `"https://accounts.google.com"` | Issuer: identifies Google as the authority that created and signed the token. |
| `azp` | `<hidden>` | Authorized party: the OAuth client ID to which the ID token was issued. |
| `aud` | `<hidden>` | Audience: the OAuth client ID of our app that is allowed to accept this token. |
| `sub` | `<hidden>` | Subject: Google's unique, stable numeric ID for the signed-in user. |
| `email` | `<hidden>` | User's email address (returned because we requested the `email` scope). |
| `email_verified` | `true` | Confirms Google has verified that the user owns this email address. |
| `at_hash` | `<hidden>` | Access Token hash: binds this ID token to the OAuth access token issued alongside it. |
| `nonce` | `<hidden>` | Random value sent by the client during login and echoed back to prevent replay attacks. |
| `name` | `<hidden>` | User's full display name (from the `profile` scope). |
| `picture` | `<hidden>` | URL to the user's Google profile picture (from the `profile` scope). |
| `given_name` | `<hidden>` | User's first name (from the `profile` scope). |
| `family_name` | `<hidden>` | User's last name (from the `profile` scope). |
| `iat` | `<hidden>` (Unix seconds -> readable date/time) | Issued At: exact time Google created the token. |
| `exp` | `<hidden>` (Unix seconds -> readable date/time) | Expiration Time: exact time after which the token must be rejected. |

- **Token lifetime (`exp - iat`):**
  Google ID tokens are valid for **3,600 seconds (1 hour)** from `iat` to `exp`.

---

### Exercise B: Check the signature

1. Opened Google's public JWKS at `https://www.googleapis.com/oauth2/v3/certs`.
2. Matched the `kid` from my token's header to the corresponding JWK in the set.
3. Pasted that public key into `jwt.io` and confirmed it reported **Signature Verified** (no screenshot committed, per the safety note above).

- **Why do you only need Google's public key, and never its private key, to check the token?**
  In asymmetric cryptography (`RS256`), only Google needs the private key to *create* the signature. The public key is mathematically paired with it so anyone can *verify* that the signature matches the header + payload hash, without ever being able to forge a new signature.

---

### Exercise C: Break the integrity on purpose

1. In `jwt.io`, changed one character in the decoded payload (one letter in `name`).
2. `jwt.io` immediately switched to **Invalid Signature** (no screenshot committed, per the safety note above).

- **Why it failed:**
  Changing a single character in the payload changes its SHA-256 **hash** completely, so it no longer matches the hash that Google signed with its **private key**. When `jwt.io` checks the **signature** using Google's **public key**, the verification fails because the tampered payload cannot produce the same signature, proving that the token's **integrity** was broken.

---

### Exercise D: See SHA-256 for yourself

Computed with `System.Security.Cryptography.SHA256` (UTF-8, no trailing newline):

| Input | SHA-256 |
| --- | --- |
| `Red Stack` | `f7331cf8c90ed4e3b50500bf64974033c06472a3cd4b2d02faefb7bf5170d31d` |
| `red Stack` | `add307b75fa9b6e82cfcdc2d817d56f0a09b458c93e3cd8dfab4c46b2b29c9a5` |

- **How many characters are the same? What does this tell you about why a hash is good for checking integrity?**
  Only **6 out of 64** hexadecimal characters match at the same positions (~9.4%), even though only one letter changed case (`R` -> `r`). Because a tiny edit completely scrambles the digest (avalanche effect), you cannot alter data without changing its hash—making hashes ideal for detecting tampering.

---

## Blockers

No blockers.

## Questions I Still Have

- **Google rotates its keys. If my app cached the old public key and Google switches, how does my app know to fetch the new one? Does Spring re-download the JWKS when it sees an unknown `kid`?**
